package UseCases.Sellers.SellingPriority;

import Entities.Item;
import java.io.IOException;
import java.util.List;

/** Interface for accessing comparable eBay listings for the Selling Priority use case. */
public interface SellingPriorityDataAccessInterface {

  /**
   * Returns eBay listings that are comparable to the seller's item.
   *
   * @return a list of comparable eBay Item entities
   */
  List<Item> getComparableItems(String itemName, String condition, String category)
      throws IOException;

  /**
   * Searches eBay listings using a product search term.
   *
   * @return a list of matching eBay Item entities
   */
  default List<Item> getItemsForSearchTerm(String searchTerm) throws IOException {
    throw new UnsupportedOperationException("Search is not supported.");
  }
}
