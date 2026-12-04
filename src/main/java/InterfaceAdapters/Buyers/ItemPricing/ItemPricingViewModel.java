package InterfaceAdapters.Buyers.ItemPricing;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** View model for UC3. Views listen to it and re-render whenever the state is replaced. */
public class ItemPricingViewModel {
  /** Name of the property change fired whenever the state is set. */
  public static final String STATE_PROPERTY = "itemPricing";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private ItemPricingState state = ItemPricingState.empty();

  public ItemPricingState getState() {
    return state;
  }

  /** Replace the state and notify listeners. */
  public void setState(ItemPricingState newState) {
    final ItemPricingState old = this.state;
    this.state = newState;
    support.firePropertyChange(STATE_PROPERTY, old, newState);
  }

  /** Register a listener for state changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
