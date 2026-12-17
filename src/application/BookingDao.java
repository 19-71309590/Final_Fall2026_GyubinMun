package application;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDao {
    public void insert(Booking b) throws SQLException {
        String sql = "INSERT INTO service_booking (customer_id, customer_name, phone_number, "
                + "vehicle_registration, vehicle_model, service_type, appointment_date, appointment_time) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.customerId());
            ps.setString(2, b.name());
            ps.setString(3, b.phone());
            ps.setString(4, b.plate());
            ps.setString(5, b.model());
            ps.setString(6, b.service());
            ps.setDate(7, Date.valueOf(b.date()));
            ps.setString(8, b.time());
            if (ps.executeUpdate() != 1) throw new SQLException("Unexpected row count");
        }
    }

    public List<Booking> findAll() throws SQLException {
        List<Booking> rows = new ArrayList<>();
        String sql = "SELECT * FROM service_booking ORDER BY booking_id DESC";
        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Booking(rs.getInt("booking_id"), rs.getString("customer_id"),
                    rs.getString("customer_name"), rs.getString("phone_number"),
                    rs.getString("vehicle_registration"), rs.getString("vehicle_model"),
                    rs.getString("service_type"), rs.getDate("appointment_date").toLocalDate(),
                    rs.getString("appointment_time")));
            }
        }
        return rows;
    }
}
