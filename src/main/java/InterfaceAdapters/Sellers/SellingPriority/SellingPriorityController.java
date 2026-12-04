package InterfaceAdapters.Sellers.SellingPriority;

import UseCases.Sellers.SellingPriority.SellingPriorityInputBoundary;
import UseCases.Sellers.SellingPriority.SellingPriorityInputData;
import UseCases.Sellers.SellingPriority.SellingPriorityItemInputData;
import java.util.List;

/**
 * Controller for the Selling Priority use case.
 *
 * <p>Receives item information from the View and passes it to the Selling Priority Interactor.
 */
public class SellingPriorityController {

  private final SellingPriorityInputBoundary interactor;

  /**
   * Creates the Selling Priority controller.
   *
   * @param interactor the input boundary of the use case
   */
  public SellingPriorityController(SellingPriorityInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Executes the Selling Priority use case for a batch of items.
   *
   * @param items the input information for all seller items
   */
  public void execute(List<SellingPriorityItemInputData> items) {

    SellingPriorityInputData inputData = null;

    if (items != null) {
      inputData = new SellingPriorityInputData(items);
    }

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
