package InterfaceAdapters.Sellers.SellingPriority;

import UseCases.Sellers.SellingPriority.SellingPriorityItemOutputData;
import UseCases.Sellers.SellingPriority.SellingPriorityOutputBoundary;
import UseCases.Sellers.SellingPriority.SellingPriorityOutputData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Presenter for the Selling Priority use case.
 *
 * <p>Converts the use case output into data that can be displayed by the View.
 */
public class SellingPriorityPresenter implements SellingPriorityOutputBoundary {

  private List<String[]> itemRows;
  private String errorMessage;

  private static final List<String> COLUMN_NAMES =
      Collections.unmodifiableList(
          Arrays.asList("Rank", "Item Name", "Market Score", "Preparation Score", "Total Score"));

  /** Creates the Selling Priority presenter. */
  public SellingPriorityPresenter() {
    this.itemRows = Collections.emptyList();
    this.errorMessage = null;
  }

  /**
   * Prepares the successful result for the View.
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

    this.itemRows = Collections.unmodifiableList(rows);
    this.errorMessage = null;
  }

  /**
   * Prepares an error message for the View.
   *
   * @param errorMessage the error message from the Interactor
   */
  @Override
  public void prepareFailView(String errorMessage) {

    this.itemRows = Collections.emptyList();
    this.errorMessage = errorMessage;
  }

  /**
   * Returns the column names for the result table.
   *
   * @return the column names
   */
  public List<String> getColumnNames() {
    return COLUMN_NAMES;
  }

  /**
   * Returns the formatted result rows.
   *
   * @return a defensive copy of the result rows
   */
  public List<String[]> getItemRows() {

    List<String[]> rows = new ArrayList<>();

    for (String[] row : itemRows) {
      rows.add(row.clone());
    }

    return Collections.unmodifiableList(rows);
  }

  /**
   * Returns the error message, if one exists.
   *
   * @return the error message or null if there is no error
   */
  public String getErrorMessage() {
    return errorMessage;
  }

  /**
   * Checks whether the use case produced an error.
   *
   * @return true if an error occurred
   */
  public boolean hasError() {
    return errorMessage != null;
  }
}
