package Program;

import DataAccess.APIDataAccessObject;
import DataAccess.CachingItemPricingDataAccess;
import UseCases.Buyers.ItemPricing.ItemPricingDataAccessInterface;
import Views.Buyers.BuyerWishlist.BuyerWishlistPanel;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Application entry point. It opens on the buyer/seller question. The eBay credentials file is the
 * first argument, else the EBAY_CONFIG environment variable, else the default path used by the
 * integration test.
 */
public final class Main {
  static final String DEFAULT_CONFIG_PATH = "src/main/resources/ebay-config-default.yaml";
  static final Duration SEARCH_CACHE_TIME_TO_LIVE = Duration.ofMinutes(5);

  private Main() {}

  /** Starts the application. */
  public static void main(String[] args) {
    final String configPath = resolveConfigPath(args, System.getenv("EBAY_CONFIG"));

    // The data access object contacts eBay for a token, so create it before touching the UI.
    final APIDataAccessObject dataAccess;
    try {
      dataAccess = new APIDataAccessObject(configPath);
    } catch (IOException e) {
      SwingUtilities.invokeLater(
          () -> {
            JOptionPane.showMessageDialog(
                null,
                "Could not start: " + e.getMessage(),
                "eBay Analyzer",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
          });
      return;
    }

    SwingUtilities.invokeLater(
        () ->
            buildApp(dataAccess, Path.of("data", "buyer-wishlist.json")).build().setVisible(true));
  }

  // Used by the main application with the real API data access object.
  static AppBuilder buildApp(APIDataAccessObject dataAccess, Path wishlistFile) {
    final CachingItemPricingDataAccess cached =
            new CachingItemPricingDataAccess(dataAccess, SEARCH_CACHE_TIME_TO_LIVE);
    final BuyerWishlistPanel wishlist = BuyerWishlistFactory.create(wishlistFile);

    return new AppBuilder()
            .addRoleSelectionView()
            .addBuyerView(cached, wishlist, wishlist::setSelectedItem)
            .addSellerView(cached::getItemsForSearchTerm, dataAccess);
  }

  // Used by tests that only provide buyer search functionality.
  static AppBuilder buildApp(ItemPricingDataAccessInterface dataAccess, Path wishlistFile) {
    final BuyerWishlistPanel wishlist = BuyerWishlistFactory.create(wishlistFile);

    return new AppBuilder()
        .addRoleSelectionView()
        .addBuyerView(dataAccess, wishlist, wishlist::setSelectedItem)
        .addSellerPlaceholder();
  }

  /** Picks the credentials file: argument first, then environment value, then the default. */
  static String resolveConfigPath(String[] args, String environmentValue) {
    if (args.length > 0 && !args[0].trim().isEmpty()) {
      return args[0].trim();
    }
    if (environmentValue != null && !environmentValue.trim().isEmpty()) {
      return environmentValue.trim();
    }
    return DEFAULT_CONFIG_PATH;
  }
}
