package UseCases.Sellers.EstimateNetProfit;

/** Output boundary for the Estimate Net Profit use case. */
public interface EstimateNetProfitOutputBoundary {

  /**
   * Presents the output data from the Estimate Net Profit use case.
   *
   * @param outputData the output data to present
   */
  void present(EstimateNetProfitOutputData outputData);
}
