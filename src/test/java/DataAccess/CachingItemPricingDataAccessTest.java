package DataAccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import Entities.Item;
import UseCases.Buyers.ItemPricing.ItemPricingDataAccessInterface;
import UseCases.Buyers.ItemPricing.ItemPricingInputData;
import UseCases.Buyers.ItemPricing.ItemPricingInteractor;
import UseCases.Buyers.ItemPricing.ItemPricingOutputBoundary;
import UseCases.Buyers.ItemPricing.ItemPricingOutputData;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** Tests for the caching decorator, using a counting fake as the wrapped data access. */
class CachingItemPricingDataAccessTest {
  private static final Duration TTL = Duration.ofMinutes(5);

  /** A clock the test can move forward. */
  private static final class MutableClock extends Clock {
    private Instant now = Instant.parse("2026-12-01T12:00:00Z");

    void advance(Duration amount) {
      now = now.plus(amount);
    }

    @Override
    public ZoneId getZone() {
      return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
      return this;
    }

    @Override
    public Instant instant() {
      return now;
    }
  }

  /** Counts calls and returns whatever the test sets up. */
  private static final class CountingDataAccess implements ItemPricingDataAccessInterface {
    private final AtomicInteger calls = new AtomicInteger();
    private final List<String> terms = new ArrayList<>();
    private List<Item> result = items(3);
    private IOException failure;

    @Override
    public List<Item> getItemsForSearchTerm(String searchTerm) throws IOException {
      calls.incrementAndGet();
      synchronized (terms) {
        terms.add(searchTerm);
      }
      if (failure != null) {
        throw failure;
      }
      return result;
    }
  }

