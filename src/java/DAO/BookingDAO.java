package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Booking;
import util.DBConnection;

public class BookingDAO {

    public boolean insertBooking(Booking booking) throws SQLException {
        String sql = "INSERT INTO Booking (BookingID, StudID, RoomID, BookDate, Status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, booking.getBookingID());
            pstmt.setString(2, booking.getStudID());
            pstmt.setString(3, booking.getRoomID());
            pstmt.setDate(4, booking.getBookDate());
            pstmt.setString(5, booking.getStatus() != null ? booking.getStatus() : "Pending");
            return pstmt.executeUpdate() > 0;
        }
    }

    public Booking getBookingById(String bookingID) throws SQLException {
        String sql = "SELECT BookingID, StudID, RoomID, BookDate, Status FROM Booking WHERE BookingID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookingID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Booking> getAllBookings() throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT BookingID, StudID, RoomID, BookDate, Status FROM Booking";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean updateBooking(Booking booking) throws SQLException {
        String sql = "UPDATE Booking SET StudID = ?, RoomID = ?, BookDate = ?, Status = ? WHERE BookingID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, booking.getStudID());
            pstmt.setString(2, booking.getRoomID());
            pstmt.setDate(3, booking.getBookDate());
            pstmt.setString(4, booking.getStatus());
            pstmt.setString(5, booking.getBookingID());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteBooking(String bookingID) throws SQLException {
        String sql = "DELETE FROM Booking WHERE BookingID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookingID);
            return pstmt.executeUpdate() > 0;
        }
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingID(rs.getString("BookingID"));
        booking.setStudID(rs.getString("StudID"));
        booking.setRoomID(rs.getString("RoomID"));
        booking.setBookDate(rs.getDate("BookDate"));
        booking.setStatus(rs.getString("Status"));
        return booking;
    }
}