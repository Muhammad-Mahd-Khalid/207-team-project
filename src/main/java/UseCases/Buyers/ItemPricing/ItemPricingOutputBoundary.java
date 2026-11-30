package UseCases.Buyers.ItemPricing;

/**
 * Output boundary for the Item Pricing use case, implemented by the interface adapter presenter.
 */
public interface ItemPricingOutputBoundary {

  /** Presents the analysed pricing data for a successful search. */
  void prepareSuccessView(ItemPricingOutputData outputData);

  /** Presents a user-readable message when the search could not produce pricing data. */
  void prepareFailView(String errorMessage);
}
