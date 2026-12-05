package UnitTests.Sellers.EstimateNetProfit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import InterfaceAdapters.Sellers.EstimateNetProfit.EstimateNetProfitPresenter;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitOutputData;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

/** Tests for the EstimateNetProfitPresenter. */
class EstimateNetProfitPresenterTest {

  /** Tests formatting of currency and profit margin values. */
  @Test
  void testFinancialValueFormatting() {
    EstimateNetProfitPresenter presenter = new EstimateNetProfitPresenter();

    EstimateNetProfitOutputData outputData =
        new EstimateNetProfitOutputData(
            37.12, 62.12, 187.88, 75.152, 100.0, 300.0, 200.0, 3, new ArrayList<>());

    presenter.present(outputData);

    assertEquals("$37.12", presenter.getEbayFee());
    assertEquals("$62.12", presenter.getTotalSellingCost());
    assertEquals("$187.88", presenter.getNetProfit());
    assertEquals("75.15%", presenter.getProfitMargin());
  }

  /** Tests formatting of market price statistics when listings are available. */
  @Test
  void testMarketDataFormatting() {
    EstimateNetProfitPresenter presenter = new EstimateNetProfitPresenter();

    EstimateNetProfitOutputData outputData =
        new EstimateNetProfitOutputData(
            37.12, 62.12, 187.88, 75.152, 100.0, 300.0, 200.0, 3, new ArrayList<>());

    presenter.present(outputData);

    assertEquals("$100.00", presenter.getLowestMarketPrice());
    assertEquals("$300.00", presenter.getHighestMarketPrice());
    assertEquals("$200.00", presenter.getAverageMarketPrice());
    assertEquals("3", presenter.getNumberOfListings());
    assertTrue(presenter.hasMarketData());
  }

  /** Tests that market prices are shown as N/A when no listings are available. */
  @Test
  void testNoMarketData() {
    EstimateNetProfitPresenter presenter = new EstimateNetProfitPresenter();

    EstimateNetProfitOutputData outputData =
        new EstimateNetProfitOutputData(
            37.12, 62.12, 187.88, 75.152, 0.0, 0.0, 0.0, 0, new ArrayList<>());

    presenter.present(outputData);

    assertEquals("N/A", presenter.getLowestMarketPrice());
    assertEquals("N/A", presenter.getHighestMarketPrice());
    assertEquals("N/A", presenter.getAverageMarketPrice());
    assertEquals("0", presenter.getNumberOfListings());
    assertFalse(presenter.hasMarketData());
  }

  /** Tests that the presenter rejects null output data. */
  @Test
  void testNullOutputData() {
    EstimateNetProfitPresenter presenter = new EstimateNetProfitPresenter();

    try {
      presenter.present(null);
    } catch (IllegalArgumentException exception) {
      assertEquals("Output data cannot be null.", exception.getMessage());
      return;
    }

    throw new AssertionError("Expected IllegalArgumentException.");
  }
}
