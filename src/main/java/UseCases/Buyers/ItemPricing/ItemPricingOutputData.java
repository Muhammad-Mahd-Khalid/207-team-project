package UseCases.Buyers.ItemPricing;

import Entities.Item;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Output Data sent by the interactor to the presenter. Holds the finished analysis as plain data;
 * wording, currency symbols and locale formatting are left to the presenter.
 */
public class ItemPricingOutputData {

  /** Label for sellers with a feedback percentage of at least 99. */
  public static final String LEVEL_HIGH = "High";

  /** Label for sellers with a feedback percentage of at least 97 and below 99. */
  public static final String LEVEL_MEDIUM = "Medium";

  /** Label for sellers with a feedback percentage below 97. */
  public static final String LEVEL_LOW = "Low";

  /** Label used when there is not enough seller data to rate reliability. */
  public static final String LEVEL_UNKNOWN = "Not enough seller data";

  private final String searchTerm;
  private final String currency;
  private final PriceStatistics priceStatistics;
  private final Map<String, PriceStatistics> statisticsByCondition;
  private final ReliabilityStatistics reliabilityStatistics;
  private final List<Item> items;
  private final int forPartsExcludedCount;
  private final int outliersExcludedCount;

  /** Constructs the output data from a finished analysis. */
  public ItemPricingOutputData(
      String searchTerm,
      String currency,
      PriceStatistics priceStatistics,
      Map<String, PriceStatistics> statisticsByCondition,
      ReliabilityStatistics reliabilityStatistics,
      List<Item> items,
      int forPartsExcludedCount,
      int outliersExcludedCount) {
    this.searchTerm = searchTerm;
    this.currency = currency;
    this.priceStatistics = priceStatistics;
    this.statisticsByCondition = Collections.unmodifiableMap(statisticsByCondition);
    this.reliabilityStatistics = reliabilityStatistics;
    this.items = Collections.unmodifiableList(items);
    this.forPartsExcludedCount = forPartsExcludedCount;
    this.outliersExcludedCount = outliersExcludedCount;
  }

  /** Returns the search term the analysis is for. */
  public String getSearchTerm() {
    return searchTerm;
  }

  /** Returns the ISO currency code that every amount in this object is in, such as USD. */
  public String getCurrency() {
    return currency;
  }

  /** Returns the headline price statistics over all cleaned items. */
  public PriceStatistics getPriceStatistics() {
    return priceStatistics;
  }

  /**
   * Returns price statistics per product condition, keyed by a display label in a fixed order (New,
   * Open box, Refurbished, Used, Not specified). Only conditions that occur are present, and the
   * counts add up to the total.
   */
  public Map<String, PriceStatistics> getStatisticsByCondition() {
    return statisticsByCondition;
  }

  /** Returns how reliably the item can be received from the sellers currently listing it. */
  public ReliabilityStatistics getReliabilityStatistics() {
    return reliabilityStatistics;
  }

  /** Returns the cleaned items (one currency, no for-parts, no outliers), cheapest first. */
  public List<Item> getItems() {
    return items;
  }

  /** Returns how many listings were dropped for being for parts or not working. */
  public int getForPartsExcludedCount() {
    return forPartsExcludedCount;
  }

  /** Returns how many listings were dropped as price outliers within their condition. */
  public int getOutliersExcludedCount() {
    return outliersExcludedCount;
  }

  /** Descriptive statistics over a list of prices. */
  public static class PriceStatistics {
    private final int count;
    private final double min;
    private final double max;
    private final double mean;
    private final double median;
    private final double lowerQuartile;
    private final double upperQuartile;
    private final boolean spreadAvailable;

    /** Constructs a set of price statistics. */
    public PriceStatistics(
        int count,
        double min,
        double max,
        double mean,
        double median,
        double lowerQuartile,
        double upperQuartile,
        boolean spreadAvailable) {
      this.count = count;
      this.min = min;
      this.max = max;
      this.mean = mean;
      this.median = median;
      this.lowerQuartile = lowerQuartile;
      this.upperQuartile = upperQuartile;
      this.spreadAvailable = spreadAvailable;
    }

    /** Returns how many prices these statistics cover. */
    public int getCount() {
      return count;
    }

    /** Returns the lowest price. */
    public double getMin() {
      return min;
    }

    /** Returns the highest price. */
    public double getMax() {
      return max;
    }

    /** Returns the mean price. */
    public double getMean() {
      return mean;
    }

    /** Returns the median price. */
    public double getMedian() {
      return median;
    }

    /** Returns the 25th percentile price. */
    public double getLowerQuartile() {
      return lowerQuartile;
    }

    /** Returns the 75th percentile price. */
    public double getUpperQuartile() {
      return upperQuartile;
    }

    /** Returns false when there are too few prices for the quartiles to mean anything. */
    public boolean isSpreadAvailable() {
      return spreadAvailable;
    }
  }

  /** Seller-based reliability of the market for the searched item. */
  public static class ReliabilityStatistics {
    private final String overallLevel;
    private final Double medianFeedbackPercent;
    private final Double shareHighPercent;
    private final int knownCount;
    private final int unknownCount;
    private final Map<String, Integer> levelCounts;

    /** Constructs a set of reliability statistics. */
    public ReliabilityStatistics(
        String overallLevel,
        Double medianFeedbackPercent,
        Double shareHighPercent,
        int knownCount,
        int unknownCount,
        Map<String, Integer> levelCounts) {
      this.overallLevel = overallLevel;
      this.medianFeedbackPercent = medianFeedbackPercent;
      this.shareHighPercent = shareHighPercent;
      this.knownCount = knownCount;
      this.unknownCount = unknownCount;
      this.levelCounts = Collections.unmodifiableMap(levelCounts);
    }

    /** Returns the overall level, one of the LEVEL constants of the output data. */
    public String getOverallLevel() {
      return overallLevel;
    }

    /** Returns the median seller feedback percent, or null when the level is unknown. */
    public Double getMedianFeedbackPercent() {
      return medianFeedbackPercent;
    }

    /** Returns the percent of rated listings from high-reliability sellers, or null if unknown. */
    public Double getShareHighPercent() {
      return shareHighPercent;
    }

    /** Returns how many listings had usable seller feedback. */
    public int getKnownCount() {
      return knownCount;
    }

    /** Returns how many listings had no usable seller feedback. */
    public int getUnknownCount() {
      return unknownCount;
    }

    /** Returns the listing count per level label, in the order High, Medium, Low, Unknown. */
    public Map<String, Integer> getLevelCounts() {
      return levelCounts;
    }
  }
}
