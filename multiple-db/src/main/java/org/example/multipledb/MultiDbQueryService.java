package org.example.multipledb;

import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

/**
 * Her DB'yi bağımsız thread'de çeker.
 * Virtual thread kullanılır: JDBC gibi blocking I/O için idealdir,
 * platform thread'leri tüketmez.
 * Her DB'nin kendi HikariCP pool'u var — bağlantı çakışması olmaz.
 */
@Service
public class MultiDbQueryService {

    // ── Her DB için ayrı JdbcTemplate (ayrı connection pool) ─────────────────
    private final JdbcTemplate usersJdbc;
    private final JdbcTemplate ordersJdbc;
    private final JdbcTemplate inventoryJdbc;
    private final JdbcTemplate reportingJdbc;
    private final JdbcTemplate auditJdbc;

    // Virtual thread executor — her task için yeni bir sanal thread açar,
    // platform thread'leri tükenmez, JDBC block süresi boyunca park edilir.
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public MultiDbQueryService(
            @Qualifier("usersJdbcTemplate")     JdbcTemplate usersJdbc,
            @Qualifier("ordersJdbcTemplate")    JdbcTemplate ordersJdbc,
            @Qualifier("inventoryJdbcTemplate") JdbcTemplate inventoryJdbc,
            @Qualifier("reportingJdbcTemplate") JdbcTemplate reportingJdbc,
            @Qualifier("auditJdbcTemplate")     JdbcTemplate auditJdbc) {
        this.usersJdbc     = usersJdbc;
        this.ordersJdbc    = ordersJdbc;
        this.inventoryJdbc = inventoryJdbc;
        this.reportingJdbc = reportingJdbc;
        this.auditJdbc     = auditJdbc;
    }

    // ── Sonuç tipleri ─────────────────────────────────────────────────────────

    /**
     * Tüm DB'lerin snapshot'ı. Bir DB'ye ulaşılamazsa o alan boş liste döner,
     * diğerleri etkilenmez.
     */
    public record MultiDbSnapshot(
            DbResult users,
            DbResult orders,
            DbResult products,
            DbResult reports,
            DbResult auditLogs
    ) {}

    /**
     * Tek bir DB'nin sorgu sonucu.
     * ok=true  → data dolu, error null
     * ok=false → data boş, error mesajı dolu
     */
    public record DbResult(String db, boolean ok, List<Map<String, Object>> data, String error) {

        static DbResult success(String db, List<Map<String, Object>> data) {
            return new DbResult(db, true, data, null);
        }

        static DbResult failure(String db, Throwable t) {
            return new DbResult(db, false, List.of(), t.getMessage());
        }
    }

    // ── Ana metod: 5 DB paralel, hata izole ──────────────────────────────────

    /**
     * Tüm DB'leri aynı anda sorgular.
     * Bir DB down olsa dahi diğerlerinin sonuçları döner.
     */
    public MultiDbSnapshot queryAll() {
        CompletableFuture<DbResult> usersFuture =
                queryAsync("users_db",     () -> usersJdbc.queryForList("SELECT * FROM users ORDER BY id"));

        CompletableFuture<DbResult> ordersFuture =
                queryAsync("orders_db",    () -> ordersJdbc.queryForList("SELECT * FROM orders ORDER BY id"));

        CompletableFuture<DbResult> inventoryFuture =
                queryAsync("inventory_db", () -> inventoryJdbc.queryForList("SELECT * FROM products ORDER BY id"));

        CompletableFuture<DbResult> reportingFuture =
                queryAsync("reporting_db", () -> reportingJdbc.queryForList("SELECT * FROM reports ORDER BY id"));

        CompletableFuture<DbResult> auditFuture =
                queryAsync("audit_db",     () -> auditJdbc.queryForList("SELECT * FROM audit_logs ORDER BY performed_at DESC"));

        // Hepsini bekle — herhangi birinin exception'ı diğerlerini durdurmaz
        CompletableFuture.allOf(usersFuture, ordersFuture, inventoryFuture, reportingFuture, auditFuture).join();

        return new MultiDbSnapshot(
                usersFuture.join(),
                ordersFuture.join(),
                inventoryFuture.join(),
                reportingFuture.join(),
                auditFuture.join()
        );
    }

    // ── Tek DB sorguları ──────────────────────────────────────────────────────

    public DbResult queryUsers(String sql, Object... args) {
        return runSafe("users_db", () -> usersJdbc.queryForList(sql, args));
    }

    public DbResult queryOrders(String sql, Object... args) {
        return runSafe("orders_db", () -> ordersJdbc.queryForList(sql, args));
    }

    public DbResult queryInventory(String sql, Object... args) {
        return runSafe("inventory_db", () -> inventoryJdbc.queryForList(sql, args));
    }

    public DbResult queryReporting(String sql, Object... args) {
        return runSafe("reporting_db", () -> reportingJdbc.queryForList(sql, args));
    }

    public DbResult queryAudit(String sql, Object... args) {
        return runSafe("audit_db", () -> auditJdbc.queryForList(sql, args));
    }

    // ── Yardımcı metodlar ─────────────────────────────────────────────────────

    /**
     * Virtual thread üzerinde çalıştırır, exception'ı yakalayıp DbResult.failure'a çevirir.
     * CompletableFuture hiçbir zaman exceptionally tamamlanmaz — join() güvenlidir.
     */
    private CompletableFuture<DbResult> queryAsync(String dbName,
                                                    Supplier<List<Map<String, Object>>> query) {
        return CompletableFuture
                .supplyAsync(() -> runSafe(dbName, query), executor);
    }

    private DbResult runSafe(String dbName, Supplier<List<Map<String, Object>>> query) {
        try {
            return DbResult.success(dbName, query.get());
        } catch (Exception e) {
            return DbResult.failure(dbName, e);
        }
    }

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }
}
