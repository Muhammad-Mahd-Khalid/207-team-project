package Views.Sellers;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** View that allows a seller to choose between selling one item or multiple items. */
public class SellerItemSelectionView extends JPanel {

  private final JButton singleItemButton;
  private final JButton multipleItemsButton;

  /**
   * Creates the Seller Item Selection view.
   *
   * @param onSingleItemSelected action when the seller chooses one item
   * @param onMultipleItemsSelected action when the seller chooses multiple items
   */
  public SellerItemSelectionView(
      Runnable onSingleItemSelected, Runnable onMultipleItemsSelected, Runnable onSwitchRole) {

    super(new GridLayout(0, 1, 10, 10));

    setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

    final JLabel titleLabel = new JLabel("What would you like to sell?", SwingConstants.CENTER);

    singleItemButton = new JButton("Sell One Item");
    multipleItemsButton = new JButton("Sell Multiple Items");

    JButton switchRoleButton = new JButton("Switch role");
    switchRoleButton.setName("switchRoleButton");

    add(titleLabel);
    add(singleItemButton);
    add(multipleItemsButton);
    add(switchRoleButton);

    singleItemButton.addActionListener(event -> onSingleItemSelected.run());

    multipleItemsButton.addActionListener(event -> onMultipleItemsSelected.run());

    switchRoleButton.addActionListener(event -> onSwitchRole.run());
  }
}
