# eBay Analysis Tool
## Team Information
### Team Members
- Boheng Jia
- Reyna Qin
- Muhammad Mahd Khalid
- Jiayou Zhu
---
## Project Description
### Domain : Market Data Analysis 
This project aims to provide a cohesive and centralized access to eBay Market Data for use by both Sellers and Buyers, providing a more complete and intuivitive approach to market research on an item-to-item basis.   
---
## User Stories
### User Story 1: As a seller, I want to estimate an item's net profit based on its target price, market value, and selling costs so that I can make informed pricing decisions.
### User Story 2: As a seller who wants to sell multiple items, I want to receive a ranked list of selling priorities so that I can decide which items to sell first and use my time more efficiently.
### User Story 3: As a buyer, I'd like to view pricing and quality data for an item I'm considering purchasing so I can set realistic spending expectations.
### User Story 4: As a buyer, I want to save items to a wishlist and view them later so that I can keep track of items I am considering buying.

---
## Use Cases
### Use Case 1: Analyze Estimate Net Profit
Primary Actor: eBay Seller performing an item search and pricing analysis.

Preconditions:
 -The user is in the Seller view of the application.

Trigger: The seller enters a product name and their desired selling price into the system.

Success Outcome: The system retrieves relevant market data, calculates estimated selling costs and net profit, and presents pricing recommendations to the seller.

Main Success Scenario:
1. The seller opens the Estimate Net Profit view.
2. The seller enters a product search term, target selling price, buyer shipping charge, seller shipping cost, and packaging cost.
3. The seller clicks "Calculate Net Profit".
4. The system retrieves relevant eBay market listings.
5. The system calculates the lowest, highest, and average market prices, as well as the number of listings.
6. The system calculates the estimated eBay fee, total selling costs, net profit, and profit margin.
7. The system automatically generates five selling price scenarios around the target price (80%, 90%, 100%, 110%, and 120%).
8. The system presents the market statistics, profit analysis, and price scenario comparison to the seller.

Extensions:

2a. The search term is empty.
- i. The system asks the seller to enter a product search term.
- ii. No request is submitted.

2b. A price or cost field contains invalid input.
- i. The system displays an input validation error.
- ii. The seller can correct the input and submit again.

2c. A price or cost is negative or not a finite number.
- i. The system displays an input validation error.
- ii. The seller can enter a valid non-negative number.

4a. No market listings are returned.
- i. The system reports that no market listings were found.
- ii. The system can still present the profit calculation using the seller's inputs.

4b. The eBay API or data access operation fails.
- i. The system displays an error message indicating that market data could not be retrieved.


### Use Case 2: Generate Selling Priority Recommendations
Primary Actor: Seller who wants to sell multiple items.

Preconditions:

- The user is in the Seller view of the application.

- The seller has multiple items they are considering selling.

Trigger: The seller chooses the Selling Priority feature and searches for an item to add to their selling list.

Success Outcome: The system evaluates each selected item using comparable eBay listings, the seller's ideal selling price, and preparation time. It then displays a ranked list to help the seller decide which items to sell first.

Main Success Scenario:

1. The seller enters a product name or keyword and clicks "Search".
2. The system retrieves matching active listings using the eBay Browse API. And it displays the search results, including item name, condition, and category.
3. The seller selects an item and enters their ideal selling price and estimated preparation time, then clicks "Add Selected Item". The system adds the item to the selling list.
4. The seller repeats steps 1–3 to add multiple items, then clicks "Confirm Items".
5. The system validates the submitted information and retrieves comparable listings for each item based on its name, condition, and category.
6. The system calculates each item's Market Score and Preparation Score, then combines them into a Total Score using a weighted formula (70% Market Score and 30% Preparation Score).
7. The system ranks the items by Total Score in descending order and displays the results, including each item's Market Score, Preparation Score, and Total Score.

Extensions:

- 1a. The search term is empty.

  - i. The system asks the seller to enter a product name or keyword.

  - ii. No search request is submitted.

- 2a. The eBay API or data access operation fails.

  - i. The system displays an error message indicating that the listings could not be retrieved.

- 6a. No items have been added to the selling list.

  - i. The system asks the seller to add at least one item before confirming.

- 7a. The submitted item information is invalid.

  - i. The system displays an error message asking the seller to check the item information.

  - ii. The calculation is not performed.

- 7b. No comparable listings are found for an item, or no valid USD listings are available.

  - i. The system displays an error message explaining that sufficient comparable market data is unavailable.

  - ii. The system does not generate the ranked results.

- 12a. The seller wants to estimate the net profit of a specific item.

  - i. The seller continues to the Net Profit option.

  - ii. The application opens the Estimate Net Profit feature through the application-level callback.


### Use Case 3: Get item pricing data
Primary Actor: Buyer performing an item search

Preconditions: 
- The user is in the Buyer view of the application.

Trigger: The buyer enters the name of the item they'd like pricing data on into the system.

Success Outcome: Current market prices for the item are retrieved, cleaned of misleading listings, analyzed, and 
presented to the buyer so they can set a realistic budget and judge how dependable the sellers are.

Main Success Scenario:
1. The user enters a product name and clicks "Search".
2. The system retrieves the current eBay listings for that item.
3. The system leaves out listings with outlier data: items sold for parts or not working, items priced in a 
currency other than the most common one, and prices that are unusually high or low for their condition.
4. The system works out price statistics for the item overall and for each condition (New, Open box, Refurbished, Used, 
Not specified): number of listings, lowest, median, average and highest price, and the typical price range.
5. The system rates how reliable the sellers are, based on the sellers' feedback ratings.
6. The system displays the statistics, the reliability rating, a short note on anything that was left out, and the
listings themselves (title, price, condition, and seller rating).
7. The buyer can select a listing to save it in their wishlist (Use Case 4).

Extensions:

- 1a. The search box is empty.
    - i. The system asks the buyer to enter an item to search for.
    - ii. No search is made.

- 2a. The listings cannot be retrieved (for example, eBay is unreachable).
    - i. The system displays an error asking the buyer to try again.
    - ii. No analysis is shown.

- 2b. There are no listings for this item.
    - i. The system tells the buyer that no data was found for the search.
    - ii. No analysis is shown and the use case ends.

- 3a. Every listing found is for parts or not working.
    - i. The system tells the buyer that only for-parts or not-working listings were found.
    - ii. No analysis is shown and the use case ends.

- 4a. A condition has too few listings to give a meaningful price range.
    - i. The system shows the lowest, median, average and highest price for that condition, but not the price range.

- 5a. Too few listings have a seller rating.
    - i. The system shows "Not enough seller data" instead of a reliability level and explains how many listings had seller information.

- 6a. The buyer searches for the same item again within a few minutes.
    - i. The system shows the earlier results immediately instead of asking eBay again.


### Use Case 4: Manage Buyer Wishlist
Primary Actor: Buyer keeping track of items they may want to purchase.

Preconditions:
- The user is in the Buyer view of the application.
- To add an item, the buyer has selected an item from the search results.

Trigger: The buyer chooses to save an item, view their wishlist, or remove a saved item.

Success Outcome: The buyer can add, view, and remove saved items. The wishlist remains available after the application is closed and reopened.

Main Success Scenario:
1. The buyer selects an item from the search results and clicks "Add to Wishlist".
2. The system checks whether the item is already saved.
3. The system saves the item's identifier, name, displayed price, currency, and eBay link to the wishlist.
4. The system confirms that the item was saved.
5. The buyer opens the Wishlist view.
6. The system loads and displays the saved items.
7. The buyer can select an item and click "Remove".
8. The system saves the updated wishlist and refreshes the displayed list.
9. When the application is reopened, the buyer can view the previously saved wishlist.

Extensions:

- 2a. The item is already in the wishlist.
  - i. The system informs the buyer that the item is already saved.
  - ii. No duplicate entry is added.

- 3a. Required item information is missing.
  - i. The system asks the buyer to select a valid item.
  - ii. No incomplete entry is saved.

- 3b/8a. The wishlist cannot be saved.
  - i. The system displays an error and does not report the change as successful.
  - ii. The previous wishlist is retained so the buyer can retry.

- 6a. The wishlist is empty.
  - i. The system displays "Your wishlist is empty".

- 6b. Previously saved data cannot be loaded.
  - i. The system displays an error without overwriting the saved data.
  - ii. The buyer can retry loading the wishlist.

---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Harry Jia | Analyze Estimate Net Profit |
| Reyna | Generate Selling Priority Recommendations |
| Mahd | Get item pricing data |
| Jiayou Zhu | Manage Buyer Wishlist |
---
## Entities
### Item
Represents a singular item listing as returned from the eBay Browse API.
### ItemFactory
Builds an instance of an Item entity, using reasonable defaults for non-existent terms returned by the API.
### UserProfile
Used to track the User's Role and current Wishlist for data persistence.
### WishlistEntry
Represents a (data-truncated) Item selected for the user's wishlist in the buyer perspective. 

---
## API Usage
**API Name: eBay Browse API**

