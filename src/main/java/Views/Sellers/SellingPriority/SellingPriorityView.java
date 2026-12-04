package Views.Sellers.SellingPriority;

import InterfaceAdapters.Sellers.SellingPriority.SellingPriorityController;
import InterfaceAdapters.Sellers.SellingPriority.SellingPriorityPresenter;
import InterfaceAdapters.Sellers.SellingPriority.SellingPriorityViewModel;
import UseCases.Sellers.SellingPriority.SellingPriorityItemInputData;
import Views.Sellers.EstimateNetProfit.EstimateNetProfitFactory;
import Views.Sellers.EstimateNetProfit.EstimateNetProfitView;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * View for the Seller Selling Priority use case.
 *
 * <p>Allows the seller to search for products, enter selling information, and view the recommended
 * selling priority of multiple items.
 */
public class SellingPriorityView extends JFrame {

  private final SellingPriorityController controller;
  private final SellingPriorityPresenter presenter;

  private final JTextField searchField;
  private final JTextField idealPriceField;
  private final JTextField preparationTimeField;

  private final JTable searchResultsTable;
  private final JTable addedItemsTable;
  private final JTable resultTable;

  private final DefaultTableModel searchResultsTableModel;
  private final DefaultTableModel addedItemsTableModel;
  private final DefaultTableModel resultTableModel;

  private final List<SellingPriorityItemInputData> pendingItems;

  private final CardLayout cardLayout;
  private final JPanel cardPanel;

  /*
   * State Pattern:
   * The current page is represented by a State object.
   * Each page state controls its own display and next action.
   */
  private PageState currentPageState;

  /**
   * Creates the Selling Priority view.
   *
   * @param controller the controller for the Selling Priority use case
   * @param presenter the presenter for the Selling Priority use case
   */
  public SellingPriorityView(
      SellingPriorityController controller, SellingPriorityPresenter presenter) {

    this.controller = controller;
    this.presenter = presenter;
    this.pendingItems = new ArrayList<SellingPriorityItemInputData>();

    setTitle("Sell Multiple Items - Selling Priority");
    setSize(1000, 700);
    setMinimumSize(new Dimension(760, 560));
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setLocationRelativeTo(null);

    searchField = new JTextField();
    searchField.setPreferredSize(new Dimension(300, 28));

    idealPriceField = new JTextField();
    preparationTimeField = new JTextField();

    searchResultsTableModel =
        new DefaultTableModel(
            new Object[][] {}, new Object[] {"Item Name", "Condition", "Category"}) {
          @Override
          public boolean isCellEditable(int row, int column) {
            return false;
          }
        };

    addedItemsTableModel =
        new DefaultTableModel(
            new Object[][] {},
            new Object[] {
              "Item Name", "Condition", "Category", "Ideal Price (USD)", "Preparation Time (min)"
            }) {
          @Override
          public boolean isCellEditable(int row, int column) {
            return false;
          }
        };

    resultTableModel =
        new DefaultTableModel(
            new Object[][] {},
            new Object[] {
              "Rank", "Item Name", "Market Score", "Preparation Score", "Total Score"
            }) {
          @Override
          public boolean isCellEditable(int row, int column) {
            return false;
          }
        };

    searchResultsTable = new JTable(searchResultsTableModel);
    searchResultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    searchResultsTable.setPreferredScrollableViewportSize(new Dimension(700, 120));

    addedItemsTable = new JTable(addedItemsTableModel);
    addedItemsTable.setPreferredScrollableViewportSize(new Dimension(700, 100));

    resultTable = new JTable(resultTableModel);
    resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    cardLayout = new CardLayout();
    cardPanel = new JPanel(cardLayout);

    cardPanel.add(createInputPage(), "INPUT");
    cardPanel.add(createResultsPage(), "RESULTS");
    cardPanel.add(createNetProfitPage(), "NET_PROFIT");

    add(cardPanel);

    // Start the application on the input page.
    changeState(new InputPageState());

    setVisible(true);
  }

  /**
   * Changes the current page state and displays the corresponding page.
   *
   * @param nextState the state to activate
   */
  private void changeState(PageState nextState) {
    currentPageState = nextState;
    currentPageState.showPage();
  }

