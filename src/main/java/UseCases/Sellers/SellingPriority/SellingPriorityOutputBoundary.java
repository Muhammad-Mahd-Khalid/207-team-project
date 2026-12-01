package UseCases.Sellers.SellingPriority;

import Entities.Item;
import java.util.List;

/** Output boundary for the Selling Priority use case. */
public interface SellingPriorityOutputBoundary {

  /** Presents the successfully calculated selling priorities. */
  void prepareSuccessView(SellingPriorityOutputData outputData);

  /** Presents an error message when the use case cannot be completed. */
  void prepareFailView(String errorMessage);

  /**
   * Presents the eBay search results.
   *
   * @param items the matching eBay items
   */
  default void prepareSearchResultsView(List<Item> items) {
    throw new UnsupportedOperationException("Search results are not supported.");
  }
}
