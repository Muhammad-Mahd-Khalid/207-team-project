package Views.Sellers;

import static org.junit.Assert.assertNotNull;

import InterfaceAdapters.Sellers.SellerItemSelectionController;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import javax.swing.JButton;
import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/** Tests the Seller Item Selection view. */
public class SellerItemSelectionViewTest {

  private SellerItemSelectionView view;

  /** Sets up the view before each test. */
  @Before
  public void setUp() {
    Assume.assumeFalse(
        "Cannot create JFrame in headless environment", GraphicsEnvironment.isHeadless());

    SellerItemSelectionController controller = new SellerItemSelectionController();

    view = new SellerItemSelectionView(controller);
  }

  /** Disposes of the view after each test. */
  @After
  public void tearDown() {
    if (view != null) {
      view.dispose();
    }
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
