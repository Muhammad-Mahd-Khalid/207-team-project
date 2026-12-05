package InterfaceAdapters.Sellers;

import DataAccess.APIDataAccessObject;
import InterfaceAdapters.Sellers.SellingPriority.SellingPriorityController;
import InterfaceAdapters.Sellers.SellingPriority.SellingPriorityPresenter;
import UseCases.Sellers.SellingPriority.SellingPriorityInteractor;
import Views.Sellers.EstimateNetProfit.EstimateNetProfitFactory;
import Views.Sellers.EstimateNetProfit.EstimateNetProfitView;
import Views.Sellers.SellingPriority.SellingPriorityView;
import java.io.IOException;
import javax.swing.JOptionPane;

/** Controller for routing sellers to the appropriate use case. */
public class SellerItemSelectionController {

  private static final String API_CONFIG_PATH = "src/main/resources/ebay-config.yaml";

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
      showInitializationError(e);
    }
  }

  /** Opens the Selling Priority flow. */
  public void openSellingPriority() {
    try {
      SellingPriorityPresenter presenter = new SellingPriorityPresenter();

      APIDataAccessObject dataAccessObject = new APIDataAccessObject(API_CONFIG_PATH);

      SellingPriorityInteractor interactor =
          new SellingPriorityInteractor(dataAccessObject, presenter);

      SellingPriorityController controller = new SellingPriorityController(interactor);

      new SellingPriorityView(controller, presenter);

    } catch (IOException e) {
      showInitializationError(e);
    }
  }

  /** Displays an error when a use case cannot be initialized. */
  private void showInitializationError(IOException e) {
    JOptionPane.showMessageDialog(
        null,
        "Unable to initialize the eBay API: " + e.getMessage(),
        "Initialization Error",
        JOptionPane.ERROR_MESSAGE);
  }
}
