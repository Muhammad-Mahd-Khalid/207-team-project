package InterfaceAdapters;

/** Controller for routing sellers to the appropriate use case. */
public class SellerItemSelectionController {

  /** Creates a SellerItemSelectionController. */
  public SellerItemSelectionController() {}

  /**
   * Handles the seller's item quantity selection.
   *
   * @param sellMultipleItems true if the seller wants to sell multiple items
   */
  public void selectItemQuantity(boolean sellMultipleItems) {
    if (sellMultipleItems) {
      openSellingPriority();
    } else {
      openEstimateNetProfit();
    }
  }

  /** Opens the Estimate Net Profit flow. */
  public void openEstimateNetProfit() {
    // Navigation will be connected after the Estimate Net Profit View is created.
  }

  /** Opens the Selling Priority flow. */
  public void openSellingPriority() {
    // Navigation will be connected after the Selling Priority View is available.
  }
}
