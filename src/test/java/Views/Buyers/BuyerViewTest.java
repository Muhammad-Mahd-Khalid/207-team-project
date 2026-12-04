package Views.Buyers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import Entities.Item;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingController;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingPresenter;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingViewModel;
import UseCases.Buyers.ItemPricing.ItemPricingInteractor;
import Views.Buyers.ItemPricing.ItemPricingPanel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** Checks that the buyer screen hands the selected UC3 listing to the wishlist slot. */
class BuyerViewTest {

  private static <T extends Component> T find(Container root, String name, Class<T> type) {
    for (Component child : root.getComponents()) {
      if (name.equals(child.getName()) && type.isInstance(child)) {
        return type.cast(child);
      }
      if (child instanceof Container) {
        final T found = find((Container) child, name, type);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  private static void search(BuyerView view, String term) throws Exception {
    find(view, "searchField", JTextField.class).setText(term);
    final JButton button = find(view, "searchButton", JButton.class);
    button.doClick();
    final long deadline = System.currentTimeMillis() + 5000;
    while (!button.isEnabled() && System.currentTimeMillis() < deadline) {
      Thread.sleep(20);
    }
    SwingUtilities.invokeAndWait(() -> {});
  }

  @Test
  void selectedListingReachesWishlistAndClearsOnNewSearch() throws Exception {
    final List<Item> items = new ArrayList<>();
    for (int i = 0; i < 3; i++) {
      items.add(
          new Item("v1|20000000000" + i + "|0", "Lens " + i, 50 + i, "USD", "Used", "L", 99.0));
    }
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    final ItemPricingPanel pricing =
        new ItemPricingPanel(
            new ItemPricingController(
                new ItemPricingInteractor(term -> items, new ItemPricingPresenter(viewModel))),
            viewModel);
    final List<String> received = new ArrayList<>();
    final BuyerView view =
        new BuyerView(
            pricing,
            new JLabel("wishlist stand-in"),
            (item, url) -> received.add(item == null ? "cleared" : item.getItemId() + " " + url),
            () -> {});

    search(view, "lens");
    final JTable listings = find(view, "listingTable", JTable.class);
    listings.setRowSelectionInterval(2, 2);
    assertEquals(
        "v1|200000000002|0 https://www.ebay.com/itm/200000000002",
        received.get(received.size() - 1));

    search(view, "lens");
    assertEquals("cleared", received.get(received.size() - 1));
    assertTrue(find(view, "searchField", JTextField.class) != null);
  }
}
