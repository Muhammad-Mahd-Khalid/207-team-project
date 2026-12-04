package UnitTests.ItemPricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import Entities.Item;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingController;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingPresenter;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingState;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingViewModel;
import UseCases.Buyers.ItemPricing.ItemPricingDataAccessInterface;
import UseCases.Buyers.ItemPricing.ItemPricingInputBoundary;
import UseCases.Buyers.ItemPricing.ItemPricingInputData;
import UseCases.Buyers.ItemPricing.ItemPricingInteractor;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData.PriceStatistics;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData.ReliabilityStatistics;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests for the UC3 controller, presenter and view model, using fakes at both boundaries. */
class ItemPricingAdapterTest {

  private static Item item(String id, double price, String condition, Double feedback) {
    return new Item(id, "Camera " + id, price, "USD", condition, "Cameras", feedback);
  }

  private static ItemPricingOutputData sampleData(int forParts, int outliers, boolean known) {
    final PriceStatistics all = new PriceStatistics(5, 100, 300, 200, 190, 150, 250, true);
    final PriceStatistics used = new PriceStatistics(2, 100, 120, 110, 110, 100, 120, false);
    final Map<String, PriceStatistics> byCondition = new LinkedHashMap<>();
    byCondition.put("Used", used);
    final Map<String, Integer> levels = new LinkedHashMap<>();
    levels.put("High", 3);
    final ReliabilityStatistics reliability =
        known
            ? new ReliabilityStatistics("High", 99.5, 60.0, 5, 0, levels)
            : new ReliabilityStatistics(
                ItemPricingOutputData.LEVEL_UNKNOWN, null, null, 2, 3, levels);
    final List<Item> items = new ArrayList<>();
    items.add(item("v1|123456789012|0", 1234.5, "Used", 99.5));
    items.add(item("abc", 50, null, null));
    return new ItemPricingOutputData(
        "camera", "USD", all, byCondition, reliability, items, forParts, outliers);
  }

  @Test
  void controllerBuildsInputDataAndCallsInteractor() {
    final List<String> terms = new ArrayList<>();
    final ItemPricingInputBoundary spy =
        new ItemPricingInputBoundary() {
          @Override
          public void execute(ItemPricingInputData inputData) {
            terms.add("called");
          }
        };
    new ItemPricingController(spy).execute("camera");
    assertEquals(Arrays.asList("called"), terms);
  }

  @Test
  void controllerPassesSearchTermThroughRealInteractor() {
    final List<String> requested = new ArrayList<>();
    final ItemPricingDataAccessInterface dao =
        term -> {
          requested.add(term);
          throw new IOException("offline");
        };
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    final ItemPricingController controller =
        new ItemPricingController(
            new ItemPricingInteractor(dao, new ItemPricingPresenter(viewModel)));

    controller.execute("  camera ");

    assertEquals(Arrays.asList("camera"), requested);
    assertTrue(viewModel.getState().hasError());
    assertEquals(
        "Could not retrieve data from eBay. Please try again.",
        viewModel.getState().getErrorMessage());
  }

  @Test
  void presenterFormatsSuccessState() {
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    new ItemPricingPresenter(viewModel).prepareSuccessView(sampleData(2, 1, true));
    final ItemPricingState state = viewModel.getState();

    assertFalse(state.hasError());
    assertNull(state.getErrorMessage());
    assertEquals("camera", state.getSearchTerm());
    assertEquals(2, state.getPriceRows().size());
    assertEquals("All conditions", state.getPriceRows().get(0).getLabel());
    assertEquals("100.00 USD", state.getPriceRows().get(0).getMin());
    assertEquals("190.00 USD", state.getPriceRows().get(0).getMedian());
    assertEquals("150.00 USD - 250.00 USD", state.getPriceRows().get(0).getTypicalRange());
    assertEquals("Used", state.getPriceRows().get(1).getLabel());
    assertEquals("", state.getPriceRows().get(1).getTypicalRange());
    assertEquals("High", state.getReliabilityLevel());
    assertTrue(state.getReliabilityDetail().contains("99.5%"));
    assertTrue(state.getReliabilityDetail().contains("60.0%"));
  }

  @Test
  void presenterFormatsListings() {
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    new ItemPricingPresenter(viewModel).prepareSuccessView(sampleData(0, 0, true));
    final List<ItemPricingState.ListingRow> rows = viewModel.getState().getListings();

    assertEquals("v1|123456789012|0", rows.get(0).getItem().getItemId());
    assertEquals("1,234.50 USD", rows.get(0).getPrice());
    assertEquals("99.5% positive", rows.get(0).getSeller());
    assertEquals("https://www.ebay.com/itm/123456789012", rows.get(0).getUrl());
    assertEquals("Not specified", rows.get(1).getCondition());
    assertEquals("Seller rating unknown", rows.get(1).getSeller());
    assertEquals("", rows.get(1).getUrl());
  }

  @Test
  void presenterNotesReflectExclusions() {
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    final ItemPricingPresenter presenter = new ItemPricingPresenter(viewModel);

    presenter.prepareSuccessView(sampleData(2, 1, true));
    assertEquals(3, viewModel.getState().getNotes().size());

    presenter.prepareSuccessView(sampleData(0, 0, true));
    assertEquals(1, viewModel.getState().getNotes().size());
    assertTrue(viewModel.getState().getNotes().get(0).contains("shipping"));
  }

  @Test
  void presenterExplainsMissingReliability() {
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    new ItemPricingPresenter(viewModel).prepareSuccessView(sampleData(0, 0, false));

    assertEquals(ItemPricingOutputData.LEVEL_UNKNOWN, viewModel.getState().getReliabilityLevel());
    assertTrue(viewModel.getState().getReliabilityDetail().contains("2 of 5"));
  }

  @Test
  void presenterFailViewSetsErrorOnly() {
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    new ItemPricingPresenter(viewModel).prepareFailView("No data found for \"x\".");

    assertTrue(viewModel.getState().hasError());
    assertEquals("No data found for \"x\".", viewModel.getState().getErrorMessage());
    assertTrue(viewModel.getState().getPriceRows().isEmpty());
    assertTrue(viewModel.getState().getListings().isEmpty());
  }

  @Test
  void viewModelNotifiesListenersOnSetState() {
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    final List<String> fired = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> fired.add(event.getPropertyName()));

    new ItemPricingPresenter(viewModel).prepareFailView("boom");

    assertEquals(Arrays.asList(ItemPricingViewModel.STATE_PROPERTY), fired);
  }

  @Test
  void viewModelStartsEmpty() {
    final ItemPricingState state = new ItemPricingViewModel().getState();
    assertFalse(state.hasError());
    assertTrue(state.getPriceRows().isEmpty());
  }
}
