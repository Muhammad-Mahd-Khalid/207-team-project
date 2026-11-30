package UnitTests.Misc.ItemPricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import Entities.Item;
import Entities.ItemFactory;
import UseCases.Buyers.ItemPricing.ItemPricingDataAccessInterface;
import UseCases.Buyers.ItemPricing.ItemPricingInputData;
import UseCases.Buyers.ItemPricing.ItemPricingInteractor;
import UseCases.Buyers.ItemPricing.ItemPricingOutputBoundary;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the Item Pricing interactor. Tests the core interactor logic using faked data to prevent needing
 * connectivity for smoketests.
 */
class ItemPricingInteractorTest {

  private static final ItemFactory FACTORY = new ItemFactory();
  private static final double DELTA = 0.0001;

  private static Item item(String id, String price, String currency, String condition) {
    return FACTORY.create(id, "Camera " + id, price, currency, condition, "Cameras", 99.5);
  }

  private static Item usd(String id, String price, String condition) {
    return item(id, price, "USD", condition);
  }

  private static Item withSeller(String id, Double feedbackPercent) {
    return FACTORY.create(id, "Camera " + id, "10.00", "USD", "New", "Cameras", feedbackPercent);
  }

  private static List<Item> pricedItems(String... prices) {
    List<Item> items = new ArrayList<>();
    for (int i = 0; i < prices.length; i++) {
      items.add(usd("p" + i, prices[i], "New"));
    }
    return items;
  }

  /** Fake Presenter class which doubles as a record for which view method was called. */
  private static class RecordingPresenter implements ItemPricingOutputBoundary {
    private ItemPricingOutputData success;
    private String failure;

    @Override
    public void prepareSuccessView(ItemPricingOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      failure = errorMessage;
    }
  }

  private static RecordingPresenter run(ItemPricingDataAccessInterface dao, String term) {
    RecordingPresenter presenter = new RecordingPresenter();
    new ItemPricingInteractor(dao, presenter).execute(new ItemPricingInputData(term));
    return presenter;
  }

  private static RecordingPresenter runWith(List<Item> items) {
    return run(term -> items, "camera");
  }

  /** Runs five sellers with the same feedback: exactly enough for an overall level. */
  private static ItemPricingOutputData.ReliabilityStatistics reliabilityForFiveSellers(
      double percent) {
    List<Item> items = new ArrayList<>();
    for (int i = 0; i < 5; i++) {
      items.add(withSeller("s" + i, percent));
    }
    return runWith(items).success.getReliabilityStatistics();
  }

  @Test
  void successComputesStatisticsOnDominantCurrency() {
    RecordingPresenter p =
        runWith(
            Arrays.asList(
                usd("1", "10.00", "New"),
                usd("2", "20.00", "New"),
                usd("3", "30.00", "Used"),
                usd("4", "40.00", "Used"),
                item("5", "999.00", "EUR", "New")));

    assertNull(p.failure);
    assertNotNull(p.success);
    assertEquals("USD", p.success.getCurrency());
    assertEquals("camera", p.success.getSearchTerm());
    ItemPricingOutputData.PriceStatistics s = p.success.getPriceStatistics();
    assertEquals(4, s.getCount());
    assertEquals(10.0, s.getMin(), DELTA);
    assertEquals(40.0, s.getMax(), DELTA);
    assertEquals(25.0, s.getMean(), DELTA);
    assertEquals(25.0, s.getMedian(), DELTA);
    assertEquals(17.5, s.getLowerQuartile(), DELTA);
    assertEquals(32.5, s.getUpperQuartile(), DELTA);
    assertTrue(s.isSpreadAvailable());
    assertEquals(4, p.success.getItems().size());
    assertEquals("1", p.success.getItems().get(0).getItemId());
  }

  @Test
  void noDataFailsWithMessage() {
    RecordingPresenter p = run(term -> Collections.emptyList(), "zzzz");
    assertNull(p.success);
    assertEquals("No data found for \"zzzz\".", p.failure);
  }

  @Test
  void apiFailureFailsWithMessage() {
    RecordingPresenter p =
        run(
            term -> {
              throw new IOException("boom");
            },
            "camera");
    assertNull(p.success);
    assertEquals("Could not retrieve data from eBay. Please try again.", p.failure);
  }

  @Test
  void blankSearchFailsWithoutCallingTheApi() {
    RecordingPresenter p =
        run(
            term -> {
              throw new AssertionError("must not be called");
            },
            "   ");
    assertEquals("Please enter an item to search for.", p.failure);
  }

