package DataAccess;

import Entities.Item;
import UseCases.Buyers.ItemPricing.ItemPricingDataAccessInterface;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Decorator pattern. Implements the same {@link ItemPricingDataAccessInterface} as the object it
 * wraps and adds one behaviour: search results are remembered for a short time, so searching the
 * same term again does not spend another eBay API call.
 */
public class CachingItemPricingDataAccess implements ItemPricingDataAccessInterface {
  /** Default upper bound on remembered search terms. */
  public static final int DEFAULT_MAX_ENTRIES = 50;

  private final ItemPricingDataAccessInterface delegate;
  private final Duration timeToLive;
  private final Clock clock;
  private final int maxEntries;
  private final Map<String, Entry> cache = new ConcurrentHashMap<>();

  /** Wraps the given data access with the system clock and the default size cap. */
  public CachingItemPricingDataAccess(
      ItemPricingDataAccessInterface delegate, Duration timeToLive) {
    this(delegate, timeToLive, Clock.systemUTC(), DEFAULT_MAX_ENTRIES);
  }

  /**
   * Wraps the given data access.
   *
   * @param delegate the data access that does the real work
   * @param timeToLive how long a result stays valid; must be positive
   * @param clock the time source, replaceable so tests need not wait
   * @param maxEntries the most search terms to remember; must be at least 1
   */
  public CachingItemPricingDataAccess(
      ItemPricingDataAccessInterface delegate, Duration timeToLive, Clock clock, int maxEntries) {
    this.delegate = Objects.requireNonNull(delegate, "delegate");
    this.clock = Objects.requireNonNull(clock, "clock");
    if (timeToLive == null || timeToLive.isZero() || timeToLive.isNegative()) {
      throw new IllegalArgumentException("timeToLive must be positive");
    }
    if (maxEntries < 1) {
      throw new IllegalArgumentException("maxEntries must be at least 1");
    }
    this.timeToLive = timeToLive;
    this.maxEntries = maxEntries;
  }

  @Override
  public List<Item> getItemsForSearchTerm(String searchTerm) throws IOException {
    final String key = keyFor(searchTerm);
    final Instant now = clock.instant();
    final Entry cached = cache.get(key);
    if (cached != null && now.isBefore(cached.expires)) {
      return cached.items;
    }

    final List<Item> fresh = delegate.getItemsForSearchTerm(searchTerm);
    if (fresh != null && !fresh.isEmpty()) {
      store(key, Collections.unmodifiableList(new ArrayList<>(fresh)), now);
    }
    return fresh;
  }

  /** Forgets everything remembered so far. */
  public void clear() {
    cache.clear();
  }

  private static String keyFor(String searchTerm) {
    return searchTerm == null
        ? ""
        : searchTerm.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
  }

  private synchronized void store(String key, List<Item> items, Instant now) {
    if (cache.size() >= maxEntries && !cache.containsKey(key)) {
      evictOne(now);
    }
    cache.put(key, new Entry(items, now.plus(timeToLive)));
  }

  private void evictOne(Instant now) {
    cache.values().removeIf(entry -> !now.isBefore(entry.expires));
    if (cache.size() < maxEntries) {
      return;
    }
    String oldestKey = null;
    Instant oldestExpiry = null;
    for (Map.Entry<String, Entry> entry : cache.entrySet()) {
      if (oldestExpiry == null || entry.getValue().expires.isBefore(oldestExpiry)) {
        oldestKey = entry.getKey();
        oldestExpiry = entry.getValue().expires;
      }
    }
    if (oldestKey != null) {
      cache.remove(oldestKey);
    }
  }

  private static final class Entry {
    private final List<Item> items;
    private final Instant expires;

    private Entry(List<Item> items, Instant expires) {
      this.items = items;
      this.expires = expires;
    }
  }
}
