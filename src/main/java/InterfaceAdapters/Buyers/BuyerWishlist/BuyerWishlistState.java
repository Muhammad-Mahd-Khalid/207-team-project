package InterfaceAdapters.Buyers.BuyerWishlist;

import Entities.WishlistEntry;
import java.util.List;

/** Snapshot of the wishlist displayed in the buyer view. */
public final class BuyerWishlistState {
  private final List<WishlistEntry> items;
  private final String message;
  private final boolean success;

  BuyerWishlistState(List<WishlistEntry> items, String message, boolean success) {
    this.items = List.copyOf(items);
    this.message = message;
    this.success = success;
  }

  public List<WishlistEntry> getItems() {
    return items;
  }

  public String getMessage() {
    return message;
  }

  public boolean isSuccess() {
    return success;
  }
}
