package Views.Sellers.EstimateNetProfit;

import DataAccess.APIDataAccessObject;
import InterfaceAdapters.Sellers.EstimateNetProfit.EstimateNetProfitController;
import InterfaceAdapters.Sellers.EstimateNetProfit.EstimateNetProfitPresenter;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitInputBoundary;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitInteractor;
import java.io.IOException;

/** Factory for creating the Estimate Net Profit view and its dependencies. */
public class EstimateNetProfitFactory {

  /**
   * Creates the Estimate Net Profit view and wires its dependencies.
   *
   * @return the fully configured Estimate Net Profit view
   * @throws IOException if the eBay API configuration cannot be loaded
   */
  public static EstimateNetProfitView createView() throws IOException {
    EstimateNetProfitPresenter presenter = new EstimateNetProfitPresenter();

    APIDataAccessObject dataAccess =
        new APIDataAccessObject("src/main/resources/ebay-config-default.yaml");

    EstimateNetProfitInputBoundary interactor =
        new EstimateNetProfitInteractor(dataAccess, presenter);

    EstimateNetProfitController controller = new EstimateNetProfitController(interactor);

    return new EstimateNetProfitView(controller, presenter);
  }

  private EstimateNetProfitFactory() {}
}
