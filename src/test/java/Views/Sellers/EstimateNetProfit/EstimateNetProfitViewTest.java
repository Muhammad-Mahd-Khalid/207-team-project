package Views.Sellers.EstimateNetProfit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import InterfaceAdapters.Sellers.EstimateNetProfit.EstimateNetProfitController;
import InterfaceAdapters.Sellers.EstimateNetProfit.EstimateNetProfitPresenter;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitInputBoundary;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitInputData;
import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JTextField;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/** Tests for the EstimateNetProfitView. */
class EstimateNetProfitViewTest {

  /** Tests that the view initializes successfully. */
  @Test
  void testViewInitializes() {
    Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

    EstimateNetProfitView view = createView(input -> {});

    try {
      assertNotNull(view);
      assertEquals("Estimate Net Profit", view.getTitle());
    } finally {
      view.dispose();
    }
  }

  /** Tests that the initial result labels display their default values. */
  @Test
  void testInitialResultValues() {
    Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

    EstimateNetProfitPresenter presenter = new EstimateNetProfitPresenter();

    assertEquals("N/A", presenter.getLowestMarketPrice());
    assertEquals("N/A", presenter.getHighestMarketPrice());
    assertEquals("N/A", presenter.getAverageMarketPrice());
    assertEquals("0", presenter.getNumberOfListings());
    assertTrue(presenter.getPriceScenarios().isEmpty());
  }

  /** Tests that the Calculate Net Profit button exists. */
  @Test
  void testCalculateButtonExists() throws Exception {
    Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

    EstimateNetProfitView view = createView(input -> {});

    try {
      JButton button = findButton(view, "Calculate Net Profit");
      assertNotNull(button);
    } finally {
      view.dispose();
    }
  }

  /** Tests that valid inputs are passed to the input boundary. */
  @Test
  void testValidInputIsPassedToController() throws Exception {
    Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

    AtomicReference<EstimateNetProfitInputData> capturedInput = new AtomicReference<>();

    EstimateNetProfitView view = createView(capturedInput::set);

    try {
      setField(view, "searchTermField", "headphones");
      setField(view, "targetSellingPriceField", "250");
      setField(view, "buyerShippingChargeField", "20");
      setField(view, "sellerShippingCostField", "20");
      setField(view, "packagingCostField", "5");

      findButton(view, "Calculate Net Profit").doClick();

      EstimateNetProfitInputData input = capturedInput.get();

      assertNotNull(input);
      assertEquals("headphones", input.getSearchTerm());
      assertEquals(250.0, input.getTargetSellingPrice());
      assertEquals(20.0, input.getBuyerShippingCharge());
      assertEquals(20.0, input.getSellerShippingCost());
      assertEquals(5.0, input.getPackagingCost());
    } finally {
      view.dispose();
    }
  }

  /** Tests that an empty search term is rejected. */
  @Test
  void testEmptySearchTermIsRejected() throws Exception {
    Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

    AtomicReference<EstimateNetProfitInputData> capturedInput = new AtomicReference<>();

    EstimateNetProfitView view = createView(capturedInput::set);

    try {
      setField(view, "searchTermField", "");
      findButton(view, "Calculate Net Profit").doClick();

      assertEquals(null, capturedInput.get());
    } finally {
      view.dispose();
    }
  }

  /** Tests that negative prices are rejected. */
  @Test
  void testNegativePriceIsRejected() throws Exception {
    Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

    AtomicReference<EstimateNetProfitInputData> capturedInput = new AtomicReference<>();

    EstimateNetProfitView view = createView(capturedInput::set);

    try {
      setField(view, "searchTermField", "headphones");
      setField(view, "targetSellingPriceField", "-10");
      setField(view, "buyerShippingChargeField", "20");
      setField(view, "sellerShippingCostField", "20");
      setField(view, "packagingCostField", "5");

      findButton(view, "Calculate Net Profit").doClick();

      assertEquals(null, capturedInput.get());
    } finally {
      view.dispose();
    }
  }

  /**
   * Creates a view with a fake input boundary.
   *
   * @param inputBoundary fake input boundary
   * @return the created view
   */
  private EstimateNetProfitView createView(EstimateNetProfitInputBoundary inputBoundary) {

    EstimateNetProfitController controller = new EstimateNetProfitController(inputBoundary);

    EstimateNetProfitPresenter presenter = new EstimateNetProfitPresenter();

    return new EstimateNetProfitView(controller, presenter);
  }

  /**
   * Sets the text of a private text field.
   *
   * @param view the view
   * @param fieldName the field name
   * @param value the text value
   * @throws Exception if the field cannot be accessed
   */
  private void setField(EstimateNetProfitView view, String fieldName, String value)
      throws Exception {

    Field field = EstimateNetProfitView.class.getDeclaredField(fieldName);
    field.setAccessible(true);
    JTextField textField = (JTextField) field.get(view);
    textField.setText(value);
  }

  /**
   * Finds a button by its displayed text.
   *
   * @param view the view
   * @param text the button text
   * @return the matching button
   */
  private JButton findButton(EstimateNetProfitView view, String text) {

    return findButtonInContainer(view.getContentPane(), text);
  }

  /**
   * Recursively searches for a button.
   *
   * @param container the container
   * @param text the button text
   * @return the matching button, or null
   */
  private JButton findButtonInContainer(java.awt.Container container, String text) {

    for (java.awt.Component component : container.getComponents()) {
      if (component instanceof JButton && ((JButton) component).getText().equals(text)) {
        return (JButton) component;
      }

      if (component instanceof java.awt.Container) {
        JButton result = findButtonInContainer((java.awt.Container) component, text);

        if (result != null) {
          return result;
        }
      }
    }

    return null;
  }
}
