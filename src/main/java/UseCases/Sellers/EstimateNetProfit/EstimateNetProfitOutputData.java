package UseCases.Sellers.EstimateNetProfit;

import java.util.List;

/** Stores the results of the estimated net profit analysis. */
public class EstimateNetProfitOutputData {

  private final double ebayFee;
  private final double totalSellingCost;
  private final double netProfit;
  private final double profitMargin;

  private final double lowestMarketPrice;
  private final double highestMarketPrice;
  private final double averageMarketPrice;
  private final int numberOfListings;

  // Stores the five automatically generated price scenarios.
  private final List<PriceScenario> priceScenarios;

  /** Creates output data for the Estimate Net Profit use case. */
  public EstimateNetProfitOutputData(
      double ebayFee,
      double totalSellingCost,
      double netProfit,
      double profitMargin,
      double lowestMarketPrice,
      double highestMarketPrice,
      double averageMarketPrice,
      int numberOfListings,
      List<PriceScenario> priceScenarios) {
    this.ebayFee = ebayFee;
    this.totalSellingCost = totalSellingCost;
    this.netProfit = netProfit;
    this.profitMargin = profitMargin;
    this.lowestMarketPrice = lowestMarketPrice;
    this.highestMarketPrice = highestMarketPrice;
    this.averageMarketPrice = averageMarketPrice;
    this.numberOfListings = numberOfListings;
    this.priceScenarios = List.copyOf(priceScenarios);
  }

  public double getEbayFee() {
    return ebayFee;
  }

  public double getTotalSellingCost() {
    return totalSellingCost;
  }

  public double getNetProfit() {
    return netProfit;
  }

  public double getProfitMargin() {
    return profitMargin;
  }

  public double getLowestMarketPrice() {
    return lowestMarketPrice;
  }

  public double getHighestMarketPrice() {
    return highestMarketPrice;
  }

  public double getAverageMarketPrice() {
    return averageMarketPrice;
  }

  public int getNumberOfListings() {
    return numberOfListings;
  }

  public List<PriceScenario> getPriceScenarios() {
    return priceScenarios;
  }

  /** Stores the estimated results for one selling price scenario. */
  public static class PriceScenario {

    private final double sellingPrice;
    private final double ebayFee;
    private final double totalSellingCost;
    private final double netProfit;
    private final double profitMargin;

    /**
     * Creates output data for one price scenario.
     *
     * @param sellingPrice the proposed selling price
     * @param ebayFee the estimated eBay fee
     * @param totalSellingCost the total selling cost
     * @param netProfit the estimated net profit
     * @param profitMargin the estimated profit margin
     */
    public PriceScenario(
        double sellingPrice,
        double ebayFee,
        double totalSellingCost,
        double netProfit,
        double profitMargin) {
      this.sellingPrice = sellingPrice;
      this.ebayFee = ebayFee;
      this.totalSellingCost = totalSellingCost;
      this.netProfit = netProfit;
      this.profitMargin = profitMargin;
    }

    public double getSellingPrice() {
      return sellingPrice;
    }

    public double getEbayFee() {
      return ebayFee;
    }

    public double getTotalSellingCost() {
      return totalSellingCost;
    }

    public double getNetProfit() {
      return netProfit;
    }

    public double getProfitMargin() {
      return profitMargin;
    }
  }
}
