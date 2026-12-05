package UnitTests.Sellers.EstimateNetProfit;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import Entities.Item;
import UseCases.Sellers.EstimateNetProfit.EbayFeeStrategy;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitDataAccessInterface;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitInputData;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitInteractor;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitOutputBoundary;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitOutputData;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

/** Tests for the EstimateNetProfitInteractor. */
class EstimateNetProfitInteractorTest {
  /** Simple output boundary used to capture the interactor output during testing. */
  private static class TestOutputBoundary implements EstimateNetProfitOutputBoundary {

    private EstimateNetProfitOutputData outputData;

    @Override
    public void present(EstimateNetProfitOutputData outputData) {
      this.outputData = outputData;
    }

    public EstimateNetProfitOutputData getOutputData() {
      return outputData;
    }
  }

  /** Tests the market price statistics calculation. */
  @Test
  void testMarketPriceStatistics() throws Exception {
    ArrayList<Item> items = new ArrayList<>();

    items.add(new Item("1", "Item 1", 100.0, "CAD", "New", "Electronics", 98.0));
    items.add(new Item("2", "Item 2", 200.0, "CAD", "New", "Electronics", 97.0));
    items.add(new Item("3", "Item 3", 300.0, "CAD", "New", "Electronics", 96.0));

    EstimateNetProfitDataAccessInterface dataAccess = searchTerm -> items;

    TestOutputBoundary outputBoundary = new TestOutputBoundary();

    EstimateNetProfitInteractor interactor =
        new EstimateNetProfitInteractor(dataAccess, outputBoundary, new EbayFeeStrategy());

    EstimateNetProfitInputData input =
        new EstimateNetProfitInputData("headphones", 250.0, 20.0, 20.0, 5.0);

    interactor.execute(input);

    EstimateNetProfitOutputData output = outputBoundary.getOutputData();

    assertEquals(100.0, output.getLowestMarketPrice());
    assertEquals(300.0, output.getHighestMarketPrice());
    assertEquals(200.0, output.getAverageMarketPrice());
    assertEquals(3, output.getNumberOfListings());
  }

  /** Tests the net profit calculation. */
  @Test
  void testNetProfitCalculation() throws Exception {
    ArrayList<Item> items = new ArrayList<>();

    EstimateNetProfitDataAccessInterface dataAccess = searchTerm -> items;

    TestOutputBoundary outputBoundary = new TestOutputBoundary();

    EstimateNetProfitInteractor interactor =
        new EstimateNetProfitInteractor(dataAccess, outputBoundary, new EbayFeeStrategy());
    EstimateNetProfitInputData input =
        new EstimateNetProfitInputData("headphones", 250.0, 20.0, 20.0, 5.0);

    interactor.execute(input);

    EstimateNetProfitOutputData output = outputBoundary.getOutputData();

    assertEquals(37.12, output.getEbayFee(), 0.01);
    assertEquals(62.12, output.getTotalSellingCost(), 0.01);
    assertEquals(187.88, output.getNetProfit(), 0.01);
    assertEquals(75.152, output.getProfitMargin(), 0.01);
  }

  /** Tests that NaN is rejected as an invalid financial input. */
  @Test
  void testRejectsNonFiniteInput() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new EstimateNetProfitInputData("laptop", Double.NaN, 20.0, 10.0, 5.0));
  }

  /** Tests that positive infinity is rejected as an invalid financial input. */
  @Test
  void testRejectsInfiniteInput() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new EstimateNetProfitInputData("laptop", Double.POSITIVE_INFINITY, 20.0, 10.0, 5.0));
  }
}
