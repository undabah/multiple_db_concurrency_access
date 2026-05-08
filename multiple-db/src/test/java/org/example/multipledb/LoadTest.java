package org.example.multipledb;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tek instance:   mvn test -Dgroups=load
 * Çok instance:   mvn test -Dgroups=load -DtargetUrls=http://localhost:8080/api/snapshot,http://localhost:8081/api/snapshot
 *
 * İkinci instance başlatmak için:
 *   java -jar target/multiple-db-0.0.1-SNAPSHOT.jar --server.port=8081
 */
@Tag("load")
class LoadTest {

    private static final List<String> TARGET_URLS = parseUrls(
            System.getProperty("targetUrls", "http://localhost:8080/api/snapshot")
    );
    private static final int CONCURRENCY = 500;

    @Test
    void hundredConcurrentRequests() throws InterruptedException {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        List<Long> latencies = Collections.synchronizedList(new ArrayList<>(CONCURRENCY));
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger failures  = new AtomicInteger();

        // Instance başına istek ve başarı sayacı
        Map<String, AtomicInteger> perInstanceRequests = new ConcurrentHashMap<>();
        Map<String, AtomicInteger> perInstanceSuccess  = new ConcurrentHashMap<>();
        for (String url : TARGET_URLS) {
            perInstanceRequests.put(url, new AtomicInteger());
            perInstanceSuccess.put(url, new AtomicInteger());
        }

        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate   = new CountDownLatch(CONCURRENCY);

        try (ExecutorService vt = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < CONCURRENCY; i++) {
                // Round-robin: istek i → instance (i % instanceSayısı)
                final String url = TARGET_URLS.get(i % TARGET_URLS.size());

                vt.submit(() -> {
                    try {
                        startGate.await();
                        perInstanceRequests.get(url).incrementAndGet();

                        HttpRequest req = HttpRequest.newBuilder()
                                .uri(URI.create(url))
                                .timeout(Duration.ofSeconds(30))
                                .GET()
                                .build();

                        long t0 = System.currentTimeMillis();
                        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                        long elapsed = System.currentTimeMillis() - t0;

                        latencies.add(elapsed);
                        if (resp.statusCode() == 200) {
                            successes.incrementAndGet();
                            perInstanceSuccess.get(url).incrementAndGet();
                        } else {
                            failures.incrementAndGet();
                        }
                    } catch (Exception e) {
                        failures.incrementAndGet();
                        System.err.println("Hata [" + url + "]: " + e.getMessage());
                    } finally {
                        endGate.countDown();
                    }
                });
            }

            long wallStart = System.currentTimeMillis();
            startGate.countDown();
            endGate.await();
            long wallMs = System.currentTimeMillis() - wallStart;

            printReport(latencies, successes.get(), failures.get(), wallMs,
                        perInstanceRequests, perInstanceSuccess);

            assertTrue(failures.get() == 0,
                    failures.get() + " / " + CONCURRENCY + " istek başarısız oldu");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void printReport(List<Long> latencies, int ok, int fail, long wallMs,
                             Map<String, AtomicInteger> perReq,
                             Map<String, AtomicInteger> perOk) {
        List<Long> sorted = new ArrayList<>(latencies);
        Collections.sort(sorted);
        LongSummaryStatistics s = sorted.stream().mapToLong(Long::longValue).summaryStatistics();

        System.out.println();
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║         YÜK TESTİ SONUÇLARI              ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.printf( "║  Instance sayısı : %-21d ║%n", TARGET_URLS.size());
        System.out.printf( "║  Toplam istek    : %-21d ║%n", ok + fail);
        System.out.printf( "║  Başarılı         : %-21d ║%n", ok);
        System.out.printf( "║  Başarısız        : %-21d ║%n", fail);
        System.out.printf( "║  Toplam süre      : %-18d ms ║%n", wallMs);
        System.out.printf( "║  Throughput       : %-17.1f r/s ║%n", (ok + fail) * 1000.0 / wallMs);

        if (TARGET_URLS.size() > 1) {
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║  Instance Dağılımı                        ║");
            for (String url : TARGET_URLS) {
                String port = url.replaceAll(".*:(\\d+)/.*", ":$1");
                int req = perReq.get(url).get();
                int success = perOk.get(url).get();
                System.out.printf("║  %-6s  istek:%-5d başarı:%-10d ║%n", port, req, success);
            }
        }

        System.out.println("╠══════════════════════════════════════════╣");
        System.out.printf( "║  Gecikme Min      : %-18d ms ║%n", s.getMin());
        System.out.printf( "║  Gecikme Ort      : %-18.0f ms ║%n", s.getAverage());
        System.out.printf( "║  p50              : %-18d ms ║%n", percentile(sorted, 50));
        System.out.printf( "║  p95              : %-18d ms ║%n", percentile(sorted, 95));
        System.out.printf( "║  p99              : %-18d ms ║%n", percentile(sorted, 99));
        System.out.printf( "║  Gecikme Max      : %-18d ms ║%n", s.getMax());
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println();
    }

    private long percentile(List<Long> sorted, int p) {
        int idx = (int) Math.ceil(p / 100.0 * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(idx, sorted.size() - 1)));
    }

    private static List<String> parseUrls(String raw) {
        return List.of(raw.split(","));
    }
}
