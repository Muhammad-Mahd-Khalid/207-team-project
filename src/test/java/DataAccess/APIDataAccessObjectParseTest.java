package DataAccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import Entities.Item;
import java.util.List;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

/**
 * Offline unit test of how the DAO turns an eBay Browse API search response into Item entities.
 * Uses faked JSON to avoid net requests for an offline test run.
 */
class APIDataAccessObjectParseTest {

  // Reuses eBay's documented response from the documentation.
  private static final String SEARCH_JSON =
      "{\"total\":4,\"itemSummaries\":["
          + "{\"itemId\":\"v1|111|0\",\"title\":\"Canon EOS R50 Body\","
          + "\"price\":{\"value\":\"649.99\",\"currency\":\"usd\"},\"condition\":\"New\","
          + "\"categories\":[{\"categoryId\":\"31388\",\"categoryName\":\"Digital Cameras\"}],"
          + "\"seller\":{\"username\":\"camerashop\",\"feedbackPercentage\":\"99.8\"}},"
          + "{\"itemId\":\"v1|222|0\",\"title\":\"Canon EOS R50 Refurb\","
          + "\"price\":{\"value\":\"499.00\",\"currency\":\"USD\"}},"
          + "{\"itemId\":\"v1|333|0\",\"title\":\"Listing with no price\"},"
          + "{\"itemId\":\"v1|444|0\",\"title\":\"Listing with a bad price\","
          + "\"price\":{\"value\":\"abc\",\"currency\":\"USD\"}}"
          + "]}";

  @Test
  void searchResponseIsMappedToItems() {
    List<Item> items = APIDataAccessObject.parseItems(new JSONObject(SEARCH_JSON));

    assertEquals(2, items.size());

    Item full = items.get(0);
    assertEquals("v1|111|0", full.getItemId());
    assertEquals("Canon EOS R50 Body", full.getTitle());
    assertEquals(649.99, full.getPrice(), 0.0001);
    assertEquals("USD", full.getCurrency());
    assertEquals("New", full.getCondition());
    assertEquals("Digital Cameras", full.getCategory());
    assertEquals(99.8, full.getSellerFeedbackPercent(), 0.0001);

    Item sparse = items.get(1);
    assertEquals(499.0, sparse.getPrice(), 0.0001);
    assertEquals("Unknown", sparse.getCondition());
    assertEquals("Uncategorised", sparse.getCategory());
    assertNull(sparse.getSellerFeedbackPercent());
  }

  @Test
  void responseWithoutItemSummariesGivesEmptyList() {
    assertTrue(APIDataAccessObject.parseItems(new JSONObject("{\"total\":0}")).isEmpty());
  }
}
