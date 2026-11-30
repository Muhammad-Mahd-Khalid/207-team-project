package InterfaceAdapters.Sellers.SellingPriority;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Stores the information that the Selling Priority View needs to display.
 *
 * <p>The ViewModel keeps presentation data separate from the Use Case output data.
 */
public class SellingPriorityViewModel {

  private static final List<String> COLUMN_NAMES =
      Collections.unmodifiableList(
          Arrays.asList("Rank", "Item Name", "Market Score", "Preparation Score", "Total Score"));

  private static final String EXPLANATION_MESSAGE =
      "A higher total score means the item is recommended for sale earlier.";

  private final List<String[]> itemRows;
  private final String errorMessage;

  /**
   * Creates a ViewModel for the Selling Priority results.
   *
   * @param itemRows the formatted rows to display in the result table
   * @param errorMessage the error message, or null when the results are successful
   */
  public SellingPriorityViewModel(List<String[]> itemRows, String errorMessage) {
    List<String[]> copiedRows = new ArrayList<>();

    if (itemRows != null) {
      for (String[] row : itemRows) {
        if (row != null) {
          copiedRows.add(row.clone());
        }
      }
    }

    this.itemRows = Collections.unmodifiableList(copiedRows);
    this.errorMessage = errorMessage;
  }

  /** Returns the column names for the result table. */
  public List<String> getColumnNames() {
    return COLUMN_NAMES;
  }

  /**
   * Returns the formatted result rows.
   *
   * @return a defensive copy of the result rows
   */
  public List<String[]> getItemRows() {
    List<String[]> copiedRows = new ArrayList<>();

    for (String[] row : itemRows) {
      copiedRows.add(row.clone());
    }

    return Collections.unmodifiableList(copiedRows);
  }

  /**
   * Returns the table data in the format expected by JTable.
   *
   * @return a two-dimensional array containing the table data
   */
  public String[][] getTableData() {
    String[][] tableData = new String[itemRows.size()][];

    for (int i = 0; i < itemRows.size(); i++) {
      tableData[i] = itemRows.get(i).clone();
    }

    return tableData;
  }

  /** Returns the explanation shown above or below the result table. */
  public String getExplanationMessage() {
    return EXPLANATION_MESSAGE;
  }

  /** Returns the error message, or null when there is no error. */
  public String getErrorMessage() {
    return errorMessage;
  }

  /** Checks whether the use case produced an error. */
  public boolean hasError() {
    return errorMessage != null;
  }
}
