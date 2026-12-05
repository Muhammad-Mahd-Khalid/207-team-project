package DataAccess;

import static org.junit.jupiter.api.Assertions.assertEquals;

import Entities.Item;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Unit tests for filtering comparable items in the API data access object. */
class APIDataAccessObjectComparableItemsTest {

  private Item createItem(String id, String condition, String category) {
    return new Item(id, "Test Item", 100.0, "USD", condition, category, null);
  }

  @Test
  void returnsItemsWithMatchingConditionAndCategory() {
    Item matchingItem = createItem("1", "New", "Electronics");
    Item differentCondition = createItem("2", "Used", "Electronics");
    Item differentCategory = createItem("3", "New", "Books");

    List<Item> searchResults = Arrays.asList(matchingItem, differentCondition, differentCategory);

    List<Item> result =
        APIDataAccessObject.filterComparableItems(searchResults, "New", "Electronics");

    assertEquals(1, result.size());
    assertEquals("1", result.get(0).getItemId());
  }

  @Test
  void matchingIsCaseInsensitive() {
    Item matchingItem = createItem("1", "new", "electronics");

    List<Item> result =
        APIDataAccessObject.filterComparableItems(
            Collections.singletonList(matchingItem), "New", "Electronics");

    assertEquals(1, result.size());
    assertEquals("1", result.get(0).getItemId());
  }

  @Test
  void returnsEmptyListWhenNothingMatches() {
    Item item = createItem("1", "Used", "Books");

    List<Item> result =
        APIDataAccessObject.filterComparableItems(
            Collections.singletonList(item), "New", "Electronics");

    assertEquals(0, result.size());
  }

  @Test
  void skipsNullItemsAndItemsWithNullConditionOrCategory() {
    Item nullCondition = createItem("1", null, "Electronics");
    Item nullCategory = createItem("2", "New", null);
    Item matchingItem = createItem("3", "New", "Electronics");

    List<Item> searchResults = Arrays.asList(null, nullCondition, nullCategory, matchingItem);

    List<Item> result =
        APIDataAccessObject.filterComparableItems(searchResults, "New", "Electronics");

    assertEquals(1, result.size());
    assertEquals("3", result.get(0).getItemId());
  }

  @Test
  void returnsEmptyListWhenSearchResultsAreNull() {
    List<Item> result = APIDataAccessObject.filterComparableItems(null, "New", "Electronics");

    assertEquals(0, result.size());
  }

  @Test
  void returnsEmptyListWhenSearchResultsAreEmpty() {
    List<Item> result =
        APIDataAccessObject.filterComparableItems(Collections.emptyList(), "New", "Electronics");

    assertEquals(0, result.size());
  }
}
