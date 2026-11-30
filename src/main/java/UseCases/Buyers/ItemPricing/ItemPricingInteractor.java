package UseCases.Buyers.ItemPricing;

import Entities.Item;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData.PriceStatistics;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData.ReliabilityStatistics;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Use Case Interactor for the Item Pricing Use Case. Takes the InputData object, requests entities
 * from the DAO, and then performs statistical trimming + analysis on the entities to send to the
 * interface adapters. Performs all analysis logic for the use case in here and updates the
 * presenter as required.
 */
public class ItemPricingInteractor implements ItemPricingInputBoundary {

  // Outlier removal is only attempted with this many items in a condition group.
  private static final int OUTLIER_MIN_SAMPLE = 8;
  private static final double OUTLIER_FENCE_MULTIPLIER = 1.5;

  // Quartiles are only reported as meaningful from this many prices.
  private static final int MIN_COUNT_FOR_SPREAD = 4;

  // Seller feedback percent bands. May need tweaking based on what searches suggest, but most
  // feedback on eBay is
  // pretty positive.
  private static final double HIGH_MIN_PERCENT = 99.0;
  private static final double MEDIUM_MIN_PERCENT = 97.0;

  // An overall reliability level needs this many listings with usable seller feedback.
  private static final int MIN_KNOWN_FOR_RELIABILITY = 5;

  // Standardized strings for item conditions
  private static final String COND_NEW = "New";
  private static final String COND_OPEN_BOX = "Open box";
  private static final String COND_REFURBISHED = "Refurbished";
  private static final String COND_USED = "Used";
  private static final String COND_NOT_SPECIFIED = "Not specified";
  private static final String COND_FOR_PARTS = "For parts";
  private static final List<String> CONDITION_ORDER =
      Arrays.asList(COND_NEW, COND_OPEN_BOX, COND_REFURBISHED, COND_USED, COND_NOT_SPECIFIED);

  private final ItemPricingDataAccessInterface itemPricingDataAccessObject;
  private final ItemPricingOutputBoundary buyerPresenter;

  /** Create a new instance of the ItemPricingIteractor. */
  public ItemPricingInteractor(
      ItemPricingDataAccessInterface itemPricingDataAccessInterface,
      ItemPricingOutputBoundary buyerOutputBoundary) {
    this.itemPricingDataAccessObject = itemPricingDataAccessInterface;
    this.buyerPresenter = buyerOutputBoundary;
  }

  /** Execute the core logic for this use case. */
  @Override
  public void execute(ItemPricingInputData inputData) {
    final String searchTerm = inputData.getSearchTerm();
    if (searchTerm == null || searchTerm.trim().isEmpty()) {
      buyerPresenter.prepareFailView("Please enter an item to search for.");
      return;
    }
    final String term = searchTerm.trim();

    final List<Item> found;
    try {
      found = itemPricingDataAccessObject.getItemsForSearchTerm(term);
    } catch (IOException e) {
      buyerPresenter.prepareFailView("Could not retrieve data from eBay. Please try again.");
      return;
    }
    if (found == null || found.isEmpty()) {
      buyerPresenter.prepareFailView("No data found for \"" + term + "\".");
      return;
    }

    // For-parts and not-working listings are not comparable to working items.
    final List<Item> working = new ArrayList<>();
    for (Item item : found) {
      if (!COND_FOR_PARTS.equals(conditionGroup(item.getCondition()))) {
        working.add(item);
      }
    }
    if (working.isEmpty()) {
      buyerPresenter.prepareFailView(
          "Only for-parts or not-working listings were found for \"" + term + "\".");
      return;
    }

    final String currency = dominantCurrency(working);
    final Map<String, List<Item>> byCondition = groupByCondition(working, currency);
    int sameCurrencyCount = 0;
    for (List<Item> group : byCondition.values()) {
      sameCurrencyCount += group.size();
    }

    // Outliers are judged within each condition: a new item is not an outlier among used ones.
    final Map<String, PriceStatistics> statisticsByCondition = new LinkedHashMap<>();
    final List<Item> cleaned = new ArrayList<>();
    for (Map.Entry<String, List<Item>> entry : byCondition.entrySet()) {
      List<Item> kept = removePriceOutliers(entry.getValue());
      statisticsByCondition.put(entry.getKey(), statisticsOf(prices(kept)));
      cleaned.addAll(kept);
    }
    cleaned.sort(Comparator.comparingDouble(Item::getPrice));

    buyerPresenter.prepareSuccessView(
        new ItemPricingOutputData(
            term,
            currency,
            statisticsOf(prices(cleaned)),
            statisticsByCondition,
            reliabilityOf(cleaned),
            cleaned,
            found.size() - working.size(),
            sameCurrencyCount - cleaned.size()));
  }

  /** Returns the currency used by the most items, to prevent currency mixing. */
  private static String dominantCurrency(List<Item> items) {
    Map<String, Integer> counts = new HashMap<>();
    String best = null;
    for (Item item : items) {
      int count = counts.merge(item.getCurrency(), 1, Integer::sum);
      if (best == null || count > counts.get(best)) {
        best = item.getCurrency();
      }
    }
    return best;
  }

  /** Groups the items in the given currency by display condition, in a fixed display order. */
  private static Map<String, List<Item>> groupByCondition(List<Item> items, String currency) {
    Map<String, List<Item>> grouped = new HashMap<>();
    for (Item item : items) {
      if (item.getCurrency().equals(currency)) {
        grouped
            .computeIfAbsent(conditionGroup(item.getCondition()), key -> new ArrayList<>())
            .add(item);
      }
    }
    Map<String, List<Item>> ordered = new LinkedHashMap<>();
    for (String condition : CONDITION_ORDER) {
      if (grouped.containsKey(condition)) {
        ordered.put(condition, grouped.get(condition));
      }
    }
    return ordered;
  }

