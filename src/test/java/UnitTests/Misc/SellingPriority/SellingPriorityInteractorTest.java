package UnitTests.Misc.SellingPriority;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import Entities.Item;
import UseCases.Sellers.SellingPriority.SellingPriorityDataAccessInterface;
import UseCases.Sellers.SellingPriority.SellingPriorityInputData;
import UseCases.Sellers.SellingPriority.SellingPriorityInteractor;
import UseCases.Sellers.SellingPriority.SellingPriorityItemInputData;
import UseCases.Sellers.SellingPriority.SellingPriorityItemOutputData;
import UseCases.Sellers.SellingPriority.SellingPriorityOutputBoundary;
import UseCases.Sellers.SellingPriority.SellingPriorityOutputData;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Unit tests for the Selling Priority interactor. */
class SellingPriorityInteractorTest {

  private static final double DELTA = 0.0001;

  /** Records which output method the interactor calls. */
  private static class RecordingPresenter implements SellingPriorityOutputBoundary {

    private SellingPriorityOutputData success;
    private String failure;

    @Override
    public void prepareSuccessView(SellingPriorityOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      failure = errorMessage;
    }
  }

  private static SellingPriorityItemInputData input(
      String name, String idealPrice, int preparationTime) {
    return new SellingPriorityItemInputData(
        name, "New", "Electronics", new BigDecimal(idealPrice), preparationTime);
  }

  private static Item listing(String id, double price, String currency) {
    return new Item(id, "Listing " + id, price, currency, "New", "Electronics", null);
  }

  private static RecordingPresenter execute(
      SellingPriorityDataAccessInterface dataAccess, List<SellingPriorityItemInputData> items) {
    RecordingPresenter presenter = new RecordingPresenter();
    SellingPriorityInteractor interactor = new SellingPriorityInteractor(dataAccess, presenter);
    interactor.execute(new SellingPriorityInputData(items));
    return presenter;
  }

  @Test
  void calculatesScoresAndSortsItemsByTotalScore() {
    RecordingPresenter presenter =
        execute(
            (name, condition, category) -> {
              if (name.equals("Laptop")) {
                return Arrays.asList(listing("1", 120.0, "USD"), listing("2", 100.0, "USD"));
              }
              return Arrays.asList(listing("3", 90.0, "USD"), listing("4", 80.0, "USD"));
            },
            Arrays.asList(input("Laptop", "100", 20), input("Phone", "100", 10)));

    assertNull(presenter.failure);
    assertNotNull(presenter.success);

    List<SellingPriorityItemOutputData> results = presenter.success.getItems();
    assertEquals(2, results.size());

    assertEquals("Laptop", results.get(0).getItemName());
    assertEquals(100.0, results.get(0).getMarketScore(), DELTA);
    assertEquals(100.0 / 3.0, results.get(0).getPreparationScore(), DELTA);
    assertEquals(80.0, results.get(0).getTotalScore(), DELTA);

    assertEquals("Phone", results.get(1).getItemName());
    assertEquals(0.0, results.get(1).getMarketScore(), DELTA);
    assertEquals(50.0, results.get(1).getPreparationScore(), DELTA);
    assertEquals(15.0, results.get(1).getTotalScore(), DELTA);
  }

  @Test
  void zeroPreparationTimeReceivesFullPreparationScore() {
    RecordingPresenter presenter =
        execute(
            (name, condition, category) -> Collections.singletonList(listing("1", 120.0, "USD")),
            Arrays.asList(input("No Prep", "100", 0), input("Needs Prep", "100", 10)));

    assertNotNull(presenter.success);
    assertEquals(100.0, presenter.success.getItems().get(0).getPreparationScore(), DELTA);
  }

  @Test
  void allZeroPreparationTimesReceiveFullPreparationScores() {
    RecordingPresenter presenter =
        execute(
            (name, condition, category) -> Collections.singletonList(listing("1", 120.0, "USD")),
            Arrays.asList(input("First", "100", 0), input("Second", "100", 0)));

    assertNotNull(presenter.success);
    for (SellingPriorityItemOutputData item : presenter.success.getItems()) {
      assertEquals(100.0, item.getPreparationScore(), DELTA);
    }
  }

  @Test
  void invalidInputShowsFailureWithoutCallingDataAccess() {
    RecordingPresenter presenter =
        execute(
            (name, condition, category) -> {
              throw new AssertionError("Data access should not be called for invalid input.");
            },
            Collections.singletonList(input("Laptop", "0", 10)));

    assertNull(presenter.success);
    assertNotNull(presenter.failure);
  }

  @Test
  void emptyItemListShowsFailure() {
    RecordingPresenter presenter =
        execute(
            (name, condition, category) -> {
              throw new AssertionError("Data access should not be called for an empty list.");
            },
            Collections.emptyList());

    assertNull(presenter.success);
    assertEquals("Please provide at least one item.", presenter.failure);
  }

  @Test
  void noComparableListingsShowsFailure() {
    RecordingPresenter presenter =
        execute(
            (name, condition, category) -> Collections.emptyList(),
            Collections.singletonList(input("Unknown", "100", 10)));

    assertNull(presenter.success);
    assertEquals("No comparable listings were found for this item.", presenter.failure);
  }

  @Test
  void listingsWithoutValidUsdPricesShowFailure() {
    RecordingPresenter presenter =
        execute(
            (name, condition, category) -> Collections.singletonList(listing("1", 120.0, "CAD")),
            Collections.singletonList(input("Laptop", "100", 10)));

    assertNull(presenter.success);
    assertEquals("No valid USD comparable listings were found.", presenter.failure);
  }

  @Test
  void dataAccessFailureShowsFailure() {
    RecordingPresenter presenter =
        execute(
            (name, condition, category) -> {
              throw new IOException("Connection failed");
            },
            Collections.singletonList(input("Laptop", "100", 10)));

    assertNull(presenter.success);
    assertEquals(
        "Unable to retrieve comparable eBay listings: Connection failed", presenter.failure);
  }
}
