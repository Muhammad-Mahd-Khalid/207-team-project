package InterfaceAdapters.Sellers.EstimateNetProfit;

import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitInputBoundary;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitInputData;

import java.io.IOException;

/** Controller for the Estimate Net Profit use case. */
public class EstimateNetProfitController {

  private final EstimateNetProfitInputBoundary inputBoundary;

  /**
   * Creates an EstimateNetProfitController.
   *
   * @param inputBoundary the input boundary for the use case
   */
  public EstimateNetProfitController(EstimateNetProfitInputBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  /**
   * Executes the Estimate Net Profit use case using the given seller inputs.
   *
   * @param searchTerm the item search term
   * @param targetSellingPrice the target selling price
   * @param buyerShippingCharge the shipping charge paid by the buyer
   * @param sellerShippingCost the shipping cost paid by the seller
   * @param packagingCost the packaging cost
   * @throws IOException if market data cannot be retrieved
   */
  public void execute(
      String searchTerm,
      double targetSellingPrice,
      double buyerShippingCharge,
      double sellerShippingCost,
      double packagingCost)
      throws IOException {

    EstimateNetProfitInputData inputData =
        new EstimateNetProfitInputData(
            searchTerm, targetSellingPrice, buyerShippingCharge, sellerShippingCost, packagingCost);

    inputBoundary.execute(inputData);
  }
}
