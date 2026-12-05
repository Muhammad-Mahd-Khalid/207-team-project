package UseCases.Sellers.EstimateNetProfit;

/** Strategy for calculating estimated eBay US selling fees. */
public class EbayFeeStrategy implements SellingFeeStrategy {

  @Override
  public double calculateFee(double saleAmount) {
    double fee;

    if (saleAmount <= 7500.0) {
      fee = saleAmount * 0.136;
    } else {
      fee = 7500.0 * 0.136 + (saleAmount - 7500.0) * 0.0235;
    }

    if (saleAmount <= 10.0) {
      fee += 0.30;
    } else {
      fee += 0.40;
    }

    return fee;
  }
}
