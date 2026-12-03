package InterfaceAdapters;

import Views.Sellers.EstimateNetProfit.EstimateNetProfitFactory;
import Views.Sellers.EstimateNetProfit.EstimateNetProfitView;
import java.io.IOException;
import javax.swing.JOptionPane;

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
    try {
      EstimateNetProfitView view = EstimateNetProfitFactory.createView();
      view.setVisible(true);
    } catch (IOException e) {
      JOptionPane.showMessageDialog(
          null, "Unable to load eBay API configuration.", "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  /** Opens the Selling Priority flow. */
  public void openSellingPriority() {
    // Navigation will be connected after the Selling Priority View is available.
  }
}
