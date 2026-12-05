package UseCases.Sellers.EstimateNetProfit;

/** Strategy interface for calculating marketplace selling fees. */
public interface SellingFeeStrategy {

  /**
   * Calculates the selling fee for a given sale amount.
   *
   * @param saleAmount the total sale amount
   * @return the calculated selling fee
   */
  double calculateFee(double saleAmount);
}
