package Views.Buyers.ItemPricing;

import Entities.Item;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingController;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingState;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingState.ListingRow;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingState.PriceRow;
import InterfaceAdapters.Buyers.ItemPricing.ItemPricingViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Swing view for UC3 "Get item pricing data". It only shows what the view model's state says and
 * forwards the search to the controller. The search runs on a worker thread so the window never
 * freezes, and results are drawn on the event dispatch thread.
 */
public class ItemPricingPanel extends JPanel {
  static final String[] PRICE_COLUMNS = {
    "Condition", "Listings", "Lowest", "Median", "Average", "Highest", "Typical range"
  };
  static final String[] LISTING_COLUMNS = {"Title", "Price", "Condition", "Seller", "eBay link"};
  private static final int LINK_COLUMN = 4;
  private static final String HINT = "Enter an item to see its current eBay prices.";

  private final ItemPricingController controller;
  private final JTextField searchField = new JTextField(30);
  private final JButton searchButton = new JButton("Search");
  private final JLabel status = new JLabel(HINT);
  private final DefaultTableModel priceModel = readOnlyModel(PRICE_COLUMNS);
  private final DefaultTableModel listingModel = readOnlyModel(LISTING_COLUMNS);
  private final JTable priceTable = new JTable(priceModel);
  private final JTable listingTable = new JTable(listingModel);
  private final JLabel reliabilityLevel = new JLabel(" ");
  private final JTextArea reliabilityDetail = wrappedText();
  private final JTextArea notes = wrappedText();
  private final List<BiConsumer<Item, String>> selectionListeners = new ArrayList<>();
  private List<ListingRow> shownListings = Collections.emptyList();
  private boolean busy;

