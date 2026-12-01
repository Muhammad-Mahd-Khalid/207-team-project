package InterfaceAdapters.Sellers.SellingPriority;

import Entities.Item;
import UseCases.Sellers.SellingPriority.SellingPriorityItemOutputData;
import UseCases.Sellers.SellingPriority.SellingPriorityOutputBoundary;
import UseCases.Sellers.SellingPriority.SellingPriorityOutputData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Presenter for the Selling Priority use case.
 *
 * <p>Converts the use case output into a ViewModel that can be displayed by the View.
 */
public class SellingPriorityPresenter implements SellingPriorityOutputBoundary {

  private SellingPriorityViewModel viewModel;

  /** Creates the Selling Priority presenter. */
  public SellingPriorityPresenter() {
    this.viewModel =
        new SellingPriorityViewModel(
            Collections.<String[]>emptyList(),
            Collections.<String>emptyList(),
            Collections.<String[]>emptyList(),
            null);
  }

  /**
   * Prepares eBay search results for the View.
   *
   * @param items the eBay items returned by the Interactor
   */
  public void prepareSearchResultsView(List<Item> items) {
    if (items == null) {
      prepareFailView("Unable to display the eBay search results.");
      return;
    }

    List<String[]> rows = new ArrayList<>();
    List<String> itemIds = new ArrayList<>();

    for (Item item : items) {
      if (item == null) {
        continue;
      }

      String[] row = {item.getTitle(), item.getCondition(), item.getCategory()};

      rows.add(row);
      itemIds.add(item.getItemId());
    }

    this.viewModel =
        new SellingPriorityViewModel(rows, itemIds, Collections.<String[]>emptyList(), null);
  }

  /**
   * Prepares the successful selling priority result for the View.
   *
   * @param outputData the ranked results from the Interactor
   */
  @Override
  public void prepareSuccessView(SellingPriorityOutputData outputData) {

    if (outputData == null || outputData.getItems() == null) {
      prepareFailView("Unable to display the selling priority results.");
      return;
    }

    List<String[]> rows = new ArrayList<>();
    int rank = 1;

    for (SellingPriorityItemOutputData item : outputData.getItems()) {

      if (item == null) {
        continue;
      }

      String[] row = {
        String.valueOf(rank),
        item.getItemName(),
        String.format(Locale.US, "%.2f", item.getMarketScore()),
        String.format(Locale.US, "%.2f", item.getPreparationScore()),
        String.format(Locale.US, "%.2f", item.getTotalScore())
      };

      rows.add(row);
      rank++;
    }

    this.viewModel =
        new SellingPriorityViewModel(
            Collections.<String[]>emptyList(), Collections.<String>emptyList(), rows, null);
  }

  /**
   * Prepares an error message for the View.
   *
   * @param errorMessage the error message from the Interactor
   */
  @Override
  public void prepareFailView(String errorMessage) {
    this.viewModel =
        new SellingPriorityViewModel(
            Collections.<String[]>emptyList(),
            Collections.<String>emptyList(),
            Collections.<String[]>emptyList(),
            errorMessage);
  }

  /** Returns the ViewModel for the View. */
  public SellingPriorityViewModel getViewModel() {
    return viewModel;
  }

  /** Returns the column names for the result table. */
  public List<String> getColumnNames() {
    return viewModel.getColumnNames();
  }

  /** Returns the formatted result rows. */
  public List<String[]> getItemRows() {
    return viewModel.getItemRows();
  }

  /** Returns the error message, if one exists. */
  public String getErrorMessage() {
    return viewModel.getErrorMessage();
  }

  /** Checks whether the use case produced an error. */
  public boolean hasError() {
    return viewModel.hasError();
  }
}
