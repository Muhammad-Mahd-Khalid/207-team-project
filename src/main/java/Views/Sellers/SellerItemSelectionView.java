package Views.Sellers;

import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** View that allows a seller to choose between selling one item or multiple items. */
public class SellerItemSelectionView extends JFrame {

  private final JButton singleItemButton;
  private final JButton multipleItemsButton;

  /**
   * Creates the Seller Item Selection view.
   *
   * @param onSingleItemSelected action when the seller chooses one item
   * @param onMultipleItemsSelected action when the seller chooses multiple items
   */
  public SellerItemSelectionView(Runnable onSingleItemSelected, Runnable onMultipleItemsSelected) {

    setTitle("Seller Dashboard");
    setSize(500, 300);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);

    JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));

    JLabel titleLabel = new JLabel("What would you like to sell?");
    panel.add(titleLabel);

    singleItemButton = new JButton("Sell One Item");
    multipleItemsButton = new JButton("Sell Multiple Items");

    panel.add(singleItemButton);
    panel.add(multipleItemsButton);

    singleItemButton.addActionListener(event -> onSingleItemSelected.run());

    multipleItemsButton.addActionListener(event -> onMultipleItemsSelected.run());

    add(panel);
  }
}
