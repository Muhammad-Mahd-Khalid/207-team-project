package Program;

import InterfaceAdapters.SellerItemSelectionController;
import Views.Sellers.SellerItemSelectionView;
import javax.swing.SwingUtilities;

/** Application entry point. */
public class Main {

  /** Starts the application. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          SellerItemSelectionController controller = new SellerItemSelectionController();

          SellerItemSelectionView view = new SellerItemSelectionView(controller);

          view.setVisible(true);
        });
  }

  private Main() {}
}
