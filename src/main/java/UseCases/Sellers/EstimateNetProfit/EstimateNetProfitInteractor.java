package UseCases.Sellers.EstimateNetProfit;

import Entities.Item;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Interactor for estimating the net profit of an eBay item. */
public class EstimateNetProfitInteractor implements EstimateNetProfitInputBoundary {

  private final EstimateNetProfitDataAccessInterface dataAccess;
  private final EstimateNetProfitOutputBoundary outputBoundary;
  private final SellingFeeStrategy feeStrategy;

  /**
   * Creates an EstimateNetProfitInteractor with the given data access object.
   *
   * @param dataAccess the data access object used to retrieve market data
   * @param outputBoundary the output boundary used to present the result
   */
  public EstimateNetProfitInteractor(
      EstimateNetProfitDataAccessInterface dataAccess,
      EstimateNetProfitOutputBoundary outputBoundary,
      SellingFeeStrategy feeStrategy) {

    this.dataAccess = dataAccess;
    this.outputBoundary = outputBoundary;
    this.feeStrategy = feeStrategy;
  }

  /**
   * Estimates the net profit of an item based on the seller's input.
   *
   * @param inputData the input data for the estimate
   * @throws IOException if the market data cannot be retrieved
   */
  @Override
  public void execute(EstimateNetProfitInputData inputData) throws IOException {

    List<Item> marketItems = dataAccess.getItemsForSearchTerm(inputData.getSearchTerm());

    double saleAmount = inputData.getTargetSellingPrice() + inputData.getBuyerShippingCharge();

    double ebayFee = feeStrategy.calculateFee(saleAmount);
    double totalSellingCost =
        ebayFee + inputData.getSellerShippingCost() + inputData.getPackagingCost();

    double netProfit = inputData.getTargetSellingPrice() - totalSellingCost;

    double profitMargin = 0.0;
    if (inputData.getTargetSellingPrice() != 0.0) {
      profitMargin = (netProfit / inputData.getTargetSellingPrice()) * 100.0;
    }

    double lowestMarketPrice = 0.0;
    double highestMarketPrice = 0.0;
    double averageMarketPrice = 0.0;
    int numberOfListings = marketItems.size();

    if (!marketItems.isEmpty()) {
      lowestMarketPrice = Double.MAX_VALUE;
      highestMarketPrice = Double.MIN_VALUE;

      double totalMarketPrice = 0.0;

      for (Item item : marketItems) {
        double price = item.getPrice();

        lowestMarketPrice = Math.min(lowestMarketPrice, price);
        highestMarketPrice = Math.max(highestMarketPrice, price);
        totalMarketPrice += price;
      }

      averageMarketPrice = totalMarketPrice / numberOfListings;
    }

    // Generate five selling price scenarios around the target price.
    double[] priceMultipliers = {0.8, 0.9, 1.0, 1.1, 1.2};

    List<EstimateNetProfitOutputData.PriceScenario> priceScenarios = new ArrayList<>();

    for (double multiplier : priceMultipliers) {
      double scenarioPrice = inputData.getTargetSellingPrice() * multiplier;

      EstimateNetProfitOutputData.PriceScenario scenario =
          calculatePriceScenario(
              scenarioPrice,
              inputData.getBuyerShippingCharge(),
              inputData.getSellerShippingCost(),
              inputData.getPackagingCost());

      priceScenarios.add(scenario);
    }

    EstimateNetProfitOutputData outputData =
        new EstimateNetProfitOutputData(
            ebayFee,
            totalSellingCost,
            netProfit,
            profitMargin,
            lowestMarketPrice,
            highestMarketPrice,
            averageMarketPrice,
            numberOfListings,
            priceScenarios);

    outputBoundary.present(outputData);
  }

  /**
   * Calculates the estimated financial results for one selling price scenario.
   *
   * @param sellingPrice the proposed selling price
   * @param buyerShippingCharge the shipping charge paid by the buyer
   * @param sellerShippingCost the shipping cost paid by the seller
   * @param packagingCost the packaging cost
   * @return the calculated price scenario
   */
  private EstimateNetProfitOutputData.PriceScenario calculatePriceScenario(
      double sellingPrice,
      double buyerShippingCharge,
      double sellerShippingCost,
      double packagingCost) {

    double saleAmount = sellingPrice + buyerShippingCharge;
    double ebayFee = feeStrategy.calculateFee(saleAmount);

    double totalSellingCost = ebayFee + sellerShippingCost + packagingCost;

    double netProfit = sellingPrice - totalSellingCost;

    double profitMargin = 0.0;
    if (sellingPrice != 0.0) {
      profitMargin = (netProfit / sellingPrice) * 100.0;
    }

    return new EstimateNetProfitOutputData.PriceScenario(
        sellingPrice, ebayFee, totalSellingCost, netProfit, profitMargin);
  }
}
