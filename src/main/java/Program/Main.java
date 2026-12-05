package Program;

import DataAccess.APIDataAccessObject;
import UseCases.Buyers.ItemPricing.ItemPricingDataAccessInterface;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Application entry point. It opens on the buyer/seller question. The eBay credentials file is the
 * first argument, else the EBAY_CONFIG environment variable, else the default path used by the
 * integration test.
 */
public final class Main {
  static final String DEFAULT_CONFIG_PATH = "src/main/resources/ebay-config-default.yaml";

  private Main() {}

  /** Starts the application. */
  public static void main(String[] args) {
    final String configPath = resolveConfigPath(args, System.getenv("EBAY_CONFIG"));

    // The data access object contacts eBay for a token, so create it before touching the UI.
    final ItemPricingDataAccessInterface dataAccess;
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
            new AppBuilder()
                .addRoleSelectionView()
                .addBuyerView(dataAccess)
                .addSellerPlaceholder()
                .build()
                .setVisible(true));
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
