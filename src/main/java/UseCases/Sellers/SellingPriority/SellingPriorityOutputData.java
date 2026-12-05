package UseCases.Sellers.SellingPriority;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Stores the output information for the Selling Priority use case. */
public class SellingPriorityOutputData {

  private final List<SellingPriorityItemOutputData> items;

  /** Creates output data containing the ranked items. */
  public SellingPriorityOutputData(List<SellingPriorityItemOutputData> items) {
    this.items = Collections.unmodifiableList(new ArrayList<>(items));
  }

  /**
   * Returns the ranked items.
   *
   * @return the list of items sorted by total score in descending order
   */
  public List<SellingPriorityItemOutputData> getItems() {
    return items;
  }
}