**Documentation:** [Link](https://developer.ebay.com/develop/api/buy/browse_api)

**How it is used in the program:**
The eBay Browse API forms the core of the program's DataAccess regime, providing the ability to access live listings
from the platform, which are used to perform the various market analyses for the dual-perspective targeted by the 
usecases. 

Once the program successfully liases with OAuth to mint an API token, the respective DataAccessObject is delegated to 
build Item entities based on the search results returned from a user search term, which are utilized by use cases 1-3.

---
## Design Diagrams
### UML Class Diagram
```mermaid
classDiagram
  direction BT
  class APIDataAccesInterface {
    <<Interface>>

  }
  class APIDataAccessObject {
    + APIDataAccessObject(String)
    + getItemsForSearchTerm(String) List~Item~
    + getComparableItems(String, String, String) List~Item~
    - firstCategoryName(JSONArray) String
    - feedback(JSONObject) Double
    ~ parseItems(JSONObject) List~Item~
    ~ filterComparableItems(List~Item~, String, String) List~Item~
    - search(String, boolean) String
  }
  class APIDataAccessObjectComparableItemsTest {
    + APIDataAccessObjectComparableItemsTest()
    ~ returnsItemsWithMatchingConditionAndCategory() void
    - createItem(String, String, String) Item
    ~ matchingIsCaseInsensitive() void
    ~ returnsEmptyListWhenSearchResultsAreEmpty() void
    ~ returnsEmptyListWhenNothingMatches() void
    ~ skipsNullItemsAndItemsWithNullConditionOrCategory() void
    ~ returnsEmptyListWhenSearchResultsAreNull() void
  }
  class APIDataAccessObjectLiveTest {
    + APIDataAccessObjectLiveTest()
    ~ searchReturnsRealItemsAndBuildsEntities() void
  }
  class APIDataAccessObjectParseTest {
    + APIDataAccessObjectParseTest()
    ~ responseWithoutItemSummariesGivesEmptyList() void
    ~ searchResponseIsMappedToItems() void
  }
  class AppBuilder {
    + AppBuilder()
    + addRoleSelectionView() AppBuilder
    + buildContent() JComponent
    - openSellingPriority() void
    + build() JFrame
    + addBuyerView(ItemPricingDataAccessInterface, JComponent, BiConsumer~Item, String~) AppBuilder
    + addSellerView(EstimateNetProfitDataAccessInterface, SellingPriorityDataAccessInterface) AppBuilder
    - show(String) void
    - openEstimateNetProfit() void
    - addScreen(String, JComponent) void
    + addBuyerView(ItemPricingDataAccessInterface) AppBuilder
    + addSellerPlaceholder() AppBuilder
  }
  class AppBuilderTest {
    + AppBuilderTest()
    - button(Container, String) JButton
    ~ sellerButtonOpensSellerView() void
    ~ configPathPrefersArgumentThenEnvironmentThenDefault() void
    - visibleScreen(JComponent) String?
    ~ buyerCanSaveASearchResultFromTheMainApp(Path) void
    - newApp() JComponent
    - find(Container, String, Class~T~) T?
    ~ opensOnRoleQuestion() void
    - whenEnabled(JButton, CountDownLatch) void
    ~ buyerButtonOpensBuyerViewAndSwitchRoleReturns() void
  }
  class BuyerView {
    + BuyerView(ItemPricingPanel, JComponent, BiConsumer~Item, String~, Runnable)
  }
  class BuyerViewTest {
    + BuyerViewTest()
    ~ selectedListingReachesWishlistAndClearsOnNewSearch() void
    - search(BuyerView, String) void
    - find(Container, String, Class~T~) T?
  }
  class BuyerWishlistController {
    + BuyerWishlistController(BuyerWishlistInputBoundary)
    + addItem(WishlistEntry) void
    + removeItem(String) void
    + viewWishlist() void
  }
  class BuyerWishlistDataAccessInterface {
    <<Interface>>
    + loadItems() List~WishlistEntry~
    + saveItems(List~WishlistEntry~) void
  }
  class BuyerWishlistDemo {
    - BuyerWishlistDemo()
    + main(String[]) void
  }
  class BuyerWishlistFactory {
    - BuyerWishlistFactory()
    + create(Path) BuyerWishlistPanel
  }
  class BuyerWishlistInputBoundary {
    <<Interface>>
    + removeItem(String) void
    + addItem(WishlistEntry) void
    + viewWishlist() void
  }
  class BuyerWishlistInteractor {
    + BuyerWishlistInteractor(BuyerWishlistDataAccessInterface, BuyerWishlistOutputBoundary)
    - save(List~WishlistEntry~, String) void
    - present(String, boolean) void
    + viewWishlist() void
    - load() boolean
    + addItem(WishlistEntry) void
    + removeItem(String) void
  }
  class BuyerWishlistInteractorTest {
    + BuyerWishlistInteractorTest()
    ~ setUp() void
    ~ rejectsMissingAndInvalidInformationWithoutWriting() void
    ~ savesSelectedListingSnapshot() void
    ~ removesOnlySelectedListing() void
    ~ missingRemovalDoesNotWrite() void
    ~ readsLatestStoredWishlistBeforeChangingIt() void
    ~ emptyWishlistHasExpectedMessage() void
    ~ failedRemovalKeepsPreviousState() void
    ~ zeroPriceIsAllowed() void
    - item(String, String, String) WishlistEntry
    ~ differentIdsWithSameNameAreSeparateListings() void
    ~ loadFailureBlocksBothMutationsAndRetainsLastDisplay() void
    ~ outputCannotBeModifiedByView() void
    ~ duplicateIdDoesNotReplaceOriginalPriceOrSaveAgain() void
    ~ failedAddKeepsPreviousStateAndCanRetry() void
  }
  class BuyerWishlistOutputBoundary {
    <<Interface>>
    + present(BuyerWishlistOutputData) void
  }
  class BuyerWishlistOutputData {
    + BuyerWishlistOutputData(List~WishlistEntry~, String, boolean)
    - List~WishlistEntry~ items
    - boolean success
    - String message
    boolean success
    String message
    List~WishlistEntry~ items
  }
  class BuyerWishlistPanel {
    + BuyerWishlistPanel(BuyerWishlistController, BuyerWishlistViewModel)
    + setSelectedItem(Item, String) void
    - runAction(Runnable) void
    - render(BuyerWishlistState) void
    - updateButtons() void
    + refreshWishlist() void
  }
  class BuyerWishlistPanelTest {
    + BuyerWishlistPanelTest()
    - findTable(Container) JTable?
    ~ refreshDisplaysPreviouslySavedItems() void
    ~ buttonsAddDisplayAndRemoveThroughRealStorage() void
    - awaitAction(BuyerWishlistViewModel, Runnable) void
    - awaitEnabled(JButton) void
    - findButton(Container, String) JButton?
  }
  class BuyerWishlistPresenter {
    + BuyerWishlistPresenter(BuyerWishlistViewModel)
    + present(BuyerWishlistOutputData) void
  }
  class BuyerWishlistState {
    ~ BuyerWishlistState(List~WishlistEntry~, String, boolean)
    - boolean success
    - String message
    - List~WishlistEntry~ items
    boolean success
    String message
    List~WishlistEntry~ items
  }
  class BuyerWishlistViewModel {
    + BuyerWishlistViewModel()
    - BuyerWishlistState state
    + addPropertyChangeListener(PropertyChangeListener) void
    BuyerWishlistState state
  }
  class CachingItemPricingDataAccess {
    + CachingItemPricingDataAccess(ItemPricingDataAccessInterface, Duration)
    + CachingItemPricingDataAccess(ItemPricingDataAccessInterface, Duration, Clock, int)
    + clear() void
    - evictOne(Instant) void
    - store(String, List~Item~, Instant) void
    - keyFor(String) String
    + getItemsForSearchTerm(String) List~Item~
  }
  class CachingItemPricingDataAccessTest {
    + CachingItemPricingDataAccessTest()
    ~ concurrentSearchesAllSucceed() void
    ~ clearForgetsEverything() void
    - cacheOver(CountingDataAccess, MutableClock, int) CachingItemPricingDataAccess
    ~ fullCacheDropsTheEntryClosestToExpiry() void
    ~ spellingVariantsShareOneEntry() void
    ~ differentTermsAreCachedSeparately() void
    - items(int) List~Item~
    ~ emptyAndNullResultsAreNotCached() void
    ~ failuresAreNotCachedAndErrorsPropagate() void
    ~ interactorWorksUnchangedOverTheDecorator() void
    ~ expiredEntryIsFetchedAgain() void
    ~ blankTermIsPassedThroughUntouched() void
    ~ repeatSearchWithinTimeToLiveHitsDelegateOnce() void
    ~ invalidConstructionIsRejected() void
    ~ cachedListCannotBeModifiedByCallers() void
  }
  class CountingDataAccess {
    + CountingDataAccess()
    + getItemsForSearchTerm(String) List~Item~
  }
  class EbayFeeStrategy {
    + EbayFeeStrategy()
    + calculateFee(double) double
  }
  class Entry {
    - Entry(List~Item~, Instant)
  }
  class EstimateNetProfitController {
    + EstimateNetProfitController(EstimateNetProfitInputBoundary)
    + execute(String, double, double, double, double) void
  }
  class EstimateNetProfitDataAccessInterface {
    <<Interface>>
    + getItemsForSearchTerm(String) List~Item~
  }
  class EstimateNetProfitFactory {
    - EstimateNetProfitFactory()
    + createView(EstimateNetProfitDataAccessInterface) EstimateNetProfitView
  }
  class EstimateNetProfitInputBoundary {
    <<Interface>>
    + execute(EstimateNetProfitInputData) void
  }
  class EstimateNetProfitInputData {
    + EstimateNetProfitInputData(String, double, double, double, double)
    - double buyerShippingCharge
    - String searchTerm
    - double sellerShippingCost
    - double targetSellingPrice
    - double packagingCost
    double sellerShippingCost
    String searchTerm
    double targetSellingPrice
    double packagingCost
    double buyerShippingCharge
  }
  class EstimateNetProfitInteractor {
    + EstimateNetProfitInteractor(EstimateNetProfitDataAccessInterface, EstimateNetProfitOutputBoundary, SellingFeeStrategy)
    + execute(EstimateNetProfitInputData) void
    - calculatePriceScenario(double, double, double, double) PriceScenario
  }
  class EstimateNetProfitInteractorTest {
    + EstimateNetProfitInteractorTest()
    ~ testNetProfitCalculation() void
    ~ testMarketPriceStatistics() void
    ~ testRejectsNonFiniteInput() void
    ~ testRejectsInfiniteInput() void
  }
  class EstimateNetProfitOutputBoundary {
    <<Interface>>
    + present(EstimateNetProfitOutputData) void
  }
  class EstimateNetProfitOutputData {
    + EstimateNetProfitOutputData(double, double, double, double, double, double, double, int, List~PriceScenario~)
    - double totalSellingCost
    - double netProfit
    - double averageMarketPrice
    - double ebayFee
    - double lowestMarketPrice
    - double profitMargin
    - double highestMarketPrice
    - int numberOfListings
    - List~PriceScenario~ priceScenarios
    double netProfit
    double totalSellingCost
    double ebayFee
    double highestMarketPrice
    double lowestMarketPrice
    double profitMargin
    int numberOfListings
    double averageMarketPrice
    List~PriceScenario~ priceScenarios
  }
  class EstimateNetProfitPresenter {
    + EstimateNetProfitPresenter()
    - String numberOfListings
    - List~String[]~ priceScenarios
    - String netProfit
    - String highestMarketPrice
    - String averageMarketPrice
    - String totalSellingCost
    - String profitMargin
    - String lowestMarketPrice
    - String ebayFee
    - clear() void
    + present(EstimateNetProfitOutputData) void
    - formatCurrency(double) String
    + hasMarketData() boolean
    String lowestMarketPrice
    String profitMargin
    String totalSellingCost
    String ebayFee
    String highestMarketPrice
    String netProfit
    String averageMarketPrice
    String numberOfListings
    List~String[]~ priceScenarios
  }
  class EstimateNetProfitPresenterTest {
    + EstimateNetProfitPresenterTest()
    ~ testNoMarketData() void
    ~ testNullOutputData() void
    ~ testFinancialValueFormatting() void
    ~ testMarketDataFormatting() void
  }
  class EstimateNetProfitView {
    + EstimateNetProfitView(EstimateNetProfitController, EstimateNetProfitPresenter)
    - initializeUI() void
    - updateResults() void
    - calculateNetProfit() void
  }
  class EstimateNetProfitViewTest {
    + EstimateNetProfitViewTest()
    ~ testValidInputIsPassedToController() void
    ~ testCalculateButtonExists() void
    - createView(EstimateNetProfitInputBoundary) EstimateNetProfitView
    ~ testNegativePriceIsRejected() void
    - findButton(EstimateNetProfitView, String) JButton
    - setField(EstimateNetProfitView, String, String) void
    - findButtonInContainer(Container, String) JButton?
    ~ testViewInitializes() void
    ~ testInitialResultValues() void
    ~ testEmptySearchTermIsRejected() void
  }
  class InputPageState {
    + InputPageState()
    + continueToNext() void
    + showPage() void
  }
  class Item {
    + Item(String, String, double, String, String, String, Double)
    - String title
    - String currency
    - String category
    - String itemId
    - double price
    - String condition
    - Double sellerFeedbackPercent
    double price
    String title
    String condition
    String currency
    String category
    Double sellerFeedbackPercent
    String itemId
  }
  class ItemFactory {
    + ItemFactory()
    + create(String, String, String, String, String, String, Double) Item
    - isBlank(String) boolean
  }
  class ItemPricingAdapterTest {
    + ItemPricingAdapterTest()
    ~ presenterFormatsListings() void
    ~ presenterExplainsMissingReliability() void
    - sampleData(int, int, boolean) ItemPricingOutputData
    ~ presenterFormatsSuccessState() void
    - item(String, double, String, Double) Item
    ~ controllerBuildsInputDataAndCallsInteractor() void
    ~ presenterFailViewSetsErrorOnly() void
    ~ viewModelStartsEmpty() void
    ~ viewModelNotifiesListenersOnSetState() void
    ~ controllerPassesSearchTermThroughRealInteractor() void
    ~ presenterNotesReflectExclusions() void
  }
  class ItemPricingController {
    + ItemPricingController(ItemPricingInputBoundary)
    + execute(String) void
  }
  class ItemPricingDataAccessInterface {
    <<Interface>>
    + getItemsForSearchTerm(String) List~Item~
  }
  class ItemPricingInputBoundary {
    <<Interface>>
    + execute(ItemPricingInputData) void
  }
  class ItemPricingInputData {
    + ItemPricingInputData(String)
    - String searchTerm
    String searchTerm
  }
  class ItemPricingInteractor {
    + ItemPricingInteractor(ItemPricingDataAccessInterface, ItemPricingOutputBoundary)
    - reliabilityOf(List~Item~) ReliabilityStatistics
    - conditionGroup(String) String
    - dominantCurrency(List~Item~) String
    - removePriceOutliers(List~Item~) List~Item~
    - percentile(List~Double~, double) double
    - prices(List~Item~) List~Double~
    - statisticsOf(List~Double~) PriceStatistics
    - groupByCondition(List~Item~, String) Map~String, List~Item~~
    - round(double) double
    + execute(ItemPricingInputData) void
    - levelOf(double) String
  }
  class ItemPricingInteractorTest {
    + ItemPricingInteractorTest()
    ~ tooFewKnownSellersGivesNoOverallLevel() void
    ~ outliersAreJudgedWithinEachCondition() void
    ~ spreadIsHiddenForTinyGroups() void
    ~ apiFailureFailsWithMessage() void
    ~ smallSamplesAreNotFiltered() void
    - item(String, String, String, String) Item
    ~ forPartsListingsAreExcludedFromEveryStatisticAndCounted() void
    - reliabilityForFiveSellers(double) ReliabilityStatistics
    ~ highAndLowOutliersAreRemovedAndCounted() void
    ~ onlyForPartsListingsFailsWithMessage() void
    - run(ItemPricingDataAccessInterface, String) RecordingPresenter
    ~ headlineCountEqualsSumOfConditionCounts() void
    ~ successComputesStatisticsOnDominantCurrency() void
    ~ reliabilityBandsFollowMedianFeedback() void
    - usd(String, String, String) Item
    ~ identicalPricesAreNotCollapsed() void
    ~ reliabilityUsesMedianAndCountsEveryLevel() void
    - pricedItems(String[]) List~Item~
    - withSeller(String, Double) Item
    ~ blankSearchFailsWithoutCallingTheApi() void
    ~ statisticsAreGroupedByConditionInDisplayOrder() void
    ~ noDataFailsWithMessage() void
    - runWith(List~Item~) RecordingPresenter
    ~ conditionLabelsAreGroupedForDisplay() void
    ~ reliabilityIsIndependentOfCondition() void
  }
  class ItemPricingOutputBoundary {
    <<Interface>>
    + prepareSuccessView(ItemPricingOutputData) void
    + prepareFailView(String) void
  }
  class ItemPricingOutputData {
    + ItemPricingOutputData(String, String, PriceStatistics, Map~String, PriceStatistics~, ReliabilityStatistics, List~Item~, int, int)
    - int forPartsExcludedCount
    - List~Item~ items
    - String currency
    - PriceStatistics priceStatistics
    - int outliersExcludedCount
    - Map~String, PriceStatistics~ statisticsByCondition
    - String searchTerm
    - ReliabilityStatistics reliabilityStatistics
    PriceStatistics priceStatistics
    ReliabilityStatistics reliabilityStatistics
    int forPartsExcludedCount
    String searchTerm
    Map~String, PriceStatistics~ statisticsByCondition
    String currency
    List~Item~ items
    int outliersExcludedCount
  }
  class ItemPricingPanel {
    + ItemPricingPanel(ItemPricingController, ItemPricingViewModel)
    - boolean busy
    - readOnlyModel(String[]) DefaultTableModel
    - buildResults() JPanel
    - wrappedText() JTextArea
    - buildSearchBar() JPanel
    - setColumnWidths(JTable, int[]) void
    - selectedListing() ListingRow?
    - nameComponents() void
    - search() void
    - render(ItemPricingState) void
    - notifySelection() void
    + addListingSelectionListener(BiConsumer~Item, String~) void
    - showStatus(String, boolean) void
    - openSelectedListing() void
    boolean busy
  }
  class ItemPricingPanelTest {
    + ItemPricingPanelTest()
    - panelWith(ItemPricingDataAccessInterface) ItemPricingPanel
    - search(ItemPricingPanel, String) void
    ~ unexpectedExceptionDoesNotLeaveSearchDisabled() void
    ~ blankSearchShowsErrorAndClearsTables() void
    ~ dataSourceFailureIsShownAndSearchReenabled() void
    - sampleItems() List~Item~
    ~ startsWithHintAndNoRows() void
    ~ searchShowsStatisticsAndListings() void
    - flushEventQueue() void
    - find(Container, String, Class~T~) T?
    ~ selectionListenerReceivesChosenListing() void
  }
  class ItemPricingPresenter {
    + ItemPricingPresenter(ItemPricingViewModel)
    + prepareFailView(String) void
    - priceRow(String, PriceStatistics, String) PriceRow
    + prepareSuccessView(ItemPricingOutputData) void
    - money(double, String) String
    - reliabilityDetail(ReliabilityStatistics) String
    ~ listingUrl(String) String
    - notes(ItemPricingOutputData) List~String~
    - listingRow(Item, String) ListingRow
    - percent(double) String
  }
  class ItemPricingState {
    + ItemPricingState(String, String, List~PriceRow~, String, String, List~ListingRow~, List~String~)
    - String errorMessage
    - String reliabilityDetail
    - String searchTerm
    - String reliabilityLevel
    - List~PriceRow~ priceRows
    - List~ListingRow~ listings
    - List~String~ notes
    + empty() ItemPricingState
    - immutableCopy(List~T~) List~T~
    + hasError() boolean
    + error(String) ItemPricingState
    String reliabilityLevel
    List~String~ notes
    List~ListingRow~ listings
    List~PriceRow~ priceRows
    String searchTerm
    String errorMessage
    String reliabilityDetail
  }
  class ItemPricingViewModel {
    + ItemPricingViewModel()
    - ItemPricingState state
    + addPropertyChangeListener(PropertyChangeListener) void
    ItemPricingState state
  }
  class JsonBuyerWishlistDataAccessObject {
    + JsonBuyerWishlistDataAccessObject(Path)
    + loadItems() List~WishlistEntry~
    - text(JsonNode, String) String
    + saveItems(List~WishlistEntry~) void
  }
  class JsonBuyerWishlistDataAccessObjectTest {
    + JsonBuyerWishlistDataAccessObjectTest()
    ~ persistsAnEmptyWishlistAfterRemovingLastItem() void
    ~ missingFileMeansEmptyWishlist() void
    ~ invalidSaveLeavesPreviousBytesIntact() void
    ~ readsExistingFilesWithoutConditionOrCategory() void
    ~ controllerPresenterAndDiskWorkAcrossRestart() void
    - item() WishlistEntry
    ~ savesAndReopensEveryField() void
    ~ rejectsMalformedOrIncompleteSavedDataWithoutChangingIt() void
    ~ failedReplacementPreservesTargetAndCleansTemporaryFile() void
    - controller(BuyerWishlistViewModel) BuyerWishlistController
    - file() Path
    ~ corruptFileBlocksInteractorSave() void
  }
  class ListingRow {
    + ListingRow(Item, String, String, String, String, String, String)
    - String condition
    - String url
    - String itemId
    - String title
    - String price
    - String seller
    - Item item
    Item item
    String title
    String url
    String seller
    String condition
    String price
    String itemId
  }
  class Main {
    - Main()
    + main(String[]) void
    ~ resolveConfigPath(String[], String) String
    ~ buildApp(APIDataAccessObject, Path) AppBuilder
    ~ buildApp(ItemPricingDataAccessInterface, Path) AppBuilder
  }
  class MutableClock {
    + MutableClock()
    ~ advance(Duration) void
    + withZone(ZoneId) Clock
    + instant() Instant
    ZoneId zone
  }
  class NetProfitPageState {
    + NetProfitPageState()
    + showPage() void
    + continueToNext() void
  }
  class PageState {
    <<Interface>>
    + continueToNext() void
    + showPage() void
  }
  class PriceRow {
    + PriceRow(String, int, String, String, String, String, String)
    - int count
    - String label
    - String min
    - String mean
    - String typicalRange
    - String median
    - String max
    String max
    int count
    String min
    String mean
    String label
    String median
    String typicalRange
  }
  class PriceScenario {
    + PriceScenario(double, double, double, double, double)
    - double totalSellingCost
    - double sellingPrice
    - double ebayFee
    - double profitMargin
    - double netProfit
    double netProfit
    double profitMargin
    double sellingPrice
    double totalSellingCost
    double ebayFee
  }
  class PriceStatistics {
    + PriceStatistics(int, double, double, double, double, double, double, boolean)
    - double median
    - double lowerQuartile
    - double upperQuartile
    - int count
    - double mean
    - double max
    - double min
    - boolean spreadAvailable
    int count
    double lowerQuartile
    double median
    boolean spreadAvailable
    double upperQuartile
    double mean
    double max
    double min
  }
  class RecordingPresenter {
    + RecordingPresenter()
    + prepareFailView(String) void
    + prepareSuccessView(ItemPricingOutputData) void
  }
  class RecordingPresenter {
    + RecordingPresenter()
    + prepareSuccessView(SellingPriorityOutputData) void
    + prepareFailView(String) void
  }
  class ReliabilityStatistics {
    + ReliabilityStatistics(String, Double, Double, int, int, Map~String, Integer~)
    - int unknownCount
    - Double medianFeedbackPercent
    - Double shareHighPercent
    - int knownCount
    - Map~String, Integer~ levelCounts
    - String overallLevel
    int unknownCount
    int knownCount
    Map~String, Integer~ levelCounts
    Double medianFeedbackPercent
    Double shareHighPercent
    String overallLevel
  }
  class ResultsPageState {
    + ResultsPageState()
    + continueToNext() void
    + showPage() void
  }
  class RoleSelectionPanel {
    + RoleSelectionPanel(Runnable, Runnable)
  }
  class SellerItemSelectionView {
    + SellerItemSelectionView(Runnable, Runnable, Runnable)
  }
  class SellerItemSelectionViewTest {
    + SellerItemSelectionViewTest()
    + testSellMultipleItemsButtonExists() void
    + tearDown() void
    + testSwitchRoleButtonInvokesCallback() void
    - findButton(Container, String) JButton?
    + testSellOneItemButtonExists() void
    + setUp() void
  }
  class SellingFeeStrategy {
    <<Interface>>
    + calculateFee(double) double
  }
  class SellingPriorityController {
    + SellingPriorityController(SellingPriorityInputBoundary)
    + execute() void
    + addItem(String, String, String, BigDecimal, int) void
    + searchItems(String) void
  }
  class SellingPriorityDataAccessInterface {
    <<Interface>>
    + getComparableItems(String, String, String) List~Item~
    + getItemsForSearchTerm(String) List~Item~
  }
  class SellingPriorityInputBoundary {
    <<Interface>>
    + execute(SellingPriorityInputData) void
    + searchItems(String) void
  }
  class SellingPriorityInputData {
    + SellingPriorityInputData(List~SellingPriorityItemInputData~)
    - List~SellingPriorityItemInputData~ items
    List~SellingPriorityItemInputData~ items
  }
  class SellingPriorityInteractor {
    + SellingPriorityInteractor(SellingPriorityDataAccessInterface, SellingPriorityOutputBoundary)
    - calculatePreparationScore(int, int) double
    - calculateMarketScore(List~Item~, BigDecimal) double
    + execute(SellingPriorityInputData) void
    + searchItems(String) void
  }
  class SellingPriorityInteractorTest {
    + SellingPriorityInteractorTest()
    - input(String, String, int) SellingPriorityItemInputData
    ~ noComparableListingsShowsFailure() void
    - listing(String, double, String) Item
    ~ dataAccessFailureShowsFailure() void
    ~ allZeroPreparationTimesReceiveFullPreparationScores() void
    ~ emptyItemListShowsFailure() void
    ~ zeroPreparationTimeReceivesFullPreparationScore() void
    - execute(SellingPriorityDataAccessInterface, List~SellingPriorityItemInputData~) RecordingPresenter
    ~ calculatesScoresAndSortsItemsByTotalScore() void
    ~ invalidInputShowsFailureWithoutCallingDataAccess() void
    ~ listingsWithoutValidUsdPricesShowFailure() void
  }
  class SellingPriorityItemInputData {
    + SellingPriorityItemInputData(String, String, String, BigDecimal, int)
    - String category
    - String itemName
    - String condition
    - BigDecimal idealPrice
    - int preparationTime
    String condition
    int preparationTime
    String itemName
    String category
    BigDecimal idealPrice
  }
  class SellingPriorityItemOutputData {
    + SellingPriorityItemOutputData(String, double, double, double)
    - double marketScore
    - double preparationScore
    - double totalScore
    - String itemName
    String itemName
    double preparationScore
    double marketScore
    double totalScore
  }
  class SellingPriorityOutputBoundary {
    <<Interface>>
    + prepareSuccessView(SellingPriorityOutputData) void
    + prepareSearchResultsView(List~Item~) void
    + prepareFailView(String) void
  }
  class SellingPriorityOutputData {
    + SellingPriorityOutputData(List~SellingPriorityItemOutputData~)
    - List~SellingPriorityItemOutputData~ items
    List~SellingPriorityItemOutputData~ items
  }
  class SellingPriorityPresenter {
    + SellingPriorityPresenter()
    - SellingPriorityViewModel viewModel
    + prepareSearchResultsView(List~Item~) void
    + prepareSuccessView(SellingPriorityOutputData) void
    + hasError() boolean
    + prepareFailView(String) void
    List~String~ columnNames
    List~String[]~ itemRows
    SellingPriorityViewModel viewModel
    String errorMessage
  }
  class SellingPriorityView {
    + SellingPriorityView(SellingPriorityController, SellingPriorityPresenter, Runnable)
    - updateResultsTable(SellingPriorityViewModel) void
    - updateSearchResultsTable(SellingPriorityViewModel) void
    - createInputPage() JPanel
    - addSelectedItem() void
    - createNetProfitPage() JPanel
    - searchItems() void
    - changeState(PageState) void
    - confirmItems() void
    - createResultsPage() JPanel
  }
  class SellingPriorityViewModel {
    + SellingPriorityViewModel(List~String[]~, List~String~, List~String[]~, String)
    + SellingPriorityViewModel(List~String[]~, String)
    - String EXPLANATION_MESSAGE
    - List~String[]~ searchResultRows
    - List~String~ SEARCH_RESULT_COLUMN_NAMES
    - List~String~ COLUMN_NAMES
    - String errorMessage
    - List~String[]~ itemRows
    + getSearchResultItemId(int) String
    + hasError() boolean
    String[][] searchResultTableData
    List~String~ SEARCH_RESULT_COLUMN_NAMES
    List~String~ COLUMN_NAMES
    List~String[]~ itemRows
    String[][] tableData
    List~String[]~ searchResultRows
    String errorMessage
    String EXPLANATION_MESSAGE
  }
  class Store {
    + Store()
    + loadItems() List~WishlistEntry~
    + saveItems(List~WishlistEntry~) void
  }
  class TestOAuthAPI {
    + TestOAuthAPI()
    + OAuthAppTokenTest() void
  }
  class TestOutputBoundary {
    + TestOutputBoundary()
    - EstimateNetProfitOutputData outputData
    + present(EstimateNetProfitOutputData) void
    EstimateNetProfitOutputData outputData
  }
  class UserProfile {
    + UserProfile(UserRole, List~WishlistEntry~)
    - UserRole role
    - List~WishlistEntry~ wishlist
    UserRole role
    List~WishlistEntry~ wishlist
  }
  class UserRole {
    <<enumeration>>
    + UserRole()
    + values() UserRole[]
    + valueOf(String) UserRole
  }
  class WishlistEntry {
    + WishlistEntry(Item, String)
    - Item item
    - String listingLink
    - blank(String) boolean
    Item item
    boolean valid
    String listingLink
  }

  APIDataAccessObject  ..>  APIDataAccessObject
  APIDataAccessObject  ..>  EstimateNetProfitDataAccessInterface
  APIDataAccessObject  ..>  Item
  APIDataAccessObject "1" *--> "ITEM_FACTORY 1" ItemFactory
  APIDataAccessObject  ..>  ItemFactory : «create»
  APIDataAccessObject  ..>  ItemPricingDataAccessInterface
  APIDataAccessObject  ..>  SellingPriorityDataAccessInterface
  APIDataAccessObjectComparableItemsTest  ..>  APIDataAccessObject
  APIDataAccessObjectComparableItemsTest  ..>  APIDataAccessObjectComparableItemsTest
  APIDataAccessObjectComparableItemsTest  ..>  Item : «create»
  APIDataAccessObjectLiveTest  ..>  APIDataAccessObject : «create»
  APIDataAccessObjectLiveTest  ..>  Item
  APIDataAccessObjectParseTest  ..>  APIDataAccessObject
  APIDataAccessObjectParseTest  ..>  Item
  AppBuilder  ..>  AppBuilder
  AppBuilder  ..>  BuyerView : «create»
  AppBuilder "1" *--> "estimateNetProfitDataAccess 1" EstimateNetProfitDataAccessInterface
  AppBuilder  ..>  EstimateNetProfitFactory
  AppBuilder  ..>  EstimateNetProfitView
  AppBuilder  ..>  Item
  AppBuilder  ..>  ItemPricingController : «create»
  AppBuilder  ..>  ItemPricingDataAccessInterface
  AppBuilder  ..>  ItemPricingInteractor : «create»
  AppBuilder  ..>  ItemPricingPanel : «create»
  AppBuilder  ..>  ItemPricingPresenter : «create»
  AppBuilder  ..>  ItemPricingViewModel : «create»
  AppBuilder  ..>  RoleSelectionPanel : «create»
  AppBuilder  ..>  SellerItemSelectionView : «create»
  AppBuilder  ..>  SellingPriorityController : «create»
  AppBuilder "1" *--> "sellingPriorityDataAccess 1" SellingPriorityDataAccessInterface
  AppBuilder  ..>  SellingPriorityInteractor : «create»
  AppBuilder  ..>  SellingPriorityPresenter : «create»
  AppBuilder  ..>  SellingPriorityView : «create»
  AppBuilderTest  ..>  AppBuilder : «create»
  AppBuilderTest  ..>  AppBuilderTest
  AppBuilderTest  ..>  Item : «create»
  AppBuilderTest  ..>  JsonBuyerWishlistDataAccessObject : «create»
  AppBuilderTest  ..>  Main
  AppBuilderTest  ..>  WishlistEntry
  BuyerView  ..>  Item
  BuyerView  ..>  ItemPricingPanel
  BuyerViewTest  ..>  BuyerView : «create»
  BuyerViewTest  ..>  BuyerViewTest
  BuyerViewTest  ..>  Item : «create»
  BuyerViewTest  ..>  ItemPricingController : «create»
  BuyerViewTest  ..>  ItemPricingInteractor : «create»
  BuyerViewTest  ..>  ItemPricingPanel : «create»
  BuyerViewTest  ..>  ItemPricingPresenter : «create»
  BuyerViewTest  ..>  ItemPricingViewModel : «create»
  BuyerWishlistController "1" *--> "useCase 1" BuyerWishlistInputBoundary
  BuyerWishlistController  ..>  WishlistEntry
  BuyerWishlistDataAccessInterface  ..>  WishlistEntry
  BuyerWishlistDemo  ..>  BuyerWishlistFactory
  BuyerWishlistDemo  ..>  BuyerWishlistPanel
  BuyerWishlistDemo  ..>  Item : «create»
  BuyerWishlistFactory  ..>  BuyerWishlistController : «create»
  BuyerWishlistFactory  ..>  BuyerWishlistInteractor : «create»
  BuyerWishlistFactory  ..>  BuyerWishlistPanel : «create»
  BuyerWishlistFactory  ..>  BuyerWishlistPresenter : «create»
  BuyerWishlistFactory  ..>  BuyerWishlistViewModel : «create»
  BuyerWishlistFactory  ..>  JsonBuyerWishlistDataAccessObject : «create»
  BuyerWishlistInputBoundary  ..>  WishlistEntry
  BuyerWishlistInteractor "1" *--> "store 1" BuyerWishlistDataAccessInterface
  BuyerWishlistInteractor  ..>  BuyerWishlistInputBoundary
  BuyerWishlistInteractor  ..>  BuyerWishlistInteractor
  BuyerWishlistInteractor "1" *--> "presenter 1" BuyerWishlistOutputBoundary
  BuyerWishlistInteractor  ..>  BuyerWishlistOutputData : «create»
  BuyerWishlistInteractor  ..>  Item
  BuyerWishlistInteractor "1" *--> "wishlist *" WishlistEntry
  BuyerWishlistInteractorTest "1" *--> "interactor 1" BuyerWishlistInteractor
  BuyerWishlistInteractorTest  ..>  BuyerWishlistInteractor : «create»
  BuyerWishlistInteractorTest  ..>  BuyerWishlistInteractorTest
  BuyerWishlistInteractorTest "1" *--> "result 1" BuyerWishlistOutputData
  BuyerWishlistInteractorTest  ..>  Item : «create»
  BuyerWishlistInteractorTest  ..>  Store : «create»
  BuyerWishlistInteractorTest "1" *--> "store 1" Store
  BuyerWishlistInteractorTest  ..>  WishlistEntry : «create»
  BuyerWishlistInteractorTest "1" *--> "camera 1" WishlistEntry
  BuyerWishlistOutputBoundary  ..>  BuyerWishlistOutputData
  BuyerWishlistOutputData "1" *--> "items *" WishlistEntry
  BuyerWishlistPanel "1" *--> "controller 1" BuyerWishlistController
  BuyerWishlistPanel  ..>  BuyerWishlistPanel
  BuyerWishlistPanel  ..>  BuyerWishlistState
  BuyerWishlistPanel "1" *--> "model 1" BuyerWishlistViewModel
  BuyerWishlistPanel  ..>  Item
  BuyerWishlistPanel  ..>  WishlistEntry : «create»
  BuyerWishlistPanel "1" *--> "selectedItem 1" WishlistEntry
  BuyerWishlistPanelTest  ..>  BuyerWishlistController : «create»
  BuyerWishlistPanelTest  ..>  BuyerWishlistInteractor : «create»
  BuyerWishlistPanelTest  ..>  BuyerWishlistPanel : «create»
  BuyerWishlistPanelTest  ..>  BuyerWishlistPanelTest
  BuyerWishlistPanelTest  ..>  BuyerWishlistPresenter : «create»
  BuyerWishlistPanelTest  ..>  BuyerWishlistViewModel : «create»
  BuyerWishlistPanelTest  ..>  Item : «create»
  BuyerWishlistPanelTest  ..>  JsonBuyerWishlistDataAccessObject : «create»
  BuyerWishlistPanelTest  ..>  WishlistEntry : «create»
  BuyerWishlistPresenter  ..>  BuyerWishlistOutputBoundary
  BuyerWishlistPresenter  ..>  BuyerWishlistOutputData
  BuyerWishlistPresenter  ..>  BuyerWishlistState : «create»
  BuyerWishlistPresenter "1" *--> "model 1" BuyerWishlistViewModel
  BuyerWishlistState "1" *--> "items *" WishlistEntry
  BuyerWishlistViewModel  ..>  BuyerWishlistState : «create»
  BuyerWishlistViewModel "1" *--> "state 1" BuyerWishlistState
  CachingItemPricingDataAccess  ..>  CachingItemPricingDataAccess
  CachingItemPricingDataAccess "1" *--> "cache *" Entry
  CachingItemPricingDataAccess  ..>  Entry : «create»
  CachingItemPricingDataAccess  ..>  Item
  CachingItemPricingDataAccess  ..>  ItemPricingDataAccessInterface
  CachingItemPricingDataAccess "1" *--> "delegate 1" ItemPricingDataAccessInterface
  CachingItemPricingDataAccessTest  ..>  CachingItemPricingDataAccess : «create»
  CachingItemPricingDataAccessTest  ..>  CachingItemPricingDataAccessTest
  CachingItemPricingDataAccessTest  ..>  CountingDataAccess : «create»
  CachingItemPricingDataAccessTest  ..>  Item : «create»
  CachingItemPricingDataAccessTest  ..>  ItemPricingInputData : «create»
  CachingItemPricingDataAccessTest  ..>  ItemPricingInteractor : «create»
  CachingItemPricingDataAccessTest  ..>  ItemPricingOutputBoundary
  CachingItemPricingDataAccessTest  ..>  ItemPricingOutputData
  CachingItemPricingDataAccessTest  ..>  MutableClock : «create»
  CachingItemPricingDataAccessTest  ..>  PriceStatistics
  CachingItemPricingDataAccessTest  -->  CountingDataAccess
  CountingDataAccess "1" *--> "result *" Item
  CountingDataAccess  ..>  ItemPricingDataAccessInterface
  EbayFeeStrategy  ..>  SellingFeeStrategy
  CachingItemPricingDataAccess  -->  Entry
  Entry "1" *--> "items *" Item
  EstimateNetProfitController "1" *--> "inputBoundary 1" EstimateNetProfitInputBoundary
  EstimateNetProfitController  ..>  EstimateNetProfitInputData : «create»
  EstimateNetProfitDataAccessInterface  ..>  Item
  EstimateNetProfitFactory  ..>  EbayFeeStrategy : «create»
  EstimateNetProfitFactory  ..>  EstimateNetProfitController : «create»
  EstimateNetProfitFactory  ..>  EstimateNetProfitDataAccessInterface
  EstimateNetProfitFactory  ..>  EstimateNetProfitInteractor : «create»
  EstimateNetProfitFactory  ..>  EstimateNetProfitPresenter : «create»
  EstimateNetProfitFactory  ..>  EstimateNetProfitView : «create»
  EstimateNetProfitInputBoundary  ..>  EstimateNetProfitInputData
  EstimateNetProfitInteractor "1" *--> "dataAccess 1" EstimateNetProfitDataAccessInterface
  EstimateNetProfitInteractor  ..>  EstimateNetProfitInputBoundary
  EstimateNetProfitInteractor  ..>  EstimateNetProfitInputData
  EstimateNetProfitInteractor  ..>  EstimateNetProfitInteractor
  EstimateNetProfitInteractor "1" *--> "outputBoundary 1" EstimateNetProfitOutputBoundary
  EstimateNetProfitInteractor  ..>  EstimateNetProfitOutputData : «create»
  EstimateNetProfitInteractor  ..>  Item
  EstimateNetProfitInteractor  ..>  PriceScenario : «create»
  EstimateNetProfitInteractor "1" *--> "feeStrategy 1" SellingFeeStrategy
  EstimateNetProfitInteractorTest  ..>  EbayFeeStrategy : «create»
  EstimateNetProfitInteractorTest  ..>  EstimateNetProfitDataAccessInterface
  EstimateNetProfitInteractorTest  ..>  EstimateNetProfitInputData : «create»
  EstimateNetProfitInteractorTest  ..>  EstimateNetProfitInteractor : «create»
  EstimateNetProfitInteractorTest  ..>  EstimateNetProfitOutputData
  EstimateNetProfitInteractorTest  ..>  Item : «create»
  EstimateNetProfitInteractorTest  ..>  TestOutputBoundary : «create»
  EstimateNetProfitOutputBoundary  ..>  EstimateNetProfitOutputData
  EstimateNetProfitOutputData "1" *--> "priceScenarios *" PriceScenario
  EstimateNetProfitPresenter  ..>  EstimateNetProfitOutputBoundary
  EstimateNetProfitPresenter  ..>  EstimateNetProfitOutputData
  EstimateNetProfitPresenter  ..>  EstimateNetProfitPresenter
  EstimateNetProfitPresenter  ..>  PriceScenario
  EstimateNetProfitPresenterTest  ..>  EstimateNetProfitOutputData : «create»
  EstimateNetProfitPresenterTest  ..>  EstimateNetProfitPresenter : «create»
  EstimateNetProfitView "1" *--> "controller 1" EstimateNetProfitController
  EstimateNetProfitView "1" *--> "presenter 1" EstimateNetProfitPresenter
  EstimateNetProfitView  ..>  EstimateNetProfitView
  EstimateNetProfitViewTest  ..>  EstimateNetProfitController : «create»
  EstimateNetProfitViewTest  ..>  EstimateNetProfitInputBoundary
  EstimateNetProfitViewTest  ..>  EstimateNetProfitInputData
  EstimateNetProfitViewTest  ..>  EstimateNetProfitPresenter : «create»
  EstimateNetProfitViewTest  ..>  EstimateNetProfitView : «create»
  EstimateNetProfitViewTest  ..>  EstimateNetProfitViewTest
  InputPageState  ..>  PageState
  SellingPriorityView  -->  InputPageState
  ItemFactory  ..>  Item : «create»
  ItemFactory  ..>  ItemFactory
  ItemPricingAdapterTest  ..>  Item : «create»
  ItemPricingAdapterTest  ..>  ItemPricingAdapterTest
  ItemPricingAdapterTest  ..>  ItemPricingController : «create»
  ItemPricingAdapterTest  ..>  ItemPricingDataAccessInterface
  ItemPricingAdapterTest  ..>  ItemPricingInputBoundary
  ItemPricingAdapterTest  ..>  ItemPricingInputData
  ItemPricingAdapterTest  ..>  ItemPricingInteractor : «create»
  ItemPricingAdapterTest  ..>  ItemPricingOutputData : «create»
  ItemPricingAdapterTest  ..>  ItemPricingPresenter : «create»
  ItemPricingAdapterTest  ..>  ItemPricingState
  ItemPricingAdapterTest  ..>  ItemPricingViewModel : «create»
  ItemPricingAdapterTest  ..>  ListingRow
  ItemPricingAdapterTest  ..>  PriceRow
  ItemPricingAdapterTest  ..>  PriceStatistics : «create»
  ItemPricingAdapterTest  ..>  ReliabilityStatistics : «create»
  ItemPricingController "1" *--> "itemPricingInteractor 1" ItemPricingInputBoundary
  ItemPricingController  ..>  ItemPricingInputData : «create»
  ItemPricingDataAccessInterface  ..>  Item
  ItemPricingInputBoundary  ..>  ItemPricingInputData
  ItemPricingInteractor  ..>  Item
  ItemPricingInteractor "1" *--> "itemPricingDataAccessObject 1" ItemPricingDataAccessInterface
  ItemPricingInteractor  ..>  ItemPricingInputBoundary
  ItemPricingInteractor  ..>  ItemPricingInputData
  ItemPricingInteractor  ..>  ItemPricingInteractor
  ItemPricingInteractor "1" *--> "buyerPresenter 1" ItemPricingOutputBoundary
  ItemPricingInteractor  ..>  ItemPricingOutputData : «create»
  ItemPricingInteractor  ..>  PriceStatistics : «create»
  ItemPricingInteractor  ..>  ReliabilityStatistics : «create»
  ItemPricingInteractorTest  ..>  Item
  ItemPricingInteractorTest  ..>  ItemFactory : «create»
  ItemPricingInteractorTest "1" *--> "FACTORY 1" ItemFactory
  ItemPricingInteractorTest  ..>  ItemPricingDataAccessInterface
  ItemPricingInteractorTest  ..>  ItemPricingInputData : «create»
  ItemPricingInteractorTest  ..>  ItemPricingInteractor : «create»
  ItemPricingInteractorTest  ..>  ItemPricingInteractorTest
  ItemPricingInteractorTest  ..>  ItemPricingOutputData
  ItemPricingInteractorTest  ..>  PriceStatistics
  ItemPricingInteractorTest  ..>  RecordingPresenter : «create»
  ItemPricingInteractorTest  ..>  ReliabilityStatistics
  ItemPricingOutputBoundary  ..>  ItemPricingOutputData
  ItemPricingOutputData "1" *--> "items *" Item
  ItemPricingOutputData "1" *--> "statisticsByCondition *" PriceStatistics
  ItemPricingOutputData "1" *--> "reliabilityStatistics 1" ReliabilityStatistics
  ItemPricingPanel  ..>  Item
  ItemPricingPanel "1" *--> "controller 1" ItemPricingController
  ItemPricingPanel  ..>  ItemPricingPanel
  ItemPricingPanel  ..>  ItemPricingState
  ItemPricingPanel  ..>  ItemPricingViewModel
  ItemPricingPanel "1" *--> "shownListings *" ListingRow
  ItemPricingPanel  ..>  PriceRow
  ItemPricingPanelTest  ..>  Item : «create»
  ItemPricingPanelTest  ..>  ItemPricingController : «create»
  ItemPricingPanelTest  ..>  ItemPricingDataAccessInterface
  ItemPricingPanelTest  ..>  ItemPricingInteractor : «create»
  ItemPricingPanelTest  ..>  ItemPricingPanel : «create»
  ItemPricingPanelTest  ..>  ItemPricingPanelTest
  ItemPricingPanelTest  ..>  ItemPricingPresenter : «create»
  ItemPricingPanelTest  ..>  ItemPricingViewModel : «create»
  ItemPricingPresenter  ..>  Item
  ItemPricingPresenter  ..>  ItemPricingOutputBoundary
  ItemPricingPresenter  ..>  ItemPricingOutputData
  ItemPricingPresenter  ..>  ItemPricingPresenter
  ItemPricingPresenter  ..>  ItemPricingState : «create»
  ItemPricingPresenter "1" *--> "viewModel 1" ItemPricingViewModel
  ItemPricingPresenter  ..>  ListingRow : «create»
  ItemPricingPresenter  ..>  PriceRow : «create»
  ItemPricingPresenter  ..>  PriceStatistics
  ItemPricingPresenter  ..>  ReliabilityStatistics
  ItemPricingState  ..>  ItemPricingState : «create»
  ItemPricingState "1" *--> "listings *" ListingRow
  ItemPricingState "1" *--> "priceRows *" PriceRow
  ItemPricingViewModel "1" *--> "state 1" ItemPricingState
  JsonBuyerWishlistDataAccessObject  ..>  BuyerWishlistDataAccessInterface
  JsonBuyerWishlistDataAccessObject  ..>  Item : «create»
  JsonBuyerWishlistDataAccessObject  ..>  JsonBuyerWishlistDataAccessObject
  JsonBuyerWishlistDataAccessObject  ..>  WishlistEntry : «create»
  JsonBuyerWishlistDataAccessObjectTest  ..>  BuyerWishlistController : «create»
  JsonBuyerWishlistDataAccessObjectTest  ..>  BuyerWishlistInteractor : «create»
  JsonBuyerWishlistDataAccessObjectTest  ..>  BuyerWishlistPresenter : «create»
  JsonBuyerWishlistDataAccessObjectTest  ..>  BuyerWishlistState
  JsonBuyerWishlistDataAccessObjectTest  ..>  BuyerWishlistViewModel : «create»
  JsonBuyerWishlistDataAccessObjectTest  ..>  Item : «create»
  JsonBuyerWishlistDataAccessObjectTest  ..>  JsonBuyerWishlistDataAccessObject : «create»
  JsonBuyerWishlistDataAccessObjectTest  ..>  JsonBuyerWishlistDataAccessObjectTest
  JsonBuyerWishlistDataAccessObjectTest  ..>  UserProfile : «create»
  JsonBuyerWishlistDataAccessObjectTest  ..>  WishlistEntry : «create»
  ListingRow "1" *--> "item 1" Item
  ItemPricingState  -->  ListingRow
  Main  ..>  APIDataAccessObject : «create»
  Main  ..>  AppBuilder : «create»
  Main  ..>  BuyerWishlistFactory
  Main  ..>  BuyerWishlistPanel
  Main  ..>  CachingItemPricingDataAccess : «create»
  Main  ..>  ItemPricingDataAccessInterface
  Main  ..>  Main
  CachingItemPricingDataAccessTest  -->  MutableClock
  NetProfitPageState  ..>  PageState
  SellingPriorityView  -->  NetProfitPageState
  SellingPriorityView  -->  PageState
  ItemPricingState  -->  PriceRow
  EstimateNetProfitOutputData  -->  PriceScenario
  ItemPricingOutputData  -->  PriceStatistics
  ItemPricingInteractorTest  -->  RecordingPresenter
  RecordingPresenter  ..>  ItemPricingOutputBoundary
  RecordingPresenter "1" *--> "success 1" ItemPricingOutputData
  SellingPriorityInteractorTest  -->  RecordingPresenter
  RecordingPresenter  ..>  SellingPriorityOutputBoundary
  RecordingPresenter "1" *--> "success 1" SellingPriorityOutputData
  ItemPricingOutputData  -->  ReliabilityStatistics
  ResultsPageState  ..>  NetProfitPageState : «create»
  ResultsPageState  ..>  PageState
  SellingPriorityView  -->  ResultsPageState
  SellerItemSelectionViewTest  ..>  SellerItemSelectionView : «create»
  SellerItemSelectionViewTest "1" *--> "view 1" SellerItemSelectionView
  SellerItemSelectionViewTest  ..>  SellerItemSelectionViewTest
  SellingPriorityController "1" *--> "interactor 1" SellingPriorityInputBoundary
  SellingPriorityController  ..>  SellingPriorityInputData : «create»
  SellingPriorityController  ..>  SellingPriorityItemInputData : «create»
  SellingPriorityController "1" *--> "pendingItems *" SellingPriorityItemInputData
  SellingPriorityDataAccessInterface  ..>  Item
  SellingPriorityInputBoundary  ..>  SellingPriorityInputData
  SellingPriorityInputData "1" *--> "items *" SellingPriorityItemInputData
  SellingPriorityInteractor  ..>  Item
  SellingPriorityInteractor "1" *--> "dataAccessObject 1" SellingPriorityDataAccessInterface
  SellingPriorityInteractor  ..>  SellingPriorityInputBoundary
  SellingPriorityInteractor  ..>  SellingPriorityInputData
  SellingPriorityInteractor  ..>  SellingPriorityInteractor
  SellingPriorityInteractor  ..>  SellingPriorityItemInputData
  SellingPriorityInteractor  ..>  SellingPriorityItemOutputData : «create»
  SellingPriorityInteractor "1" *--> "presenter 1" SellingPriorityOutputBoundary
  SellingPriorityInteractor  ..>  SellingPriorityOutputData : «create»
  SellingPriorityInteractorTest  ..>  Item : «create»
  SellingPriorityInteractorTest  ..>  RecordingPresenter : «create»
  SellingPriorityInteractorTest  ..>  SellingPriorityDataAccessInterface
  SellingPriorityInteractorTest  ..>  SellingPriorityInputData : «create»
  SellingPriorityInteractorTest  ..>  SellingPriorityInteractor : «create»
  SellingPriorityInteractorTest  ..>  SellingPriorityInteractorTest
  SellingPriorityInteractorTest  ..>  SellingPriorityItemInputData : «create»
  SellingPriorityInteractorTest  ..>  SellingPriorityItemOutputData
  SellingPriorityInteractorTest  ..>  SellingPriorityOutputData
  SellingPriorityOutputBoundary  ..>  Item
  SellingPriorityOutputBoundary  ..>  SellingPriorityOutputData
  SellingPriorityOutputData "1" *--> "items *" SellingPriorityItemOutputData
  SellingPriorityPresenter  ..>  Item
  SellingPriorityPresenter  ..>  SellingPriorityItemOutputData
  SellingPriorityPresenter  ..>  SellingPriorityOutputBoundary
  SellingPriorityPresenter  ..>  SellingPriorityOutputData
  SellingPriorityPresenter  ..>  SellingPriorityPresenter
  SellingPriorityPresenter  ..>  SellingPriorityViewModel : «create»
  SellingPriorityPresenter "1" *--> "viewModel 1" SellingPriorityViewModel
  SellingPriorityView  ..>  InputPageState : «create»
  SellingPriorityView "1" *--> "currentPageState 1" PageState
  SellingPriorityView  ..>  ResultsPageState : «create»
  SellingPriorityView "1" *--> "controller 1" SellingPriorityController
  SellingPriorityView "1" *--> "presenter 1" SellingPriorityPresenter
  SellingPriorityView  ..>  SellingPriorityView
  SellingPriorityView  ..>  SellingPriorityViewModel
  SellingPriorityViewModel  ..>  SellingPriorityViewModel
  Store  ..>  BuyerWishlistDataAccessInterface
  BuyerWishlistInteractorTest  -->  Store
  Store "1" *--> "saved *" WishlistEntry
  TestOAuthAPI  ..>  APIDataAccessObject : «create»
  EstimateNetProfitInteractorTest  -->  TestOutputBoundary
  TestOutputBoundary  ..>  EstimateNetProfitOutputBoundary
  TestOutputBoundary "1" *--> "outputData 1" EstimateNetProfitOutputData
  UserProfile "1" *--> "role 1" UserRole
  UserProfile "1" *--> "wishlist *" WishlistEntry
  UserProfile  -->  UserRole
  WishlistEntry "1" *--> "item 1" Item
  WishlistEntry  ..>  WishlistEntry

```
### Sequence Diagrams
#### Analyze Estimate Net Profit
```mermaid
sequenceDiagram
    actor Seller
    participant View as EstimateNetProfitView
    participant Controller as EstimateNetProfitController
    participant Interactor as EstimateNetProfitInteractor
    participant DataAccess as EstimateNetProfitDataAccess
    participant API as eBay Browse API
    participant Strategy as EbayFeeStrategy
    participant Presenter as EstimateNetProfitPresenter

    Seller->>View: Enter product and pricing information
    Seller->>View: Click Calculate Net Profit

    Note over View: Validate inputs and parse numeric values

    View->>Controller: execute(searchTerm, prices, costs)
    Controller->>Controller: Create EstimateNetProfitInputData
    Controller->>Interactor: execute(inputData)

    Interactor->>DataAccess: getItemsForSearchTerm(searchTerm)
    DataAccess->>API: Search eBay listings
    API-->>DataAccess: Return listing data
    DataAccess-->>Interactor: Return List<Item>

    Interactor->>Strategy: calculateFee(saleAmount)
    Strategy-->>Interactor: Return eBay fee

    Interactor->>Interactor: Calculate total selling cost
    Interactor->>Interactor: Calculate net profit and profit margin
    Interactor->>Interactor: Calculate market price statistics

    loop Five price scenarios (80%, 90%, 100%, 110%, 120%)
        Interactor->>Strategy: calculateFee(scenario sale amount)
        Strategy-->>Interactor: Return scenario fee
        Interactor->>Interactor: Calculate scenario profit and margin
    end

    Interactor->>Interactor: Create EstimateNetProfitOutputData
    Interactor->>Presenter: present(outputData)

    Presenter->>Presenter: Format currency and percentages
    View->>Presenter: Read formatted results
    Presenter-->>View: Return formatted results

    View->>View: Update result labels and scenario table
    View-->>Seller: Display profit analysis and market statistics
```
#### Selling Priority Recommendations
```mermaid
sequenceDiagram
actor Seller
participant View as SellingPriorityView
participant Controller as SellingPriorityController
participant Interactor as SellingPriorityInteractor
participant Gateway as SellingPriorityDataAccessInterface
participant DAO as APIDataAccessObject
participant API as eBay Browse API
participant Presenter as SellingPriorityPresenter
participant Model as SellingPriorityViewModel

    Seller->>View: Enter product name and click Search
    View->>Controller: searchItems(searchTerm)
    Controller->>Interactor: searchItems(searchTerm)
    Interactor->>Gateway: getItemsForSearchTerm(searchTerm)
    Gateway->>DAO: Retrieve matching listings
    DAO->>API: Search active listings
    API-->>DAO: Return listing data
    DAO-->>Gateway: Return List<Item>
    Gateway-->>Interactor: Return List<Item>
    Interactor->>Presenter: prepareSearchResultsView(items)
    Presenter->>Model: Create search result rows
    View->>Presenter: getViewModel()
    Presenter-->>View: Return ViewModel
    View-->>Seller: Display search results

    loop For each selected item
        Seller->>View: Select item and enter ideal price and preparation time
        View->>Controller: addItem(name, condition, category, price, time)
        Controller->>Controller: Store SellingPriorityItemInputData
    end

    Seller->>View: Click Confirm Items
    View->>Controller: execute()
    Controller->>Controller: Create SellingPriorityInputData
    Controller->>Interactor: execute(inputData)

    Interactor->>Interactor: Validate item information
    Interactor->>Interactor: Find minimum positive preparation time

    loop For each item
        Interactor->>Gateway: getComparableItems(name, condition, category)
        Gateway->>DAO: Retrieve comparable listings
        DAO->>API: Search eBay listings
        API-->>DAO: Return listing data
        DAO-->>Gateway: Return comparable Items
        Gateway-->>Interactor: Return comparable Items
        Interactor->>Interactor: Calculate Market Score
        Interactor->>Interactor: Calculate Preparation Score
        Interactor->>Interactor: Calculate Total Score (70/30)
    end

    Interactor->>Interactor: Sort by Total Score descending
    Interactor->>Presenter: prepareSuccessView(outputData)
    Presenter->>Model: Create ranked result rows
    View->>Presenter: getViewModel()
    Presenter-->>View: Return ViewModel
    View-->>Seller: Display ranked selling priority results

    opt Seller chooses to estimate net profit
        Seller->>View: Click Continue and select Yes
        View->>View: Invoke onNetProfitSelected callback
    end
```
#### Get Item Pricing Data
```mermaid
sequenceDiagram
    actor Buyer
    participant View as Item Pricing Panel
    participant Controller as ItemPricing Controller
    participant Interactor as ItemPricing Interactor
    participant Cache as Caching Data Access (Decorator)
    participant Store as API Data Access Object
    participant API as eBay Browse API
    participant Presenter as ItemPricing Presenter
    participant Model as ItemPricing ViewModel

    Buyer->>View: Enter item name and click Search
    Note over View: Runs in a background worker so the window stays responsive
    View->>Controller: Search for term
    Controller->>Interactor: execute(input data)

    alt Search term is blank
        Interactor->>Presenter: prepareFailView("Please enter an item")
    else Search term is valid
        Interactor->>Cache: getItemsForSearchTerm(term)
        Note over Cache: Same interface as the real data access. Search term is trimmed and lower-cased to form the cache key
        alt Fresh result cached (under 5 minutes old)
            Cache-->>Interactor: Cached items, no API call
        else Not cached or expired
            Cache->>Store: getItemsForSearchTerm(term)
            Store->>API: Search active listings (OAuth token)
            API-->>Store: Listing JSON or error
            Store-->>Cache: Items, or IOException
            opt Result is not empty
                Cache->>Cache: Remember result (oldest entry evicted at 50 terms)
            end
            Cache-->>Interactor: Items, or IOException
        end

        alt Data could not be retrieved
            Interactor->>Presenter: prepareFailView("Could not retrieve data")
        else No listings found
            Interactor->>Presenter: prepareFailView("No data found")
        else Only for-parts listings found
            Interactor->>Presenter: prepareFailView("Only for-parts listings")
        else Listings found
            Interactor->>Interactor: Exclude for-parts and not-working listings
            Interactor->>Interactor: Keep the most common currency
            Interactor->>Interactor: Group by condition
            Interactor->>Interactor: Remove price outliers per condition (IQR rule)
            Interactor->>Interactor: Calculate price statistics, overall and per condition
            Interactor->>Interactor: Rate reliability from seller feedback
            Interactor->>Presenter: prepareSuccessView(output data)
        end
    end

    Presenter->>Presenter: Format prices, notes and listing links
    Presenter->>Model: Update displayed state
    Model-->>View: Notify state change
    View-->>Buyer: Show price statistics, reliability and listings, or the error message

    opt Select a listing
        Buyer->>View: Select a listing row
        Note over View: Selected item and link are handed to the Wishlist panel by the application wiring
    end
```
#### Manage Buyer Wishlist
```mermaid
sequenceDiagram
    actor Buyer
    participant View as Buyer / Wishlist View
    participant Controller as Wishlist Controller
    participant Interactor as Wishlist Interactor
    participant Store as Wishlist Data Access
    participant File as Local JSON File
    participant Presenter as Wishlist Presenter
    participant Model as Wishlist ViewModel

    Note over View,Interactor: Selected item data comes from the existing search feature
    Buyer->>View: Select item and click Add to Wishlist
    View->>Controller: Add selected item
    Controller->>Interactor: Add item request
    Interactor->>Store: Load saved items
    Store->>File: Read JSON
    File-->>Store: Saved items
    Store-->>Interactor: Current wishlist
    Interactor->>Interactor: Validate item and check for duplicates
    alt Item is already saved
        Interactor->>Presenter: Present duplicate message
    else Item can be added
        Interactor->>Store: Save updated wishlist
        Store->>File: Write JSON
        File-->>Store: Save result
        Store-->>Interactor: Save result
        alt Save succeeds
            Interactor->>Presenter: Present updated wishlist
        else Save fails
            Interactor->>Presenter: Present error without confirming addition
        end
    end
    Presenter->>Model: Update displayed state
    Model-->>View: Notify state change
    View-->>Buyer: Show result

    opt View saved items, including after reopening
        Buyer->>View: Open Wishlist
        View->>Controller: Request saved items
        Controller->>Interactor: View wishlist request
        Interactor->>Store: Load saved items
        Store->>File: Read JSON
        File-->>Store: Saved data or load error
        Store-->>Interactor: Saved items or load error
        Interactor->>Presenter: Present items, empty state, or error
        Presenter->>Model: Update displayed state
        Model-->>View: Notify state change
        View-->>Buyer: Display result
    end

    opt Remove a saved item
        Buyer->>View: Select saved item and click Remove
        View->>Controller: Remove selected item
        Controller->>Interactor: Remove item request
        Interactor->>Store: Save wishlist without selected item
        Store->>File: Write JSON
        File-->>Store: Save result
        Store-->>Interactor: Save result
        Interactor->>Presenter: Present updated list or save error
        Presenter->>Model: Update displayed state
        Model-->>View: Notify state change
        View-->>Buyer: Display result
    end
```
---
## How to Run
Ensure that you have an `ebay-config-default.yaml` file containing the appropriate eBay Browse API Developer Secrets,
and run `Main.java`. A default template file is provided for self-hosted applications to use with their own credentials.
---

