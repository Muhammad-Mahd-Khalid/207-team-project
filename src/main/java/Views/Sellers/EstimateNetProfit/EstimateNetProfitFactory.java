package Views.Sellers.EstimateNetProfit;

import InterfaceAdapters.Sellers.EstimateNetProfit.EstimateNetProfitController;
import InterfaceAdapters.Sellers.EstimateNetProfit.EstimateNetProfitPresenter;
import UseCases.Sellers.EstimateNetProfit.EbayFeeStrategy;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitDataAccessInterface;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitInteractor;

/** Factory for creating the Estimate Net Profit view and its dependencies. */
public class EstimateNetProfitFactory {

  /**
   * Creates the Estimate Net Profit view and wires its dependencies.
   *
   * @param dataAccess the data access interface shared by the application
   * @return the configured Estimate Net Profit view
   */
  public static EstimateNetProfitView createView(EstimateNetProfitDataAccessInterface dataAccess) {

    EstimateNetProfitPresenter presenter = new EstimateNetProfitPresenter();

    EbayFeeStrategy feeStrategy = new EbayFeeStrategy();

    EstimateNetProfitInteractor interactor =
        new EstimateNetProfitInteractor(dataAccess, presenter, feeStrategy);

    EstimateNetProfitController controller = new EstimateNetProfitController(interactor);

    return new EstimateNetProfitView(controller, presenter);
  }

  private EstimateNetProfitFactory() {}
}
