package Program;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComponent;
import org.junit.jupiter.api.Test;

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
    for (Component child : root.getComponents()) {
      if (child instanceof JButton && name.equals(child.getName())) {
        return (JButton) child;
      }
      if (child instanceof Container) {
        final JButton found = button((Container) child, name);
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
  void configPathPrefersArgumentThenEnvironmentThenDefault() {
    assertEquals("a.yaml", Main.resolveConfigPath(new String[] {" a.yaml "}, "b.yaml"));
    assertEquals("b.yaml", Main.resolveConfigPath(new String[] {}, "b.yaml"));
    assertEquals(Main.DEFAULT_CONFIG_PATH, Main.resolveConfigPath(new String[] {}, null));
    assertEquals(Main.DEFAULT_CONFIG_PATH, Main.resolveConfigPath(new String[] {"  "}, " "));
  }
}
