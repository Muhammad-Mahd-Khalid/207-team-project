package UseCases.Sellers.EstimateNetProfit;

import java.io.IOException;

/** Input boundary for the Estimate Net Profit use case. */
public interface EstimateNetProfitInputBoundary {

  /**
   * Executes the Estimate Net Profit use case.
   *
   * @param inputData the input data for the estimate
   * @throws IOException if market data cannot be retrieved
   */
  void execute(EstimateNetProfitInputData inputData) throws IOException;
}