  /** Creates the panel and subscribes it to the view model. */
  public ItemPricingPanel(ItemPricingController controller, ItemPricingViewModel viewModel) {
    super(new BorderLayout(8, 8));
    this.controller = controller;
    setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    nameComponents();
    setColumnWidths(priceTable, 130, 70, 100, 100, 100, 100, 220);
    setColumnWidths(listingTable, 380, 110, 110, 160, 240);
    add(buildSearchBar(), BorderLayout.NORTH);
    add(buildResults(), BorderLayout.CENTER);
    add(notes, BorderLayout.SOUTH);

    searchField.addActionListener(event -> search());
    searchButton.addActionListener(event -> search());
    listingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    listingTable
        .getSelectionModel()
        .addListSelectionListener(
            event -> {
              if (!event.getValueIsAdjusting()) {
                notifySelection();
              }
            });
    listingTable.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent event) {
            if (event.getClickCount() == 2) {
              openSelectedListing();
            }
          }
        });
    viewModel.addPropertyChangeListener(
        event -> {
          final ItemPricingState state = (ItemPricingState) event.getNewValue();
          if (SwingUtilities.isEventDispatchThread()) {
            render(state);
          } else {
            SwingUtilities.invokeLater(() -> render(state));
          }
        });
    render(viewModel.getState());
  }

  /**
   * Registers a callback for the listing the user selects. It receives the item and its eBay link,
   * or null and null when the selection is cleared (including when a new search replaces the
   * table). This is the same shape as the wishlist panel's setSelectedItem, so a method reference
   * can connect them.
   */
  public void addListingSelectionListener(BiConsumer<Item, String> listener) {
    selectionListeners.add(listener);
  }

  private JPanel buildSearchBar() {
    final JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
    searchRow.add(new JLabel("Item:"));
    searchRow.add(searchField);
    searchRow.add(searchButton);
    final JPanel bar = new JPanel(new BorderLayout());
    bar.add(searchRow, BorderLayout.NORTH);
    bar.add(status, BorderLayout.SOUTH);
    return bar;
  }

  private JPanel buildResults() {
    priceTable.setPreferredScrollableViewportSize(new Dimension(700, 110));
    reliabilityLevel.setFont(reliabilityLevel.getFont().deriveFont(Font.BOLD));
    final JPanel reliability = new JPanel(new BorderLayout(8, 0));
    reliability.setBorder(BorderFactory.createTitledBorder("How reliably can you receive it?"));
    reliability.add(reliabilityLevel, BorderLayout.WEST);
    reliability.add(reliabilityDetail, BorderLayout.CENTER);

    final JPanel summary = new JPanel(new BorderLayout(0, 8));
    final JScrollPane priceScroll = new JScrollPane(priceTable);
    priceScroll.setBorder(BorderFactory.createTitledBorder("Prices (item price, no shipping)"));
    summary.add(priceScroll, BorderLayout.CENTER);
    summary.add(reliability, BorderLayout.SOUTH);

    final JScrollPane listingScroll = new JScrollPane(listingTable);
    listingScroll.setBorder(
        BorderFactory.createTitledBorder("Listings, cheapest first (double-click to open)"));

    final JPanel results = new JPanel(new BorderLayout(0, 8));
    results.add(summary, BorderLayout.NORTH);
    results.add(listingScroll, BorderLayout.CENTER);
    return results;
  }

  private void nameComponents() {
    searchField.setName("searchField");
    searchButton.setName("searchButton");
    status.setName("status");
    priceTable.setName("priceTable");
    listingTable.setName("listingTable");
    reliabilityLevel.setName("reliabilityLevel");
    reliabilityDetail.setName("reliabilityDetail");
    notes.setName("notes");
  }

  private static void setColumnWidths(JTable table, int... widths) {
    for (int i = 0; i < widths.length; i++) {
      table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }
  }

  private void search() {
    if (busy) {
      return;
    }
    final String term = searchField.getText();
    setBusy(true);
    showStatus("Searching eBay...", false);
    new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        controller.execute(term);
        return null;
      }

      @Override
      protected void done() {
        try {
          get();
        } catch (Exception ex) {
          showStatus("Something went wrong while searching. Please try again.", true);
        }
        setBusy(false);
      }
    }.execute();
  }

  private void render(ItemPricingState state) {
    priceModel.setRowCount(0);
    listingModel.setRowCount(0);
    shownListings = state.getListings();
    reliabilityLevel.setText(" ");
    reliabilityDetail.setText("");
    notes.setText("");

    if (state.hasError()) {
      showStatus(state.getErrorMessage(), true);
      return;
    }
    if (state.getSearchTerm().isEmpty()) {
      showStatus(HINT, false);
      return;
    }
    for (PriceRow row : state.getPriceRows()) {
      priceModel.addRow(
          new Object[] {
            row.getLabel(),
            row.getCount(),
            row.getMin(),
            row.getMedian(),
            row.getMean(),
            row.getMax(),
            row.getTypicalRange().isEmpty() ? "-" : row.getTypicalRange()
          });
    }
    for (ListingRow row : shownListings) {
      listingModel.addRow(
          new Object[] {
            row.getTitle(), row.getPrice(), row.getCondition(), row.getSeller(), row.getUrl()
          });
    }
    reliabilityLevel.setText(state.getReliabilityLevel());
    reliabilityDetail.setText(state.getReliabilityDetail());
    notes.setText(String.join("\n", state.getNotes()));
    showStatus(
        "Showing " + shownListings.size() + " listings for \"" + state.getSearchTerm() + "\".",
        false);
  }

  private void setBusy(boolean isBusy) {
    busy = isBusy;
    searchButton.setEnabled(!isBusy);
    searchField.setEnabled(!isBusy);
  }

  private void showStatus(String text, boolean isError) {
    status.setForeground(isError ? Color.RED : Color.BLACK);
    status.setText(text);
  }

  private ListingRow selectedListing() {
    final int viewRow = listingTable.getSelectedRow();
    if (viewRow < 0) {
      return null;
    }
    final int modelRow = listingTable.convertRowIndexToModel(viewRow);
    return modelRow < shownListings.size() ? shownListings.get(modelRow) : null;
  }

  private void notifySelection() {
    final ListingRow selected = selectedListing();
    final Item item = selected == null ? null : selected.getItem();
    final String url = selected == null ? null : selected.getUrl();
    for (BiConsumer<Item, String> listener : selectionListeners) {
      listener.accept(item, url);
    }
  }

  private void openSelectedListing() {
    final ListingRow selected = selectedListing();
    if (selected == null || selected.getUrl().isEmpty()) {
      showStatus("No eBay link is available for that listing.", true);
      return;
    }
    try {
      if (!Desktop.isDesktopSupported()
          || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
        showStatus("Cannot open a browser here. Link: " + selected.getUrl(), true);
        return;
      }
      Desktop.getDesktop().browse(URI.create(selected.getUrl()));
    } catch (Exception ex) {
      showStatus("Could not open the link: " + selected.getUrl(), true);
    }
  }

  private static DefaultTableModel readOnlyModel(String[] columns) {
    return new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };
  }

  private static JTextArea wrappedText() {
    final JTextArea area = new JTextArea(2, 40);
    area.setEditable(false);
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    area.setOpaque(false);
    return area;
  }
}