  @Test
  void statisticsAreGroupedByConditionInDisplayOrder() {
    RecordingPresenter p =
        runWith(
            Arrays.asList(
                usd("1", "30.00", "Used"),
                usd("2", "40.00", "Used"),
                usd("3", "10.00", "New"),
                usd("4", "20.00", "New")));

    assertEquals(
        Arrays.asList("New", "Used"),
        new ArrayList<>(p.success.getStatisticsByCondition().keySet()));
    assertEquals(15.0, p.success.getStatisticsByCondition().get("New").getMedian(), DELTA);
    assertEquals(2, p.success.getStatisticsByCondition().get("Used").getCount());
  }

  @Test
  void conditionLabelsAreGroupedForDisplay() {
    RecordingPresenter p =
        runWith(
            Arrays.asList(
                usd("1", "10.00", "Brand New"),
                usd("2", "11.00", "New other (see details)"),
                usd("3", "12.00", "Excellent - Refurbished"),
                usd("4", "13.00", "Very Good"),
                usd("5", "14.00", "New with defects"),
                usd("6", "15.00", "Unknown"),
                usd("7", "16.00", "Mystery")));

    assertEquals(1, p.success.getStatisticsByCondition().get("New").getCount());
    assertEquals(1, p.success.getStatisticsByCondition().get("Open box").getCount());
    assertEquals(1, p.success.getStatisticsByCondition().get("Refurbished").getCount());
    assertEquals(2, p.success.getStatisticsByCondition().get("Used").getCount());
    assertEquals(2, p.success.getStatisticsByCondition().get("Not specified").getCount());
    assertEquals(
        Arrays.asList("New", "Open box", "Refurbished", "Used", "Not specified"),
        new ArrayList<>(p.success.getStatisticsByCondition().keySet()));
  }

  @Test
  void headlineCountEqualsSumOfConditionCounts() {
    RecordingPresenter p =
        runWith(
            Arrays.asList(
                usd("1", "10.00", "New"),
                usd("2", "20.00", "Used"),
                usd("3", "30.00", "Refurbished"),
                usd("4", "40.00", "Open box"),
                usd("5", "50.00", "Something odd")));
    int sum = 0;
    for (ItemPricingOutputData.PriceStatistics s : p.success.getStatisticsByCondition().values()) {
      sum += s.getCount();
    }
    assertEquals(p.success.getPriceStatistics().getCount(), sum);
    assertEquals(5, sum);
  }

  @Test
  void spreadIsHiddenForTinyGroups() {
    RecordingPresenter p =
        runWith(Arrays.asList(usd("1", "10.00", "New"), usd("2", "20.00", "New")));
    assertFalse(p.success.getPriceStatistics().isSpreadAvailable());
  }

  @Test
  void forPartsListingsAreExcludedFromEveryStatisticAndCounted() {
    RecordingPresenter p =
        runWith(
            Arrays.asList(
                usd("1", "100.00", "New"),
                usd("2", "110.00", "New"),
                usd("3", "120.00", "Used"),
                usd("4", "10.00", "For parts or not working"),
                usd("5", "12.00", "Used - for parts")));

    assertEquals(2, p.success.getForPartsExcludedCount());
    assertEquals(3, p.success.getPriceStatistics().getCount());
    assertEquals(100.0, p.success.getPriceStatistics().getMin(), DELTA);
    assertEquals(3, p.success.getItems().size());
    assertFalse(p.success.getStatisticsByCondition().containsKey("For parts"));
  }

  @Test
  void onlyForPartsListingsFailsWithMessage() {
    RecordingPresenter p = runWith(Arrays.asList(usd("1", "10.00", "For parts or not working")));
    assertNull(p.success);
    assertEquals("Only for-parts or not-working listings were found for \"camera\".", p.failure);
  }

  @Test
  void highAndLowOutliersAreRemovedAndCounted() {
    RecordingPresenter p =
        runWith(pricedItems("5", "100", "101", "102", "103", "104", "105", "106", "107", "5000"));

    assertEquals(2, p.success.getOutliersExcludedCount());
    assertEquals(8, p.success.getPriceStatistics().getCount());
    assertEquals(100.0, p.success.getPriceStatistics().getMin(), DELTA);
    assertEquals(107.0, p.success.getPriceStatistics().getMax(), DELTA);
    assertEquals(103.5, p.success.getPriceStatistics().getMean(), DELTA);
  }

