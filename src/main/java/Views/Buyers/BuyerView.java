package Views.Buyers;

import Entities.Item;
import Views.Buyers.ItemPricing.ItemPricingPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;

/**
 * The buyer's screen: item pricing (UC3) above the wishlist (UC4). This class only lays the two out
 * and connects them: whenever the buyer selects a listing in the pricing view, that item and its
 * eBay link are passed to {@code wishlistSelection}, which is the wishlist panel's setSelectedItem.
 * Neither view knows about the other.
 */
public class BuyerView extends JPanel {

  /**
   * Creates the screen.
   *
   * @param pricing the UC3 view
   * @param wishlist the UC4 view, or any stand-in component
   * @param wishlistSelection receives the selected item and link, or null and null when cleared
   * @param onSwitchRole runs when the user wants to go back to the buyer/seller question
   */
  public BuyerView(
      ItemPricingPanel pricing,
      JComponent wishlist,
      BiConsumer<Item, String> wishlistSelection,
      Runnable onSwitchRole) {
    super(new BorderLayout());
    pricing.addListingSelectionListener(wishlistSelection);

    final JButton switchRole = new JButton("Switch role");
    switchRole.setName("switchRoleButton");
    switchRole.addActionListener(event -> onSwitchRole.run());
    final JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    bar.add(switchRole);
    bar.add(new JLabel("Buyer"));

    final JPanel wishlistHolder = new JPanel(new BorderLayout());
    wishlistHolder.setBorder(BorderFactory.createTitledBorder("Wishlist"));
    wishlistHolder.add(wishlist, BorderLayout.CENTER);

    final JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pricing, wishlistHolder);
    split.setResizeWeight(0.75);
    split.setOneTouchExpandable(true);

    add(bar, BorderLayout.NORTH);
    add(split, BorderLayout.CENTER);
  }
}