  /** Mapping condition-test for eBay's condition descriptions to a standardized string. */
  private static String conditionGroup(String label) {
    if (label == null || label.trim().isEmpty()) {
      return COND_NOT_SPECIFIED;
    }
    String text = label.trim().toLowerCase(Locale.ROOT);
    if (text.contains("parts") || text.contains("not working")) {
      return COND_FOR_PARTS;
    }
    if (text.contains("refurb") || text.contains("remanufactured") || text.contains("certified")) {
      return COND_REFURBISHED;
    }
    if (text.contains("open box") || text.contains("new other") || text.contains("new (other")) {
      return COND_OPEN_BOX;
    }
    if (text.contains("defect")
        || text.contains("used")
        || text.contains("pre-owned")
        || text.contains("like new")
        || text.contains("good")
        || text.contains("acceptable")
        || text.contains("excellent")) {
      return COND_USED;
    }
    if (text.startsWith("new") || text.contains("brand new")) {
      return COND_NEW;
    }
    return COND_NOT_SPECIFIED;
  }

  /**
   * Removes price outliers for a given sample of items over a meaningful amount. Helps trim out
   * obvious anomalies, but will NOT deter overly-inclusive search reults.
   */
  private static List<Item> removePriceOutliers(List<Item> items) {
    if (items.size() < OUTLIER_MIN_SAMPLE) {
      return new ArrayList<>(items);
    }
    List<Double> sorted = prices(items);
    double lowerQuartile = percentile(sorted, 0.25);
    double upperQuartile = percentile(sorted, 0.75);
    double iqr = upperQuartile - lowerQuartile;
    if (iqr <= 0) {
      return new ArrayList<>(items);
    }
    double low = lowerQuartile - OUTLIER_FENCE_MULTIPLIER * iqr;
    double high = upperQuartile + OUTLIER_FENCE_MULTIPLIER * iqr;

    List<Item> kept = new ArrayList<>();
    for (Item item : items) {
      if (item.getPrice() >= low && item.getPrice() <= high) {
        kept.add(item);
      }
    }
    return kept;
  }

  /** Returns the item prices in ascending order. */
  private static List<Double> prices(List<Item> items) {
    List<Double> prices = new ArrayList<>();
    for (Item item : items) {
      prices.add(item.getPrice());
    }
    Collections.sort(prices);
    return prices;
  }

  /** Computes descriptive statistics over a non-empty, ascending list of prices. */
  private static PriceStatistics statisticsOf(List<Double> sorted) {
    double sum = 0;
    for (double price : sorted) {
      sum += price;
    }
    return new PriceStatistics(
        sorted.size(),
        round(sorted.get(0)),
        round(sorted.get(sorted.size() - 1)),
        round(sum / sorted.size()),
        round(percentile(sorted, 0.50)),
        round(percentile(sorted, 0.25)),
        round(percentile(sorted, 0.75)),
        sorted.size() >= MIN_COUNT_FOR_SPREAD);
  }

  /** Returns a linear-interpolated percentile of an ascending list. */
  private static double percentile(List<Double> sorted, double fraction) {
    double rank = fraction * (sorted.size() - 1);
    int lower = (int) Math.floor(rank);
    int upper = (int) Math.ceil(rank);
    return sorted.get(lower) + (sorted.get(upper) - sorted.get(lower)) * (rank - lower);
  }

  private static double round(double value) {
    return Math.round(value * 100.0) / 100.0;
  }

  /**
   * Reliability statistics for a given item, computed based on the mediam seller reliability
   * scores.
   */
  private static ReliabilityStatistics reliabilityOf(List<Item> items) {
    Map<String, Integer> counts = new LinkedHashMap<>();
    counts.put(ItemPricingOutputData.LEVEL_HIGH, 0);
    counts.put(ItemPricingOutputData.LEVEL_MEDIUM, 0);
    counts.put(ItemPricingOutputData.LEVEL_LOW, 0);
    counts.put(ItemPricingOutputData.LEVEL_UNKNOWN, 0);

    List<Double> feedback = new ArrayList<>();
    for (Item item : items) {
      Double percent = item.getSellerFeedbackPercent();
      if (percent == null) {
        counts.merge(ItemPricingOutputData.LEVEL_UNKNOWN, 1, Integer::sum);
      } else {
        counts.merge(levelOf(percent), 1, Integer::sum);
        feedback.add(percent);
      }
    }
    int known = feedback.size();
    int unknown = items.size() - known;

    if (known < MIN_KNOWN_FOR_RELIABILITY) {
      return new ReliabilityStatistics(
          ItemPricingOutputData.LEVEL_UNKNOWN, null, null, known, unknown, counts);
    }
    Collections.sort(feedback);
    double median = percentile(feedback, 0.50);
    double shareHigh = Math.round(counts.get(ItemPricingOutputData.LEVEL_HIGH) * 1000.0 / known);
    return new ReliabilityStatistics(
        levelOf(median), round(median), shareHigh / 10.0, known, unknown, counts);
  }

  private static String levelOf(double feedbackPercent) {
    if (feedbackPercent >= HIGH_MIN_PERCENT) {
      return ItemPricingOutputData.LEVEL_HIGH;
    }
    if (feedbackPercent >= MEDIUM_MIN_PERCENT) {
      return ItemPricingOutputData.LEVEL_MEDIUM;
    }
    return ItemPricingOutputData.LEVEL_LOW;
  }
}
