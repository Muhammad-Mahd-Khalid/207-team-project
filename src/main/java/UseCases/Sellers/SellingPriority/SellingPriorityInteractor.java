package UseCases.Sellers.SellingPriority;

import Entities.Item;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Interactor for the Selling Priority use case. */
public class SellingPriorityInteractor implements SellingPriorityInputBoundary {

  private final SellingPriorityDataAccessInterface dataAccessObject;
  private final SellingPriorityOutputBoundary presenter;

  /** Creates the Selling Priority interactor. */
  public SellingPriorityInteractor(
      SellingPriorityDataAccessInterface dataAccessObject,
      SellingPriorityOutputBoundary presenter) {
    this.dataAccessObject = dataAccessObject;
    this.presenter = presenter;
  }

  /**
   * Searches eBay listings using a product search term.
   *
   * @param searchTerm the keyword entered by the seller
   */
  @Override
  public void searchItems(String searchTerm) {

    if (searchTerm == null || searchTerm.trim().isEmpty()) {
      presenter.prepareFailView("Please enter a product search term.");
      return;
    }

    try {
      List<Item> items = dataAccessObject.getItemsForSearchTerm(searchTerm.trim());
      presenter.prepareSearchResultsView(items);

    } catch (IOException e) {
      presenter.prepareFailView("Unable to search eBay listings: " + e.getMessage());
    }
  }

  /** Executes the Selling Priority use case. */
  @Override
  public void execute(SellingPriorityInputData inputData) {

    if (inputData == null || inputData.getItems() == null || inputData.getItems().isEmpty()) {
      presenter.prepareFailView("Please provide at least one item.");
      return;
    }

    List<SellingPriorityItemInputData> inputItems = inputData.getItems();

    int minimumPreparationTime = 0;

    // Validate inputs and find the shortest non-zero preparation time.
    for (SellingPriorityItemInputData item : inputItems) {

      if (item == null
          || item.getItemName() == null
          || item.getItemName().trim().isEmpty()
          || item.getCondition() == null
          || item.getCondition().trim().isEmpty()
          || item.getCategory() == null
          || item.getCategory().trim().isEmpty()
          || item.getIdealPrice() == null
          || item.getIdealPrice().compareTo(BigDecimal.ZERO) <= 0
          || item.getPreparationTime() < 0) {

        presenter.prepareFailView("Please check the information entered for each item.");
        return;
      }

      if (item.getPreparationTime() > 0
          && (minimumPreparationTime == 0 || item.getPreparationTime() < minimumPreparationTime)) {

        minimumPreparationTime = item.getPreparationTime();
      }
    }

    List<SellingPriorityItemOutputData> results = new ArrayList<>();

    try {

      // Calculate scores for each item.
      for (SellingPriorityItemInputData inputItem : inputItems) {

        List<Item> comparableItems =
            dataAccessObject.getComparableItems(
                inputItem.getItemName(), inputItem.getCondition(), inputItem.getCategory());

        double marketScore = calculateMarketScore(comparableItems, inputItem.getIdealPrice());

        double preparationScore =
            calculatePreparationScore(inputItem.getPreparationTime(), minimumPreparationTime);

        double totalScore = 0.7 * marketScore + 0.3 * preparationScore;

        results.add(
            new SellingPriorityItemOutputData(
                inputItem.getItemName(), marketScore, preparationScore, totalScore));
      }

      // Sort items by total score in descending order.
      results.sort(
          Comparator.comparingDouble(SellingPriorityItemOutputData::getTotalScore).reversed());

      presenter.prepareSuccessView(new SellingPriorityOutputData(results));

    } catch (IOException e) {
      presenter.prepareFailView("Unable to retrieve comparable eBay listings: " + e.getMessage());
    } catch (IllegalArgumentException e) {
      presenter.prepareFailView(e.getMessage());
    }
  }

  /**
   * Calculates the market competitiveness score.
   *
   * @return the market score between 0 and 100
   */
  private double calculateMarketScore(List<Item> comparableItems, BigDecimal idealPrice) {

    if (comparableItems == null || comparableItems.isEmpty()) {
      throw new IllegalArgumentException("No comparable listings were found for this item.");
    }

    int validItemCount = 0;
    int competitiveItemCount = 0;

    for (Item item : comparableItems) {

      if (item == null
          || item.getCurrency() == null
          || !item.getCurrency().equalsIgnoreCase("USD")
          || !Double.isFinite(item.getPrice())
          || item.getPrice() <= 0) {
        continue;
      }

      validItemCount++;

      BigDecimal marketPrice = BigDecimal.valueOf(item.getPrice());

      if (marketPrice.compareTo(idealPrice) >= 0) {
        competitiveItemCount++;
      }
    }

    if (validItemCount == 0) {
      throw new IllegalArgumentException("No valid USD comparable listings were found.");
    }

    return 100.0 * competitiveItemCount / validItemCount;
  }

  /**
   * Calculates the preparation efficiency score for an item.
   *
   * @param preparationTime the item's preparation time in minutes
   * @param minimumPreparationTime the shortest non-zero preparation time
   * @return the preparation efficiency score
   */
  private double calculatePreparationScore(int preparationTime, int minimumPreparationTime) {

    if (preparationTime == 0) {
      return 100.0;
    }

    if (minimumPreparationTime == 0) {
      return 0.0;
    }

    return 100.0 / (1.0 + (double) preparationTime / minimumPreparationTime);
  }
}