  /**
   * Creates the first page where the seller searches for and adds items.
   *
   * @return the input page
   */
  private JPanel createInputPage() {

    // ---------------- Search section ----------------

    JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
    searchPanel.setBorder(BorderFactory.createTitledBorder("1. Search for an eBay Item"));
    searchPanel.setMinimumSize(new Dimension(500, 180));

    JButton searchButton = new JButton("Search");
    searchButton.setPreferredSize(new Dimension(100, 28));

    JPanel searchInputPanel = new JPanel(new BorderLayout(10, 10));

    searchInputPanel.add(new JLabel("Product name or keyword:"), BorderLayout.WEST);

    searchInputPanel.add(searchField, BorderLayout.CENTER);
    searchInputPanel.add(searchButton, BorderLayout.EAST);

    searchPanel.add(searchInputPanel, BorderLayout.NORTH);
    searchPanel.add(new JScrollPane(searchResultsTable), BorderLayout.CENTER);

    // ---------------- Selling information section ----------------

    JPanel itemInformationPanel = new JPanel(new GridLayout(2, 2, 10, 10));

    itemInformationPanel.setBorder(
        BorderFactory.createTitledBorder("2. Enter Your Selling Information"));

    itemInformationPanel.add(new JLabel("Ideal selling price (USD):"));
    itemInformationPanel.add(idealPriceField);

    itemInformationPanel.add(new JLabel("Preparation time (minutes):"));
    itemInformationPanel.add(preparationTimeField);

    JButton addItemButton = new JButton("Add Selected Item");

    JPanel selectionPanel = new JPanel(new BorderLayout(10, 10));
    selectionPanel.add(itemInformationPanel, BorderLayout.CENTER);
    selectionPanel.add(addItemButton, BorderLayout.SOUTH);

    // ---------------- Upper section ----------------

    JPanel upperPanel = new JPanel(new BorderLayout(10, 10));

    upperPanel.add(searchPanel, BorderLayout.CENTER);
    upperPanel.add(selectionPanel, BorderLayout.SOUTH);

    upperPanel.setMinimumSize(new Dimension(500, 300));

    // ---------------- Added items section ----------------

    JPanel addedItemsPanel = new JPanel(new BorderLayout(10, 10));

    addedItemsPanel.setBorder(
        BorderFactory.createTitledBorder("3. Items Added to Your Selling List"));

    addedItemsPanel.add(new JScrollPane(addedItemsTable), BorderLayout.CENTER);

    JButton confirmButton = new JButton("Confirm Items");

    JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

    bottomPanel.add(addedItemsPanel, BorderLayout.CENTER);
    bottomPanel.add(confirmButton, BorderLayout.SOUTH);

    bottomPanel.setMinimumSize(new Dimension(500, 170));

    // ---------------- Responsive layout ----------------

    /*
     * JSplitPane allows the seller to adjust the space occupied by
     * the upper input section and the lower added-items section.
     *
     * This prevents the empty added-items table from taking up
     * almost all the available space and squeezing the search area.
     */
    JSplitPane inputSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, upperPanel, bottomPanel);

    inputSplitPane.setResizeWeight(0.55);
    inputSplitPane.setContinuousLayout(true);
    inputSplitPane.setOneTouchExpandable(true);
    inputSplitPane.setDividerLocation(0.55);

    JPanel inputPage = new JPanel(new BorderLayout(10, 10));

    inputPage.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    inputPage.add(inputSplitPane, BorderLayout.CENTER);

    // ---------------- Button actions ----------------

    searchButton.addActionListener(event -> searchItems());

    addItemButton.addActionListener(event -> addSelectedItem());

    confirmButton.addActionListener(event -> currentPageState.continueToNext());

