package Program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import DataAccess.JsonBuyerWishlistDataAccessObject;
import Entities.Item;
import Entities.WishlistEntry;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for the screen flow and start-up configuration. */
class AppBuilderTest {

  private static JComponent newApp() {
    return new AppBuilder()
        .addRoleSelectionView()
        .addBuyerView(term -> new ArrayList<>())
        .addSellerPlaceholder()
        .buildContent();
  }

  private static String visibleScreen(JComponent screens) {
    for (Component child : screens.getComponents()) {
      if (child.isVisible()) {
        return child.getName();
      }
    }
    return null;
  }

  private static JButton button(Container root, String name) {
    return find(root, name, JButton.class);
  }

  private static <T extends Component> T find(Container root, String name, Class<T> type) {
    for (Component child : root.getComponents()) {
      if (type.isInstance(child)
          && (name.equals(child.getName())
              || (child instanceof JButton && name.equals(((JButton) child).getText())))) {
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

  @Test
  void opensOnRoleQuestion() {
    assertEquals(AppBuilder.ROLE_VIEW, visibleScreen(newApp()));
  }

  @Test
  void buyerButtonOpensBuyerViewAndSwitchRoleReturns() {
    final JComponent app = newApp();
    button(app, "buyerButton").doClick();
    assertEquals(AppBuilder.BUYER_VIEW, visibleScreen(app));
    button(app, "switchRoleButton").doClick();
    assertEquals(AppBuilder.ROLE_VIEW, visibleScreen(app));
  }

  @Test
  void sellerButtonOpensSellerView() {
    final JComponent app = newApp();
    button(app, "sellerButton").doClick();
    assertEquals(AppBuilder.SELLER_VIEW, visibleScreen(app));
  }

  @Test
  void buyerCanSaveASearchResultFromTheMainApp(@TempDir Path temp) throws Exception {
    final Path wishlistFile = temp.resolve("wishlist.json");
    final Item item = new Item("v1|200000000001|0", "Camera", 50, "USD", "Used", "C", 99.0);
    final AtomicReference<JComponent> app = new AtomicReference<>();
    final CountDownLatch searchFinished = new CountDownLatch(1);
    final CountDownLatch addReady = new CountDownLatch(1);
    SwingUtilities.invokeAndWait(
        () -> {
          final JComponent screens =
              Main.buildApp(term -> List.of(item), wishlistFile).buildContent();
          app.set(screens);
          button(screens, "buyerButton").doClick(0);
          whenEnabled(button(screens, "Add to Wishlist"), addReady);
          find(screens, "searchField", JTextField.class).setText("camera");
          final JButton search = button(screens, "searchButton");
          whenEnabled(search, searchFinished);
          search.doClick(0);
        });
    assertTrue(searchFinished.await(5, TimeUnit.SECONDS), "Search should finish");

    SwingUtilities.invokeAndWait(
        () -> find(app.get(), "listingTable", JTable.class).setRowSelectionInterval(0, 0));
    assertTrue(addReady.await(5, TimeUnit.SECONDS), "Selecting a listing should enable Wishlist");

    final CountDownLatch saveFinished = new CountDownLatch(1);
    SwingUtilities.invokeAndWait(
        () -> {
          final JButton add = button(app.get(), "Add to Wishlist");
          whenEnabled(add, saveFinished);
          add.doClick(0);
        });
    assertTrue(saveFinished.await(5, TimeUnit.SECONDS), "Save should finish");

    final List<WishlistEntry> saved =
        new JsonBuyerWishlistDataAccessObject(wishlistFile).loadItems();
    assertEquals(1, saved.size());
    assertEquals(item.getItemId(), saved.get(0).getItem().getItemId());
    assertEquals("https://www.ebay.com/itm/200000000001", saved.get(0).getListingLink());
  }

  private static void whenEnabled(JButton button, CountDownLatch done) {
    button.addPropertyChangeListener(
        "enabled",
        event -> {
          if (Boolean.TRUE.equals(event.getNewValue())) {
            done.countDown();
          }
        });
  }

  @Test
  void configPathPrefersArgumentThenEnvironmentThenDefault() {
    assertEquals("a.yaml", Main.resolveConfigPath(new String[] {" a.yaml "}, "b.yaml"));
    assertEquals("b.yaml", Main.resolveConfigPath(new String[] {}, "b.yaml"));
    assertEquals(Main.DEFAULT_CONFIG_PATH, Main.resolveConfigPath(new String[] {}, null));
    assertEquals(Main.DEFAULT_CONFIG_PATH, Main.resolveConfigPath(new String[] {"  "}, " "));
  }
}
