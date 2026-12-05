package Views.Sellers;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JButton;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Tests the Seller Item Selection view. */
public class SellerItemSelectionViewTest {

  private SellerItemSelectionView view;

  /** Sets up the view before each test. */
  @Before
  public void setUp() {
    view = new SellerItemSelectionView(() -> {}, () -> {}, () -> {});
  }

  /** Cleans up the view after each test. */
  @After
  public void tearDown() {
    view = null;
  }

  /** Tests that the Sell One Item button exists. */
  @Test
  public void testSellOneItemButtonExists() {
    JButton button = findButton(view, "Sell One Item");
    assertNotNull(button);
  }

  /** Tests that the Sell Multiple Items button exists. */
  @Test
  public void testSellMultipleItemsButtonExists() {
    JButton button = findButton(view, "Sell Multiple Items");
    assertNotNull(button);
  }

  /** Tests that the Switch role button invokes its callback. */
  @Test
  public void testSwitchRoleButtonInvokesCallback() {
    AtomicBoolean callbackInvoked = new AtomicBoolean(false);

    SellerItemSelectionView switchView =
        new SellerItemSelectionView(() -> {}, () -> {}, () -> callbackInvoked.set(true));

    JButton button = findButton(switchView, "Switch role");

    assertNotNull(button);

    button.doClick();

    assertTrue(callbackInvoked.get());
  }

  /**
   * Finds a button by its displayed text.
   *
   * @param container the container to search
   * @param text the button text
   * @return the matching button, or null if not found
   */
  private JButton findButton(Container container, String text) {
    for (Component component : container.getComponents()) {
      if (component instanceof JButton && ((JButton) component).getText().equals(text)) {
        return (JButton) component;
      }

      if (component instanceof Container) {
        JButton result = findButton((Container) component, text);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
  }
}