    return inputPage;
  }

  /**
   * Creates the second page displaying the selling priority results.
   *
   * @return the results page
   */
  private JPanel createResultsPage() {

    JPanel resultsPage = new JPanel(new BorderLayout(10, 10));

    resultsPage.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    JLabel titleLabel = new JLabel("Your Selling Priority Results");

    titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

    JLabel explanationLabel =
        new JLabel(
            "<html>"
                + "The items are ranked according to their selling priority. "
                + "A higher total score means the item is recommended "
                + "for sale earlier."
                + "</html>");

    JPanel headingPanel = new JPanel(new BorderLayout(10, 10));

    headingPanel.add(titleLabel, BorderLayout.NORTH);
    headingPanel.add(explanationLabel, BorderLayout.CENTER);

    resultsPage.add(headingPanel, BorderLayout.NORTH);

    resultsPage.add(new JScrollPane(resultTable), BorderLayout.CENTER);

    JButton continueButton = new JButton("Continue");

    JPanel buttonPanel = new JPanel();
    buttonPanel.add(continueButton);

    resultsPage.add(buttonPanel, BorderLayout.SOUTH);

    // The current State decides what Continue means.
    continueButton.addActionListener(event -> currentPageState.continueToNext());

    return resultsPage;
  }

  /**
   * Creates the third page asking whether the seller wants to view net profit.
   *
   * @return the net profit choice page
   */
  private JPanel createNetProfitPage() {

    JPanel choicePage = new JPanel(new BorderLayout(10, 10));

    choicePage.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    JLabel questionLabel =
        new JLabel(
            "<html><h2>Would you like to view the net profit "
                + "for one specific item?</h2></html>");

    choicePage.add(questionLabel, BorderLayout.CENTER);

    JButton yesButton = new JButton("Yes");
    JButton noButton = new JButton("No, Finish");

    JPanel buttonPanel = new JPanel();

    buttonPanel.add(yesButton);
    buttonPanel.add(noButton);

    choicePage.add(buttonPanel, BorderLayout.SOUTH);

    yesButton.addActionListener(
        event -> {
          try {
            EstimateNetProfitView netProfitView = EstimateNetProfitFactory.createView();

            netProfitView.setVisible(true);

          } catch (IOException exception) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to open Estimate Net Profit: " + exception.getMessage(),
                "Initialization Error",
                JOptionPane.ERROR_MESSAGE);
          }
        });

    noButton.addActionListener(event -> currentPageState.continueToNext());

    return choicePage;
  }

  /** Searches for items using the keyword entered by the seller. */
  private void searchItems() {

    String searchTerm = searchField.getText().trim();

    if (searchTerm.isEmpty()) {

      JOptionPane.showMessageDialog(
          this,
          "Please enter a product name or keyword.",
          "Missing Search Term",
          JOptionPane.WARNING_MESSAGE);

      return;
    }

    try {

      controller.searchItems(searchTerm);

      SellingPriorityViewModel viewModel = presenter.getViewModel();

      if (viewModel.hasError()) {

        JOptionPane.showMessageDialog(
            this, viewModel.getErrorMessage(), "Search Error", JOptionPane.ERROR_MESSAGE);

        return;
      }

      updateSearchResultsTable(viewModel);

      if (viewModel.getSearchResultRows().isEmpty()) {

        JOptionPane.showMessageDialog(
            this,
            "No matching items were found.",
            "Search Results",
            JOptionPane.INFORMATION_MESSAGE);
      }

    } catch (RuntimeException exception) {

      JOptionPane.showMessageDialog(
          this,
          "Unable to search for items: " + exception.getMessage(),
          "Search Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  /**
   * Updates the search results table using the presenter's ViewModel.
   *
   * @param viewModel the current Selling Priority ViewModel
   */
  private void updateSearchResultsTable(SellingPriorityViewModel viewModel) {

    searchResultsTableModel.setRowCount(0);

    List<String[]> rows = viewModel.getSearchResultRows();

    for (String[] row : rows) {
      searchResultsTableModel.addRow(row);
    }

    searchResultsTable.clearSelection();
  }

  /** Adds the selected search result to the seller's item list. */
  private void addSelectedItem() {

    int selectedRow = searchResultsTable.getSelectedRow();

    if (selectedRow == -1) {

      JOptionPane.showMessageDialog(
          this,
          "Please select an item from the search results first.",
          "No Item Selected",
          JOptionPane.WARNING_MESSAGE);

      return;
    }

    String idealPriceText = idealPriceField.getText().trim();

    String preparationTimeText = preparationTimeField.getText().trim();

    BigDecimal idealPrice;
    int preparationTime;

    try {

      idealPrice = new BigDecimal(idealPriceText);

      if (idealPrice.compareTo(BigDecimal.ZERO) <= 0) {

        JOptionPane.showMessageDialog(
            this,
            "Ideal selling price must be greater than zero.",
            "Invalid Price",
            JOptionPane.WARNING_MESSAGE);

        return;
      }

    } catch (NumberFormatException exception) {

      JOptionPane.showMessageDialog(
          this,
          "Please enter a valid ideal selling price.",
          "Invalid Price",
          JOptionPane.WARNING_MESSAGE);

      return;
    }

    try {

      preparationTime = Integer.parseInt(preparationTimeText);

      if (preparationTime < 0) {

        JOptionPane.showMessageDialog(
            this,
            "Preparation time cannot be negative.",
            "Invalid Preparation Time",
            JOptionPane.WARNING_MESSAGE);

        return;
      }

    } catch (NumberFormatException exception) {

      JOptionPane.showMessageDialog(
          this,
          "Please enter a valid whole number for preparation time.",
          "Invalid Preparation Time",
          JOptionPane.WARNING_MESSAGE);

      return;
    }

    SellingPriorityViewModel viewModel = presenter.getViewModel();

    List<String[]> searchRows = viewModel.getSearchResultRows();

    if (selectedRow >= searchRows.size()) {

      JOptionPane.showMessageDialog(
          this,
          "The selected search result is no longer available. " + "Please search again.",
          "Selection Error",
          JOptionPane.ERROR_MESSAGE);

      return;
    }

    String[] selectedItem = searchRows.get(selectedRow);

    String itemName = selectedItem[0];
    String condition = selectedItem[1];
    String category = selectedItem[2];

    SellingPriorityItemInputData itemInputData =
        new SellingPriorityItemInputData(
            itemName, condition, category, idealPrice, preparationTime);

    pendingItems.add(itemInputData);

    addedItemsTableModel.addRow(
        new Object[] {itemName, condition, category, idealPrice.toPlainString(), preparationTime});

    idealPriceField.setText("");
    preparationTimeField.setText("");

    JOptionPane.showMessageDialog(
        this, "Item added to your selling list.", "Item Added", JOptionPane.INFORMATION_MESSAGE);
  }

  /** Sends all added items to the Selling Priority controller. */
  private void confirmItems() {

    if (pendingItems.isEmpty()) {

      JOptionPane.showMessageDialog(
          this,
          "Please add at least one item before confirming.",
          "No Items Added",
          JOptionPane.WARNING_MESSAGE);

      return;
    }

    try {

      controller.execute(pendingItems);

      SellingPriorityViewModel viewModel = presenter.getViewModel();

      if (viewModel.hasError()) {

        JOptionPane.showMessageDialog(
            this, viewModel.getErrorMessage(), "Selling Priority Error", JOptionPane.ERROR_MESSAGE);

        return;
      }

      updateResultsTable(viewModel);

      // Move to the Results State after successful calculation.
      changeState(new ResultsPageState());

    } catch (RuntimeException exception) {

      JOptionPane.showMessageDialog(
          this,
          "Unable to calculate selling priority: " + exception.getMessage(),
          "Selling Priority Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  /**
   * Updates the results table using the presenter's ViewModel.
   *
   * @param viewModel the current Selling Priority ViewModel
   */
  private void updateResultsTable(SellingPriorityViewModel viewModel) {

    resultTableModel.setRowCount(0);

    List<String[]> rows = viewModel.getItemRows();

    for (String[] row : rows) {
      resultTableModel.addRow(row);
    }
  }

  // ============================================================
  // State Pattern
  // ============================================================

  /** Defines the behavior shared by the different pages. */
  private interface PageState {

    /** Displays the page represented by this state. */
    void showPage();

    /** Performs the action associated with continuing from this page. */
    void continueToNext();
  }

  /** State for searching and entering seller information. */
  private class InputPageState implements PageState {

    @Override
    public void showPage() {
      cardLayout.show(cardPanel, "INPUT");
    }

    @Override
    public void continueToNext() {

      // Confirm the seller's items before moving to the results page.
      confirmItems();
    }
  }

  /** State for displaying the ranked selling priority results. */
  private class ResultsPageState implements PageState {

    @Override
    public void showPage() {
      cardLayout.show(cardPanel, "RESULTS");
    }

    @Override
    public void continueToNext() {

      // Move to the final page.
      changeState(new NetProfitPageState());
    }
  }

  /** State for asking whether the seller wants to view net profit. */
  private class NetProfitPageState implements PageState {

    @Override
    public void showPage() {
      cardLayout.show(cardPanel, "NET_PROFIT");
    }

    @Override
    public void continueToNext() {

      // Finish the current workflow.
      dispose();
    }
  }
}
