package Program;

import Entities.Item;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingController;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingPresenter;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingViewModel;
import InterfaceAdapters.Sellers.SellingPriority.SellingPriorityController;
import InterfaceAdapters.Sellers.SellingPriority.SellingPriorityPresenter;
import UseCases.Buyers.ItemPricing.ItemPricingDataAccessInterface;
import UseCases.Buyers.ItemPricing.ItemPricingInteractor;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitDataAccessInterface;
import UseCases.Sellers.SellingPriority.SellingPriorityDataAccessInterface;
import UseCases.Sellers.SellingPriority.SellingPriorityInteractor;
import Views.Buyers.BuyerView;
import Views.Buyers.ItemPricing.ItemPricingPanel;
import Views.RoleSelectionPanel;
import Views.Sellers.EstimateNetProfit.EstimateNetProfitFactory;
import Views.Sellers.EstimateNetProfit.EstimateNetProfitView;
import Views.Sellers.SellerItemSelectionView;
import Views.Sellers.SellingPriority.SellingPriorityView;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.function.BiConsumer;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Builder pattern, as in the course's ca-user-login AppBuilder. The application shows one screen at
 * a time: first the buyer/seller question, then the buyer screen or the seller screen. The screens
 * are cards of one panel and the builder wires each use case into its screen.
 */
public class AppBuilder {
  static final String ROLE_VIEW = "role";
  static final String BUYER_VIEW = "buyer";
  static final String SELLER_VIEW = "seller";
  private static final String TITLE = "eBay Analyzer";

  private final CardLayout cards = new CardLayout();
  private final JPanel screens = new JPanel(cards);
  private EstimateNetProfitDataAccessInterface estimateNetProfitDataAccess;
  private SellingPriorityDataAccessInterface sellingPriorityDataAccess;

  /** Adds the first screen, which asks whether the user is a buyer or a seller. */
  public AppBuilder addRoleSelectionView() {
    addScreen(ROLE_VIEW, new RoleSelectionPanel(() -> show(BUYER_VIEW), () -> show(SELLER_VIEW)));
    return this;
  }

  /** Adds the buyer screen with a stand-in where the wishlist will go. */
  public AppBuilder addBuyerView(ItemPricingDataAccessInterface dataAccess) {
    return addBuyerView(
        dataAccess,
        new JLabel("Wishlist is not connected yet.", SwingConstants.CENTER),
        (i, u) -> {});
  }

  /**
   * Adds the buyer screen: UC3 item pricing wired here, plus the wishlist view built by the caller.
   *
   * @param wishlistView the wishlist component
   * @param wishlistSelection receives the item and eBay link the buyer selects, for the wishlist
   */
  public AppBuilder addBuyerView(
      ItemPricingDataAccessInterface dataAccess,
      JComponent wishlistView,
      BiConsumer<Item, String> wishlistSelection) {
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    final ItemPricingPresenter presenter = new ItemPricingPresenter(viewModel);
    final ItemPricingInteractor interactor = new ItemPricingInteractor(dataAccess, presenter);
    final ItemPricingController controller = new ItemPricingController(interactor);
    final ItemPricingPanel pricing = new ItemPricingPanel(controller, viewModel);
    addScreen(
        BUYER_VIEW, new BuyerView(pricing, wishlistView, wishlistSelection, () -> show(ROLE_VIEW)));
    return this;
  }

  /**
   * Adds the seller selection page and configures both seller use cases.
   *
   * @param netProfitDataAccess data access for Estimate Net Profit
   * @param priorityDataAccess data access for Selling Priority
   * @return this AppBuilder
   */
  public AppBuilder addSellerView(
      EstimateNetProfitDataAccessInterface netProfitDataAccess,
      SellingPriorityDataAccessInterface priorityDataAccess) {

    this.estimateNetProfitDataAccess = netProfitDataAccess;
    this.sellingPriorityDataAccess = priorityDataAccess;

    SellerItemSelectionView sellerSelectionView =
        new SellerItemSelectionView(
            this::openEstimateNetProfit, this::openSellingPriority, () -> show(ROLE_VIEW));

    addScreen(SELLER_VIEW, sellerSelectionView);

    return this;
  }

  /** Opens the Estimate Net Profit use case. */
  private void openEstimateNetProfit() {

    EstimateNetProfitView view = EstimateNetProfitFactory.createView(estimateNetProfitDataAccess);

    view.setVisible(true);
  }

  /** Opens the Selling Priority use case. */
  private void openSellingPriority() {

    SellingPriorityPresenter presenter = new SellingPriorityPresenter();

    SellingPriorityInteractor interactor =
        new SellingPriorityInteractor(sellingPriorityDataAccess, presenter);

    SellingPriorityController controller = new SellingPriorityController(interactor);

    new SellingPriorityView(controller, presenter, this::openEstimateNetProfit);
  }

  /** Adds a stand-in for the seller screen, which is not built yet. */
  public AppBuilder addSellerPlaceholder() {
    final JPanel panel = new JPanel(new BorderLayout());
    panel.add(new JLabel("Seller tools are coming soon.", SwingConstants.CENTER));
    addScreen(SELLER_VIEW, panel);
    return this;
  }

  /** Returns the window content, showing the role question first, without creating a window. */
  public JComponent buildContent() {
    show(ROLE_VIEW);
    return screens;
  }

  /** Creates the application window. Call it on the Swing event dispatch thread. */
  public JFrame build() {
    final JFrame frame = new JFrame(TITLE);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.add(buildContent());
    frame.setPreferredSize(new Dimension(1000, 800));
    frame.pack();
    frame.setLocationRelativeTo(null);
    return frame;
  }

  private void addScreen(String name, JComponent screen) {
    screen.setName(name);
    screens.add(screen, name);
  }

  private void show(String name) {
    cards.show(screens, name);
  }
}
