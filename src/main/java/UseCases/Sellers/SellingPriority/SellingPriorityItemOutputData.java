package UseCases.Sellers.SellingPriority;

/** Stores the calculated scores for one item in the Selling Priority results. */
public class SellingPriorityItemOutputData {

  private final String itemName;
  private final double marketScore;
  private final double preparationScore;
  private final double totalScore;

  /** Creates output data for one item. */
  public SellingPriorityItemOutputData(
      String itemName, double marketScore, double preparationScore, double totalScore) {
    this.itemName = itemName;
    this.marketScore = marketScore;
    this.preparationScore = preparationScore;
    this.totalScore = totalScore;
  }

  /** Returns the item name. */
  public String getItemName() {
    return itemName;
  }

  /** Returns the market score. */
  public double getMarketScore() {
    return marketScore;
  }

  /** Returns the preparation efficiency score. */
  public double getPreparationScore() {
    return preparationScore;
  }

  /** Returns the weighted total score. */
  public double getTotalScore() {
    return totalScore;
  }
}
