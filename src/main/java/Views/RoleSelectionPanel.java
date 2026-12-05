package Views;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** First screen of the application: asks whether the user is a buyer or a seller. */
public class RoleSelectionPanel extends JPanel {

  /** Creates the screen. Each callback runs when its button is pressed. */
  public RoleSelectionPanel(Runnable onBuyer, Runnable onSeller) {
    super(new GridBagLayout());
    final JLabel question = new JLabel("Are you a buyer or a seller?", SwingConstants.CENTER);
    question.setFont(question.getFont().deriveFont(20f));
    final JButton buyer = new JButton("I'm a buyer");
    final JButton seller = new JButton("I'm a seller");
    buyer.setName("buyerButton");
    seller.setName("sellerButton");
    buyer.addActionListener(event -> onBuyer.run());
    seller.addActionListener(event -> onSeller.run());

    final GridBagConstraints constraints = new GridBagConstraints();
    constraints.insets = new Insets(10, 10, 10, 10);
    constraints.gridwidth = 2;
    constraints.gridy = 0;
    add(question, constraints);
    constraints.gridwidth = 1;
    constraints.gridy = 1;
    constraints.gridx = 0;
    add(buyer, constraints);
    constraints.gridx = 1;
    add(seller, constraints);
  }
}
