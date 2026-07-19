package com.example.benchmark;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueryPerformanceBenchmarkTest {

  private static final int DATA_SIZE = 2000;
  private static final int WARMUP_ROUNDS = 500;
  private static final int MEASURE_ROUNDS = 5000;

  @Test
  void benchmarkEmbedSqlVsStoredProcedure() {
    JdbcTemplate jdbcTemplate = new JdbcTemplate(createBenchmarkDataSource());
    prepareSchemaAndData(jdbcTemplate, DATA_SIZE);

    jdbcTemplate.execute("CREATE ALIAS IF NOT EXISTS SP_GET_PRICE FOR \"com.example.benchmark.H2BenchmarkProcedures.spGetPrice\"");

    SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate)
        .withFunctionName("SP_GET_PRICE");

    List<String> keys = buildKeys(MEASURE_ROUNDS, DATA_SIZE);

    // Warm up both paths to reduce class-loading/JIT noise in the measured section.
    runEmbedSqlQueries(jdbcTemplate, keys.subList(0, WARMUP_ROUNDS));
    runStoredProcedureQueries(simpleJdbcCall, keys.subList(0, WARMUP_ROUNDS));

    long embedSqlNanos = measureNanos(() -> runEmbedSqlQueries(jdbcTemplate, keys));
    long storedProcedureNanos = measureNanos(() -> runStoredProcedureQueries(simpleJdbcCall, keys));

    System.out.println("[BENCH] embed_sql_ns=" + embedSqlNanos + ", stored_procedure_ns=" + storedProcedureNanos);

    assertTrue(embedSqlNanos > 0);
    assertTrue(storedProcedureNanos > 0);
  }

  @Test
  void benchmarkSpringCacheDefaultVsCaffeine() {
    ConcurrentMapCacheManager defaultCacheManager = new ConcurrentMapCacheManager("foodSearch");

    CaffeineCacheManager caffeineCacheManager = new CaffeineCacheManager("foodSearch");
    caffeineCacheManager.setCaffeine(Caffeine.newBuilder()
        .initialCapacity(128)
        .maximumSize(10_000)
        .expireAfterWrite(Duration.ofMinutes(5)));

    Cache defaultCache = defaultCacheManager.getCache("foodSearch");
    Cache caffeineCache = caffeineCacheManager.getCache("foodSearch");

    if (defaultCache == null || caffeineCache == null) {
      throw new IllegalStateException("Cache init failed");
    }

    CacheRun defaultRun = runCacheQueryBenchmark(defaultCache, MEASURE_ROUNDS);
    CacheRun caffeineRun = runCacheQueryBenchmark(caffeineCache, MEASURE_ROUNDS);

    System.out.println("[BENCH] default_cache_ns=" + defaultRun.durationNanos
        + ", caffeine_cache_ns=" + caffeineRun.durationNanos
        + ", default_loader_calls=" + defaultRun.loaderCalls
        + ", caffeine_loader_calls=" + caffeineRun.loaderCalls);

    assertEquals(1, defaultRun.loaderCalls);
    assertEquals(1, caffeineRun.loaderCalls);
    assertTrue(defaultRun.durationNanos > 0);
    assertTrue(caffeineRun.durationNanos > 0);
  }

  private JdbcDataSource createBenchmarkDataSource() {
    JdbcDataSource ds = new JdbcDataSource();
    ds.setURL("jdbc:h2:mem:bench;MODE=Oracle;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=true");
    ds.setUser("sa");
    ds.setPassword("");
    return ds;
  }

  private void prepareSchemaAndData(JdbcTemplate jdbcTemplate, int size) {
    jdbcTemplate.execute("DROP TABLE IF EXISTS BENCH_FOOD");
    jdbcTemplate.execute("CREATE TABLE BENCH_FOOD (TYPE VARCHAR(64) PRIMARY KEY, NAME VARCHAR(128), PRICE INT)");

    List<Object[]> batchArgs = new ArrayList<>(size);
    for (int i = 0; i < size; i++) {
      batchArgs.add(new Object[]{"TYPE_" + i, "NAME_" + i, i});
    }
    jdbcTemplate.batchUpdate("INSERT INTO BENCH_FOOD(TYPE, NAME, PRICE) VALUES (?, ?, ?)", batchArgs);
  }

  private List<String> buildKeys(int rounds, int dataSize) {
    List<String> keys = new ArrayList<>(rounds);
    for (int i = 0; i < rounds; i++) {
      keys.add("TYPE_" + (i % dataSize));
    }
    return keys;
  }

  private long runEmbedSqlQueries(JdbcTemplate jdbcTemplate, List<String> keys) {
    long checksum = 0;
    for (String key : keys) {
      Integer price = jdbcTemplate.queryForObject(
          "SELECT PRICE FROM BENCH_FOOD WHERE TYPE = ?",
          Integer.class,
          key
      );
      if (price != null) {
        checksum += price;
      }
    }
    return checksum;
  }

  private long runStoredProcedureQueries(SimpleJdbcCall simpleJdbcCall, List<String> keys) {
    long checksum = 0;
    for (String key : keys) {
      Integer price = simpleJdbcCall.executeFunction(Integer.class, key);
      if (price != null) {
        checksum += price;
      }
    }
    return checksum;
  }

  private CacheRun runCacheQueryBenchmark(Cache cache, int rounds) {
    cache.clear();
    AtomicInteger loaderCalls = new AtomicInteger(0);

    // Warm up to reduce first-use overhead in measured section.
    for (int i = 0; i < WARMUP_ROUNDS; i++) {
      cache.get("FOOD_KEY", () -> {
        loaderCalls.incrementAndGet();
        return simulateExpensiveQuery();
      });
    }

    cache.clear();
    loaderCalls.set(0);

    long durationNanos = measureNanos(() -> {
      int checksum = 0;
      for (int i = 0; i < rounds; i++) {
        Integer result = cache.get("FOOD_KEY", () -> {
          loaderCalls.incrementAndGet();
          return simulateExpensiveQuery();
        });
        if (result != null) {
          checksum += result;
        }
      }
      if (checksum == Integer.MIN_VALUE) {
        throw new IllegalStateException("Unreachable guard");
      }
    });

    return new CacheRun(durationNanos, loaderCalls.get());
  }

  private int simulateExpensiveQuery() {
    int result = 0;
    for (int i = 1; i <= 10_000; i++) {
      result += i % 97;
    }
    return result;
  }

  private long measureNanos(Runnable workload) {
    long start = System.nanoTime();
    workload.run();
    return System.nanoTime() - start;
  }

  private static class CacheRun {
    private final long durationNanos;
    private final int loaderCalls;

    private CacheRun(long durationNanos, int loaderCalls) {
      this.durationNanos = durationNanos;
      this.loaderCalls = loaderCalls;
    }
  }
}