  @Test
  void smallSamplesAreNotFiltered() {
    RecordingPresenter p = runWith(pricedItems("5", "100", "101", "5000"));
    assertEquals(0, p.success.getOutliersExcludedCount());
    assertEquals(4, p.success.getPriceStatistics().getCount());
  }

  @Test
  void identicalPricesAreNotCollapsed() {
    RecordingPresenter p =
        runWith(pricedItems("100", "100", "100", "100", "100", "100", "100", "100", "120"));
    assertEquals(0, p.success.getOutliersExcludedCount());
    assertEquals(9, p.success.getPriceStatistics().getCount());
  }

  @Test
  void outliersAreJudgedWithinEachCondition() {
    List<Item> items =
        new ArrayList<>(
            pricedItems("5", "500", "501", "502", "503", "504", "505", "506", "507", "9000"));
    items.add(usd("u1", "300.00", "Used"));
    RecordingPresenter p = runWith(items);

    assertEquals(2, p.success.getOutliersExcludedCount());
    assertEquals(9, p.success.getPriceStatistics().getCount());
    assertEquals(8, p.success.getStatisticsByCondition().get("New").getCount());
    assertEquals(1, p.success.getStatisticsByCondition().get("Used").getCount());
    assertEquals(300.0, p.success.getPriceStatistics().getMin(), DELTA);
  }

  @Test
  void reliabilityBandsFollowMedianFeedback() {
    assertEquals(
        ItemPricingOutputData.LEVEL_HIGH, reliabilityForFiveSellers(99.0).getOverallLevel());
    assertEquals(
        ItemPricingOutputData.LEVEL_HIGH, reliabilityForFiveSellers(100.0).getOverallLevel());
    assertEquals(
        ItemPricingOutputData.LEVEL_MEDIUM, reliabilityForFiveSellers(98.9).getOverallLevel());
    assertEquals(
        ItemPricingOutputData.LEVEL_MEDIUM, reliabilityForFiveSellers(97.0).getOverallLevel());
    assertEquals(
        ItemPricingOutputData.LEVEL_LOW, reliabilityForFiveSellers(96.9).getOverallLevel());
  }

  @Test
  void reliabilityUsesMedianAndCountsEveryLevel() {
    RecordingPresenter p =
        runWith(
            Arrays.asList(
                withSeller("1", 100.0),
                withSeller("2", 99.5),
                withSeller("3", 99.2),
                withSeller("4", 98.0),
                withSeller("5", 90.0),
                withSeller("6", null)));
    ItemPricingOutputData.ReliabilityStatistics r = p.success.getReliabilityStatistics();

    assertEquals(ItemPricingOutputData.LEVEL_HIGH, r.getOverallLevel());
    assertEquals(99.2, r.getMedianFeedbackPercent(), DELTA);
    assertEquals(5, r.getKnownCount());
    assertEquals(1, r.getUnknownCount());
    assertEquals(60.0, r.getShareHighPercent(), DELTA);
    assertEquals(3, r.getLevelCounts().get(ItemPricingOutputData.LEVEL_HIGH));
    assertEquals(1, r.getLevelCounts().get(ItemPricingOutputData.LEVEL_MEDIUM));
    assertEquals(1, r.getLevelCounts().get(ItemPricingOutputData.LEVEL_LOW));
    assertEquals(1, r.getLevelCounts().get(ItemPricingOutputData.LEVEL_UNKNOWN));
  }

  @Test
  void tooFewKnownSellersGivesNoOverallLevel() {
    List<Item> items = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      items.add(withSeller("k" + i, 100.0));
    }
    items.add(withSeller("u", null));
    ItemPricingOutputData.ReliabilityStatistics r =
        runWith(items).success.getReliabilityStatistics();

    assertEquals(ItemPricingOutputData.LEVEL_UNKNOWN, r.getOverallLevel());
    assertNull(r.getMedianFeedbackPercent());
    assertNull(r.getShareHighPercent());
  }

  @Test
  void reliabilityIsIndependentOfCondition() {
    List<Item> items = new ArrayList<>();
    for (int i = 0; i < 5; i++) {
      items.add(FACTORY.create("u" + i, "t", "10.00", "USD", "Used", null, 100.0));
    }
    assertEquals(
        ItemPricingOutputData.LEVEL_HIGH,
        runWith(items).success.getReliabilityStatistics().getOverallLevel());
  }
}
