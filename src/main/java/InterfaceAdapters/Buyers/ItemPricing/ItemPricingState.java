package InterfaceAdapters.Buyers.ItemPricing;

import Entities.Item;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Display-ready state for UC3. Everything here is already formatted text, so a view only has to
 * place it on screen. Immutable; the presenter builds a new state for every result.
 */
public class ItemPricingState {
  private final String searchTerm;
  private final String errorMessage;
  private final List<PriceRow> priceRows;
  private final String reliabilityLevel;
  private final String reliabilityDetail;
  private final List<ListingRow> listings;
  private final List<String> notes;

  /** Construct a state from already formatted values. Null lists are treated as empty. */
  public ItemPricingState(
      String searchTerm,
      String errorMessage,
      List<PriceRow> priceRows,
      String reliabilityLevel,
      String reliabilityDetail,
      List<ListingRow> listings,
      List<String> notes) {
    this.searchTerm = searchTerm;
    this.errorMessage = errorMessage;
    this.priceRows = immutableCopy(priceRows);
    this.reliabilityLevel = reliabilityLevel;
    this.reliabilityDetail = reliabilityDetail;
    this.listings = immutableCopy(listings);
    this.notes = immutableCopy(notes);
  }

  /** The state before any search has been made. */
  public static ItemPricingState empty() {
    return new ItemPricingState("", null, null, "", "", null, null);
  }

  /** A state that only carries an error message. */
  public static ItemPricingState error(String message) {
    return new ItemPricingState("", message, null, "", "", null, null);
  }

  private static <T> List<T> immutableCopy(List<T> list) {
    return list == null
        ? Collections.<T>emptyList()
        : Collections.unmodifiableList(new ArrayList<>(list));
  }

  public String getSearchTerm() {
    return searchTerm;
  }

  /** Returns the error message, or null when the last search succeeded. */
  public String getErrorMessage() {
    return errorMessage;
  }

  /** Returns true when this state holds an error rather than results. */
  public boolean hasError() {
    return errorMessage != null;
  }

  /** Returns the overall row first, then one row per condition. */
  public List<PriceRow> getPriceRows() {
    return priceRows;
  }

  public String getReliabilityLevel() {
    return reliabilityLevel;
  }

  public String getReliabilityDetail() {
    return reliabilityDetail;
  }

  /** Returns the cleaned listings, cheapest first. */
  public List<ListingRow> getListings() {
    return listings;
  }

  /** Returns explanatory lines such as how many listings were excluded. */
  public List<String> getNotes() {
    return notes;
  }

  /** One formatted row of the price statistics table. */
  public static class PriceRow {
    private final String label;
    private final int count;
    private final String min;
    private final String median;
    private final String mean;
    private final String max;
    private final String typicalRange;

    /** Construct a row. typicalRange is empty when quartiles are not meaningful. */
    public PriceRow(
        String label,
        int count,
        String min,
        String median,
        String mean,
        String max,
        String typicalRange) {
      this.label = label;
      this.count = count;
      this.min = min;
      this.median = median;
      this.mean = mean;
      this.max = max;
      this.typicalRange = typicalRange;
    }

    public String getLabel() {
      return label;
    }

    public int getCount() {
      return count;
    }

    public String getMin() {
      return min;
    }

    public String getMedian() {
      return median;
    }

    public String getMean() {
      return mean;
    }

    public String getMax() {
      return max;
    }

    public String getTypicalRange() {
      return typicalRange;
    }
  }

  /**
   * One formatted listing of the result table. It also keeps the Item it was made from, so a view
   * can hand the selected listing to another use case (for example the wishlist).
   */
  public static class ListingRow {
    private final Item item;
    private final String itemId;
    private final String title;
    private final String price;
    private final String condition;
    private final String seller;
    private final String url;

    /** Construct a listing row. url may be empty when no link could be derived. */
    public ListingRow(
        Item item,
        String itemId,
        String title,
        String price,
        String condition,
        String seller,
        String url) {
      this.item = item;
      this.itemId = itemId;
      this.title = title;
      this.price = price;
      this.condition = condition;
      this.seller = seller;
      this.url = url;
    }

    /** Returns the entity this row was made from. */
    public Item getItem() {
      return item;
    }

    public String getItemId() {
      return itemId;
    }

    public String getTitle() {
      return title;
    }

    public String getPrice() {
      return price;
    }

    public String getCondition() {
      return condition;
    }

    public String getSeller() {
      return seller;
    }

    public String getUrl() {
      return url;
    }
  }
}
