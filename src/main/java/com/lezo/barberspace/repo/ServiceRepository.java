package com.lezo.barberspace.repo;

import com.lezo.barberspace.model.ServiceItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ServiceRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ServiceItem> serviceRowMapper = (rs, rowNum) -> new ServiceItem(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getString("description"),
            rs.getInt("duration_min"),
            rs.getBigDecimal("price"),
            rs.getDouble("rating"),
            rs.getString("image_url"));

    public ServiceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ServiceItem> findAll() {
        return jdbcTemplate.query("SELECT * FROM service ORDER BY id", serviceRowMapper);
    }

    public Optional<ServiceItem> findById(Long id) {
        return jdbcTemplate.query("SELECT * FROM service WHERE id = ?", serviceRowMapper, id)
                .stream()
                .findFirst();
    }

    public ServiceItem save(ServiceItem item) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO service (name, category, description, duration_min, price, rating, image_url) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getDescription());
            ps.setInt(4, item.getDurationMin());
            ps.setBigDecimal(5, item.getPrice());
            ps.setObject(6, item.getRating());
            ps.setString(7, item.getImageUrl());
            return ps;
        }, keyHolder);
        item.setId(keyHolder.getKey().longValue());
        return item;
    }

    public int update(Long id, ServiceItem item) {
        return jdbcTemplate.update(
                "UPDATE service SET name = ?, category = ?, description = ?, duration_min = ?, price = ?, "
                        + "rating = ?, image_url = ? WHERE id = ?",
                item.getName(), item.getCategory(), item.getDescription(), item.getDurationMin(),
                item.getPrice(), item.getRating(), item.getImageUrl(), id);
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM service WHERE id = ?", id);
    }
}
