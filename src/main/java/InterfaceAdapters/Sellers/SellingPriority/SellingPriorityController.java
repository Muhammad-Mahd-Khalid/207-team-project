package InterfaceAdapters.Sellers.SellingPriority;

import UseCases.Sellers.SellingPriority.SellingPriorityInputBoundary;
import UseCases.Sellers.SellingPriority.SellingPriorityInputData;
import UseCases.Sellers.SellingPriority.SellingPriorityItemInputData;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the Selling Priority use case.
 *
 * <p>Receives item information from the View and passes it to the Selling Priority Interactor.
 */
public class SellingPriorityController {

  private final SellingPriorityInputBoundary interactor;
  private final List<SellingPriorityItemInputData> pendingItems = new ArrayList<>();

  /**
   * Creates the Selling Priority controller.
   *
   * @param interactor the input boundary of the use case
   */
  public SellingPriorityController(SellingPriorityInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Adds one seller item to the batch.
   *
   * @param itemName the name of the item
   * @param condition the condition of the item
   * @param category the category of the item
   * @param idealPrice the ideal selling price
   * @param preparationTime the estimated preparation time in minutes
   */
  public void addItem(
      String itemName,
      String condition,
      String category,
      BigDecimal idealPrice,
      int preparationTime) {

    pendingItems.add(
        new SellingPriorityItemInputData(
            itemName, condition, category, idealPrice, preparationTime));
  }

  /** Executes the Selling Priority use case for all added items. */
  public void execute() {
    SellingPriorityInputData inputData = new SellingPriorityInputData(pendingItems);
    interactor.execute(inputData);
  }

  /**
   * Searches eBay listings using a product search term.
   *
   * @param searchTerm the keyword entered by the seller
   */
  public void searchItems(String searchTerm) {
    interactor.searchItems(searchTerm);
  }
}
