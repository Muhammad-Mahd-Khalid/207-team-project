package Views.Sellers.EstimateNetProfit;

import InterfaceAdapters.Sellers.EstimateNetProfit.EstimateNetProfitController;
import InterfaceAdapters.Sellers.EstimateNetProfit.EstimateNetProfitPresenter;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** View for the Estimate Net Profit use case. */
public class EstimateNetProfitView extends JFrame {

  private final EstimateNetProfitController controller;
  private final EstimateNetProfitPresenter presenter;

  private final JTextField searchTermField;
  private final JTextField targetSellingPriceField;
  private final JTextField buyerShippingChargeField;
  private final JTextField sellerShippingCostField;
  private final JTextField packagingCostField;

  private final JLabel ebayFeeLabel;
  private final JLabel totalSellingCostLabel;
  private final JLabel netProfitLabel;
  private final JLabel profitMarginLabel;
  private final JLabel lowestMarketPriceLabel;
  private final JLabel highestMarketPriceLabel;
  private final JLabel averageMarketPriceLabel;
  private final JLabel numberOfListingsLabel;

  private final DefaultTableModel priceScenarioTableModel;

  /**
   * Creates the Estimate Net Profit view.
   *
   * @param controller controller for the use case
   * @param presenter presenter for formatting output
   */
  public EstimateNetProfitView(
      EstimateNetProfitController controller, EstimateNetProfitPresenter presenter) {

    this.controller = controller;
    this.presenter = presenter;

    setTitle("Estimate Net Profit");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setSize(1000, 750);
    setLocationRelativeTo(null);

    searchTermField = new JTextField();
    targetSellingPriceField = new JTextField();
    buyerShippingChargeField = new JTextField();
    sellerShippingCostField = new JTextField();
    packagingCostField = new JTextField();

    ebayFeeLabel = new JLabel("N/A");
    totalSellingCostLabel = new JLabel("N/A");
    netProfitLabel = new JLabel("N/A");
    profitMarginLabel = new JLabel("N/A");
    lowestMarketPriceLabel = new JLabel("N/A");
    highestMarketPriceLabel = new JLabel("N/A");
    averageMarketPriceLabel = new JLabel("N/A");
    numberOfListingsLabel = new JLabel("0");

    priceScenarioTableModel =
        new DefaultTableModel(
            new Object[] {
              "Selling Price (USD)",
              "eBay Fee (USD)",
              "Total Cost (USD)",
              "Net Profit (USD)",
              "Profit Margin"
            },
            0) {
          @Override
          public boolean isCellEditable(int row, int column) {
            return false;
          }
        };

    initializeUI();
  }

