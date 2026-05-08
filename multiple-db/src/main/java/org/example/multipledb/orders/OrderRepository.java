package org.example.multipledb.orders;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbc;

    public OrderRepository(@Qualifier("ordersJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<CustomerOrder> rowMapper = (rs, rn) -> {
        CustomerOrder o = new CustomerOrder();
        o.setId(rs.getLong("id"));
        o.setCustomerId(rs.getLong("customer_id"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setStatus(rs.getString("status"));
        o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return o;
    };

    public List<CustomerOrder> findAll() {
        return jdbc.query("SELECT * FROM orders ORDER BY id", rowMapper);
    }

    public Optional<CustomerOrder> findById(Long id) {
        List<CustomerOrder> result = jdbc.query("SELECT * FROM orders WHERE id = ?", rowMapper, id);
        return result.stream().findFirst();
    }

    public List<CustomerOrder> findByCustomerId(Long customerId) {
        return jdbc.query("SELECT * FROM orders WHERE customer_id = ?", rowMapper, customerId);
    }

    public CustomerOrder save(CustomerOrder order) {
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (customer_id, total_amount, status) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, order.getCustomerId());
            ps.setBigDecimal(2, order.getTotalAmount());
            ps.setString(3, order.getStatus());
            return ps;
        }, keyHolder);
        order.setId(((Number) keyHolder.getKeys().get("id")).longValue());
        return order;
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM orders WHERE id = ?", id);
    }
}
