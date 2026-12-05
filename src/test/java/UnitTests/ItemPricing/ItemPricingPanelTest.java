package UnitTests.ItemPricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import Entities.Item;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingController;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingPresenter;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingViewModel;
import UseCases.Buyers.ItemPricing.ItemPricingDataAccessInterface;
import UseCases.Buyers.ItemPricing.ItemPricingInteractor;
import Views.Buyers.ItemPricing.ItemPricingPanel;
import java.awt.Component;
import java.awt.Container;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** Drives the real Swing panel headlessly through the whole UC3 stack with a fake data source. */
class ItemPricingPanelTest {

  private static ItemPricingPanel panelWith(ItemPricingDataAccessInterface dao) {
    final ItemPricingViewModel viewModel = new ItemPricingViewModel();
    final ItemPricingController controller =
        new ItemPricingController(
            new ItemPricingInteractor(dao, new ItemPricingPresenter(viewModel)));
    return new ItemPricingPanel(controller, viewModel);
  }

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

  private static void flushEventQueue() throws Exception {
    SwingUtilities.invokeAndWait(() -> {});
  }

  private static void search(ItemPricingPanel panel, String term) throws Exception {
    find(panel, "searchField", JTextField.class).setText(term);
    find(panel, "searchButton", JButton.class).doClick();
    final long deadline = System.currentTimeMillis() + 5000;
    while (!find(panel, "searchButton", JButton.class).isEnabled()
        && System.currentTimeMillis() < deadline) {
      Thread.sleep(20);
    }
    flushEventQueue();
  }

  private static List<Item> sampleItems() {
    final List<Item> items = new ArrayList<>();
    for (int i = 0; i < 6; i++) {
      items.add(
          new Item(
              "v1|10000000000" + i + "|0", "Camera " + i, 100 + i * 10, "USD", "Used", "C", 99.0));
    }
    items.add(new Item("parts", "Broken camera", 10, "USD", "For parts or not working", "C", 99.0));
    return items;
  }

  @Test
  void startsWithHintAndNoRows() {
    final ItemPricingPanel panel = panelWith(term -> new ArrayList<>());
    assertEquals(
        "Enter an item to see its current eBay prices.",
        find(panel, "status", JLabel.class).getText());
    assertEquals(0, find(panel, "priceTable", JTable.class).getRowCount());
  }

  @Test
  void searchShowsStatisticsAndListings() throws Exception {
    final ItemPricingPanel panel = panelWith(term -> sampleItems());
    search(panel, "camera");

    final JTable prices = find(panel, "priceTable", JTable.class);
    final JTable listings = find(panel, "listingTable", JTable.class);
    assertEquals(2, prices.getRowCount());
    assertEquals("All conditions", prices.getValueAt(0, 0));
    assertEquals(6, prices.getValueAt(0, 1));
    assertEquals("100.00 USD", prices.getValueAt(0, 2));
    assertEquals(6, listings.getRowCount());
    assertEquals("Camera 0", listings.getValueAt(0, 0));
    assertEquals("https://www.ebay.com/itm/100000000000", listings.getValueAt(0, 4));
    assertTrue(find(panel, "status", JLabel.class).getText().contains("6 listings"));
    assertTrue(find(panel, "notes", javax.swing.JTextArea.class).getText().contains("for-parts"));
  }

  @Test
  void blankSearchShowsErrorAndClearsTables() throws Exception {
    final ItemPricingPanel panel = panelWith(term -> sampleItems());
    search(panel, "camera");
    search(panel, "   ");

    assertEquals(0, find(panel, "priceTable", JTable.class).getRowCount());
    assertEquals(0, find(panel, "listingTable", JTable.class).getRowCount());
    assertEquals(
        "Please enter an item to search for.", find(panel, "status", JLabel.class).getText());
  }

  @Test
  void dataSourceFailureIsShownAndSearchReenabled() throws Exception {
    final ItemPricingPanel panel =
        panelWith(
            term -> {
              throw new IOException("offline");
            });
    search(panel, "camera");

    assertTrue(find(panel, "status", JLabel.class).getText().startsWith("Could not retrieve"));
    assertTrue(find(panel, "searchButton", JButton.class).isEnabled());
  }

  @Test
  void unexpectedExceptionDoesNotLeaveSearchDisabled() throws Exception {
    final ItemPricingPanel panel =
        panelWith(
            term -> {
              throw new IllegalStateException("boom");
            });
    search(panel, "camera");

    assertTrue(find(panel, "searchButton", JButton.class).isEnabled());
    assertTrue(find(panel, "status", JLabel.class).getText().startsWith("Something went wrong"));
  }

  @Test
  void selectionListenerReceivesChosenListing() throws Exception {
    final ItemPricingPanel panel = panelWith(term -> sampleItems());
    final List<String> selected = new ArrayList<>();
    panel.addListingSelectionListener(
        (item, url) -> selected.add(item == null ? "none" : item.getTitle() + " " + url));
    search(panel, "camera");

    final JTable listings = find(panel, "listingTable", JTable.class);
    listings.setRowSelectionInterval(1, 1);
    assertEquals(
        "Camera 1 https://www.ebay.com/itm/100000000001", selected.get(selected.size() - 1));
    search(panel, "camera");
    assertEquals("none", selected.get(selected.size() - 1));
    assertNotNull(listings);
    assertFalse(selected.isEmpty());
  }
}