  /** Initializes the Swing components for the view. */
  private void initializeUI() {

    JPanel inputPanel = new JPanel(new GridLayout(6, 2, 10, 10));
    inputPanel.setBorder(BorderFactory.createTitledBorder("Seller Information"));

    inputPanel.add(new JLabel("Product Search Term:"));
    inputPanel.add(searchTermField);

    inputPanel.add(new JLabel("Target Selling Price (USD):"));
    inputPanel.add(targetSellingPriceField);

    inputPanel.add(new JLabel("Buyer Shipping Charge (USD):"));
    inputPanel.add(buyerShippingChargeField);

    inputPanel.add(new JLabel("Seller Shipping Cost (USD):"));
    inputPanel.add(sellerShippingCostField);

    inputPanel.add(new JLabel("Packaging Cost (USD):"));
    inputPanel.add(packagingCostField);

    JButton calculateButton = new JButton("Calculate Net Profit");
    calculateButton.addActionListener(e -> calculateNetProfit());

    inputPanel.add(new JLabel());
    inputPanel.add(calculateButton);

    JPanel resultPanel = new JPanel(new GridLayout(8, 2, 10, 10));
    resultPanel.setBorder(BorderFactory.createTitledBorder("Estimated Results"));

    resultPanel.add(new JLabel("Estimated eBay Fee (USD):"));
    resultPanel.add(ebayFeeLabel);

    resultPanel.add(new JLabel("Total Selling Cost (USD):"));
    resultPanel.add(totalSellingCostLabel);

    resultPanel.add(new JLabel("Net Profit (USD):"));
    resultPanel.add(netProfitLabel);

    resultPanel.add(new JLabel("Profit Margin:"));
    resultPanel.add(profitMarginLabel);

    resultPanel.add(new JLabel("Lowest Market Price (USD):"));
    resultPanel.add(lowestMarketPriceLabel);

    resultPanel.add(new JLabel("Highest Market Price (USD):"));
    resultPanel.add(highestMarketPriceLabel);

    resultPanel.add(new JLabel("Average Market Price (USD):"));
    resultPanel.add(averageMarketPriceLabel);

    resultPanel.add(new JLabel("Number of Listings:"));
    resultPanel.add(numberOfListingsLabel);

    JPanel topPanel = new JPanel(new GridLayout(1, 2, 15, 15));
    topPanel.add(inputPanel);
    topPanel.add(resultPanel);

    JTable priceScenarioTable = new JTable(priceScenarioTableModel);
    priceScenarioTable.setFillsViewportHeight(true);

    JScrollPane tableScrollPane = new JScrollPane(priceScenarioTable);

    JPanel comparisonPanel = new JPanel(new BorderLayout());
    comparisonPanel.setBorder(BorderFactory.createTitledBorder("Price Scenario Comparison (USD)"));
    comparisonPanel.add(tableScrollPane, BorderLayout.CENTER);

    JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    mainPanel.add(topPanel, BorderLayout.NORTH);
    mainPanel.add(comparisonPanel, BorderLayout.CENTER);

    add(mainPanel, BorderLayout.CENTER);
  }

  /** Sends the seller's input to the controller. */
  private void calculateNetProfit() {
    try {
      String searchTerm = searchTermField.getText().trim();

      if (searchTerm.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter a product search term.",
            "Invalid Input",
            JOptionPane.ERROR_MESSAGE);
        return;
      }

      double targetSellingPrice = Double.parseDouble(targetSellingPriceField.getText());

      double buyerShippingCharge = Double.parseDouble(buyerShippingChargeField.getText());

      double sellerShippingCost = Double.parseDouble(sellerShippingCostField.getText());

      double packagingCost = Double.parseDouble(packagingCostField.getText());

      if (!Double.isFinite(targetSellingPrice)
          || !Double.isFinite(buyerShippingCharge)
          || !Double.isFinite(sellerShippingCost)
          || !Double.isFinite(packagingCost)) {
        throw new IllegalArgumentException("Costs and prices must be finite numbers.");
      }

      if (targetSellingPrice < 0
          || buyerShippingCharge < 0
          || sellerShippingCost < 0
          || packagingCost < 0) {
        throw new IllegalArgumentException("Costs and prices cannot be negative.");
      }

      controller.execute(
          searchTerm, targetSellingPrice, buyerShippingCharge, sellerShippingCost, packagingCost);

      updateResults();

    } catch (NumberFormatException ex) {
      JOptionPane.showMessageDialog(
          this,
          "Please enter valid numbers for all price and cost fields.",
          "Invalid Input",
          JOptionPane.ERROR_MESSAGE);

    } catch (IllegalArgumentException ex) {
      JOptionPane.showMessageDialog(
          this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);

    } catch (IOException ex) {
      JOptionPane.showMessageDialog(
          this, "Unable to retrieve market data.", "Data Access Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  /** Updates the result labels and price comparison table using the presenter. */
  private void updateResults() {

    ebayFeeLabel.setText(presenter.getEbayFee());
    totalSellingCostLabel.setText(presenter.getTotalSellingCost());
    netProfitLabel.setText(presenter.getNetProfit());
    profitMarginLabel.setText(presenter.getProfitMargin());

    lowestMarketPriceLabel.setText(presenter.getLowestMarketPrice());
    highestMarketPriceLabel.setText(presenter.getHighestMarketPrice());
    averageMarketPriceLabel.setText(presenter.getAverageMarketPrice());
    numberOfListingsLabel.setText(presenter.getNumberOfListings());

    priceScenarioTableModel.setRowCount(0);

    for (String[] scenario : presenter.getPriceScenarios()) {
      priceScenarioTableModel.addRow(scenario);
    }
  }
}
