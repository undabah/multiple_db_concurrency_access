package org.example.multipledb.inventory;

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
public class ProductRepository {

    private final JdbcTemplate jdbc;

    public ProductRepository(@Qualifier("inventoryJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Product> rowMapper = (rs, rn) -> {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setStock(rs.getInt("stock"));
        p.setCategory(rs.getString("category"));
        return p;
    };

    public List<Product> findAll() {
        return jdbc.query("SELECT * FROM products ORDER BY id", rowMapper);
    }

    public Optional<Product> findById(Long id) {
        List<Product> result = jdbc.query("SELECT * FROM products WHERE id = ?", rowMapper, id);
        return result.stream().findFirst();
    }

    public List<Product> findByCategory(String category) {
        return jdbc.query("SELECT * FROM products WHERE category = ?", rowMapper, category);
    }

    public Product save(Product product) {
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO products (name, price, stock, category) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, product.getName());
            ps.setBigDecimal(2, product.getPrice());
            ps.setInt(3, product.getStock());
            ps.setString(4, product.getCategory());
            return ps;
        }, keyHolder);
        product.setId(((Number) keyHolder.getKeys().get("id")).longValue());
        return product;
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM products WHERE id = ?", id);
    }
}
