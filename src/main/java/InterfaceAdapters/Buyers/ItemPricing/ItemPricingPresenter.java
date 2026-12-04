package InterfaceAdapters.Buyers.ItemPricing;

import Entities.Item;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingState.ListingRow;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingState.PriceRow;
import UseCases.Buyers.ItemPricing.ItemPricingOutputBoundary;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData.PriceStatistics;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData.ReliabilityStatistics;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Presenter for UC3. Owns all wording and number formatting: it turns the analysed output data into
 * an {@link ItemPricingState} and hands it to the view model.
 */
public class ItemPricingPresenter implements ItemPricingOutputBoundary {
  static final String OVERALL_LABEL = "All conditions";
  static final String EBAY_ITEM_URL = "https://www.ebay.com/itm/";

  private final ItemPricingViewModel viewModel;

  /** Construct the presenter with the view model it updates. */
  public ItemPricingPresenter(ItemPricingViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(ItemPricingOutputData data) {
    final String currency = data.getCurrency();

    final List<PriceRow> rows = new ArrayList<>();
    rows.add(priceRow(OVERALL_LABEL, data.getPriceStatistics(), currency));
    for (Map.Entry<String, PriceStatistics> entry : data.getStatisticsByCondition().entrySet()) {
      rows.add(priceRow(entry.getKey(), entry.getValue(), currency));
    }

    final List<ListingRow> listings = new ArrayList<>();
    for (Item item : data.getItems()) {
      listings.add(listingRow(item, currency));
    }

    final ReliabilityStatistics reliability = data.getReliabilityStatistics();
    viewModel.setState(
        new ItemPricingState(
            data.getSearchTerm(),
            null,
            rows,
            reliability.getOverallLevel(),
            reliabilityDetail(reliability),
            listings,
            notes(data)));
  }

  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setState(ItemPricingState.error(errorMessage));
  }

  private static PriceRow priceRow(String label, PriceStatistics stats, String currency) {
    final String range =
        stats.isSpreadAvailable()
            ? money(stats.getLowerQuartile(), currency)
                + " - "
                + money(stats.getUpperQuartile(), currency)
            : "";
    return new PriceRow(
        label,
        stats.getCount(),
        money(stats.getMin(), currency),
        money(stats.getMedian(), currency),
        money(stats.getMean(), currency),
        money(stats.getMax(), currency),
        range);
  }

  private static ListingRow listingRow(Item item, String currency) {
    final String condition =
        item.getCondition() == null || item.getCondition().trim().isEmpty()
            ? "Not specified"
            : item.getCondition();
    final Double feedback = item.getSellerFeedbackPercent();
    final String seller =
        feedback == null ? "Seller rating unknown" : percent(feedback) + " positive";
    return new ListingRow(
        item,
        item.getItemId(),
        item.getTitle(),
        money(item.getPrice(), currency),
        condition,
        seller,
        listingUrl(item.getItemId()));
  }

  private static String reliabilityDetail(ReliabilityStatistics reliability) {
    final int known = reliability.getKnownCount();
    final int unknown = reliability.getUnknownCount();
    if (reliability.getMedianFeedbackPercent() == null) {
      return "Seller data was available for "
          + known
          + " of "
          + (known + unknown)
          + " listings, which is too few to rate how reliably this item can be received.";
    }
    return "Median seller feedback "
        + percent(reliability.getMedianFeedbackPercent())
        + "; "
        + percent(reliability.getShareHighPercent())
        + " of listings are from High-reliability sellers ("
        + known
        + " listings with seller data, "
        + unknown
        + " without).";
  }

  private static List<String> notes(ItemPricingOutputData data) {
    final List<String> notes = new ArrayList<>();
    if (data.getForPartsExcludedCount() > 0) {
      notes.add(
          data.getForPartsExcludedCount()
              + " for-parts / not-working listing(s) were left out of the prices.");
    }
    if (data.getOutliersExcludedCount() > 0) {
      notes.add(
          data.getOutliersExcludedCount()
              + " listing(s) with unusually high or low prices were left out.");
    }
    notes.add("Prices are active listings and do not include shipping.");
    return notes;
  }

  /**
   * Builds the eBay web link from a Browse API item id such as "v1|123456789012|0". The Item entity
   * carries no URL, so the number in the middle is the public listing id. Returns an empty string
   * when no such id can be found.
   */
  static String listingUrl(String itemId) {
    if (itemId == null) {
      return "";
    }
    final String[] parts = itemId.split("\\|");
    final String candidate = parts.length >= 2 ? parts[1] : parts[0];
    return candidate.matches("\\d+") ? EBAY_ITEM_URL + candidate : "";
  }

  private static String money(double amount, String currency) {
    return String.format(Locale.US, "%,.2f %s", amount, currency);
  }

  private static String percent(double value) {
    return String.format(Locale.US, "%.1f%%", value);
  }
}
