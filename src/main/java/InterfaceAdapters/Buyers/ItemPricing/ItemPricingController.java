package InterfaceAdapters.Buyers.ItemPricing;

import UseCases.Buyers.ItemPricing.ItemPricingInputBoundary;
import UseCases.Buyers.ItemPricing.ItemPricingInputData;

/** Controller for Item Pricing Data. Converts raw view input into input data. */
public class ItemPricingController {
  private final ItemPricingInputBoundary itemPricingInteractor;

  /** Construct the controller with the use case input boundary it should call. */
  public ItemPricingController(ItemPricingInputBoundary itemPricingInteractor) {
    this.itemPricingInteractor = itemPricingInteractor;
  }

  /** Run the pricing analysis for the given search term. */
  public void execute(String searchTerm) {
    itemPricingInteractor.execute(new ItemPricingInputData(searchTerm));
  }
}