  private static List<Item> items(int count) {
    final List<Item> items = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      items.add(new Item("id" + i, "Camera " + i, 100 + i, "USD", "Used", "Cameras", 99.0));
    }
    return items;
  }

  private static CachingItemPricingDataAccess cacheOver(
      CountingDataAccess fake, MutableClock clock, int maxEntries) {
    return new CachingItemPricingDataAccess(fake, TTL, clock, maxEntries);
  }

  @Test
  void repeatSearchWithinTimeToLiveHitsDelegateOnce() throws Exception {
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, new MutableClock(), 10);

    final List<Item> first = cache.getItemsForSearchTerm("camera");
    final List<Item> second = cache.getItemsForSearchTerm("camera");

    assertEquals(1, fake.calls.get());
    assertEquals(3, first.size());
    assertEquals(first, second);
  }

  @Test
  void spellingVariantsShareOneEntry() throws Exception {
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, new MutableClock(), 10);

    cache.getItemsForSearchTerm("canon rebel");
    cache.getItemsForSearchTerm("  Canon   REBEL ");

    assertEquals(1, fake.calls.get());
  }

  @Test
  void differentTermsAreCachedSeparately() throws Exception {
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, new MutableClock(), 10);

    cache.getItemsForSearchTerm("camera");
    cache.getItemsForSearchTerm("lens");
    cache.getItemsForSearchTerm("camera");
    cache.getItemsForSearchTerm("lens");

    assertEquals(2, fake.calls.get());
  }

  @Test
  void expiredEntryIsFetchedAgain() throws Exception {
    final MutableClock clock = new MutableClock();
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, clock, 10);

    cache.getItemsForSearchTerm("camera");
    clock.advance(TTL.minusSeconds(1));
    cache.getItemsForSearchTerm("camera");
    assertEquals(1, fake.calls.get());

    clock.advance(Duration.ofSeconds(1));
    cache.getItemsForSearchTerm("camera");
    assertEquals(2, fake.calls.get());
  }

  @Test
  void failuresAreNotCachedAndErrorsPropagate() throws Exception {
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, new MutableClock(), 10);

    fake.failure = new IOException("offline");
    assertThrows(IOException.class, () -> cache.getItemsForSearchTerm("camera"));

    fake.failure = null;
    assertEquals(3, cache.getItemsForSearchTerm("camera").size());
    assertEquals(2, fake.calls.get());
  }

  @Test
  void emptyAndNullResultsAreNotCached() throws Exception {
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, new MutableClock(), 10);

    fake.result = new ArrayList<>();
    assertTrue(cache.getItemsForSearchTerm("nothing").isEmpty());
    assertTrue(cache.getItemsForSearchTerm("nothing").isEmpty());
    assertEquals(2, fake.calls.get());

    fake.result = null;
    assertNull(cache.getItemsForSearchTerm("nothing"));
    assertEquals(3, fake.calls.get());
  }

  @Test
  void cachedListCannotBeModifiedByCallers() throws Exception {
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, new MutableClock(), 10);

    cache.getItemsForSearchTerm("camera");
    final List<Item> hit = cache.getItemsForSearchTerm("camera");
    assertThrows(UnsupportedOperationException.class, () -> hit.add(items(1).get(0)));

    fake.result.clear();
    assertEquals(3, cache.getItemsForSearchTerm("camera").size());
  }

  @Test
  void fullCacheDropsTheEntryClosestToExpiry() throws Exception {
    final MutableClock clock = new MutableClock();
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, clock, 2);

    cache.getItemsForSearchTerm("a");
    clock.advance(Duration.ofSeconds(10));
    cache.getItemsForSearchTerm("b");
    clock.advance(Duration.ofSeconds(10));
    cache.getItemsForSearchTerm("c");
    assertEquals(3, fake.calls.get());

    cache.getItemsForSearchTerm("b");
    cache.getItemsForSearchTerm("c");
    assertEquals(3, fake.calls.get());
    cache.getItemsForSearchTerm("a");
    assertEquals(4, fake.calls.get());
  }

  @Test
  void clearForgetsEverything() throws Exception {
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, new MutableClock(), 10);

    cache.getItemsForSearchTerm("camera");
    cache.clear();
    cache.getItemsForSearchTerm("camera");

    assertEquals(2, fake.calls.get());
  }

  @Test
  void blankTermIsPassedThroughUntouched() throws Exception {
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, new MutableClock(), 10);

    cache.getItemsForSearchTerm("  ");
    assertEquals(Arrays.asList("  "), fake.terms);
  }

  @Test
  void invalidConstructionIsRejected() {
    final CountingDataAccess fake = new CountingDataAccess();
    assertThrows(NullPointerException.class, () -> new CachingItemPricingDataAccess(null, TTL));
    assertThrows(
        IllegalArgumentException.class,
        () -> new CachingItemPricingDataAccess(fake, Duration.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> new CachingItemPricingDataAccess(fake, Duration.ofSeconds(-1)));
    assertThrows(
        IllegalArgumentException.class,
        () -> new CachingItemPricingDataAccess(fake, TTL, Clock.systemUTC(), 0));
  }

  @Test
  void concurrentSearchesAllSucceed() throws Exception {
    final CountingDataAccess fake = new CountingDataAccess();
    final CachingItemPricingDataAccess cache = cacheOver(fake, new MutableClock(), 10);
    final int threads = 8;
    final AtomicInteger sizes = new AtomicInteger();
    final List<Thread> workers = new ArrayList<>();
    for (int i = 0; i < threads; i++) {
      final Thread worker =
          new Thread(
              () -> {
                try {
                  sizes.addAndGet(cache.getItemsForSearchTerm("camera").size());
                } catch (IOException e) {
                  sizes.addAndGet(-1000);
                }
              });
      workers.add(worker);
      worker.start();
    }
    for (Thread worker : workers) {
      worker.join();
    }
    assertEquals(threads * 3, sizes.get());
    assertTrue(fake.calls.get() >= 1 && fake.calls.get() <= threads);
  }

  /** The use case runs unchanged on top of the decorator: the second search never reaches eBay. */
  @Test
  void interactorWorksUnchangedOverTheDecorator() {
    final CountingDataAccess fake = new CountingDataAccess();
    fake.result = items(6);
    final List<ItemPricingOutputData> successes = new ArrayList<>();
    final List<String> failures = new ArrayList<>();
    final ItemPricingOutputBoundary presenter =
        new ItemPricingOutputBoundary() {
          @Override
          public void prepareSuccessView(ItemPricingOutputData outputData) {
            successes.add(outputData);
          }

          @Override
          public void prepareFailView(String errorMessage) {
            failures.add(errorMessage);
          }
        };
    final ItemPricingInteractor interactor =
        new ItemPricingInteractor(cacheOver(fake, new MutableClock(), 10), presenter);

    interactor.execute(new ItemPricingInputData("camera"));
    interactor.execute(new ItemPricingInputData("Camera "));

    assertEquals(1, fake.calls.get());
    assertEquals(2, successes.size());
    assertTrue(failures.isEmpty());
    assertEquals(
        successes.get(0).getPriceStatistics().getMedian(),
        successes.get(1).getPriceStatistics().getMedian());
    assertEquals(successes.get(0).getItems().size(), successes.get(1).getItems().size());
  }
}
