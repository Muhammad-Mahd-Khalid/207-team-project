package UseCases.Sellers.SellingPriority;

/** Input boundary for the Selling Priority use case. */
public interface SellingPriorityInputBoundary {

  /** Executes the Selling Priority use case with the given input data. */
  void execute(SellingPriorityInputData inputData);

  /**
   * Searches eBay listings using a product search term.
   *
   * @param searchTerm the keyword entered by the seller
   */
  default void searchItems(String searchTerm) {
    throw new UnsupportedOperationException("Search is not supported.");
  }
}
