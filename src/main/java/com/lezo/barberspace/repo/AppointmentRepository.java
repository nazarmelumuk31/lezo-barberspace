package com.lezo.barberspace.repo;

import com.lezo.barberspace.model.Appointment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class AppointmentRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Appointment> appointmentRowMapper = (rs, rowNum) -> new Appointment(
            rs.getLong("id"),
            rs.getString("client_name"),
            rs.getString("phone"),
            rs.getString("barber_name"),
            rs.getTimestamp("start_time").toLocalDateTime(),
            rs.getLong("service_id"),
            rs.getString("service_name"));

    public AppointmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Appointment> findAll() {
        return jdbcTemplate.query("""
                SELECT a.*, s.name AS service_name
                FROM appointment a JOIN service s ON s.id = a.service_id
                ORDER BY a.start_time""", appointmentRowMapper);
    }

    public Appointment save(Appointment appointment) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO appointment (client_name, phone, barber_name, start_time, service_id) "
                            + "VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, appointment.getClientName());
            ps.setString(2, appointment.getPhone());
            ps.setString(3, appointment.getBarberName());
            ps.setTimestamp(4, Timestamp.valueOf(appointment.getStartTime()));
            ps.setLong(5, appointment.getServiceId());
            return ps;
        }, keyHolder);
        appointment.setId(keyHolder.getKey().longValue());
        return appointment;
    }

    public int countByServiceId(Long serviceId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM appointment WHERE service_id = ?", Integer.class, serviceId);
        return count == null ? 0 : count;
    }
}
