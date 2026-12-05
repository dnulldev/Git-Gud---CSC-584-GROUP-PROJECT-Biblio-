package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.BookingTimeslot;
import util.DBConnection;

public class BookingTimeslotDAO {

    public boolean insertBookingTimeslot(BookingTimeslot bt) throws SQLException {
        String sql = "INSERT INTO Booking_Timeslot (BookingID, TimeSlotID) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bt.getBookingID());
            pstmt.setString(2, bt.getTimeSlotID());
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<BookingTimeslot> getAllBookingTimeslots() throws SQLException {
        List<BookingTimeslot> list = new ArrayList<>();
        String sql = "SELECT BookingID, TimeSlotID FROM Booking_Timeslot";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<BookingTimeslot> getTimeslotsByBookingId(String bookingID) throws SQLException {
        List<BookingTimeslot> list = new ArrayList<>();
        String sql = "SELECT BookingID, TimeSlotID FROM Booking_Timeslot WHERE BookingID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookingID);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean deleteBookingTimeslot(String bookingID, String timeSlotID) throws SQLException {
        String sql = "DELETE FROM Booking_Timeslot WHERE BookingID = ? AND TimeSlotID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookingID);
            pstmt.setString(2, timeSlotID);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteByBookingId(String bookingID) throws SQLException {
        String sql = "DELETE FROM Booking_Timeslot WHERE BookingID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookingID);
            return pstmt.executeUpdate() > 0;
        }
    }

    private BookingTimeslot mapRow(ResultSet rs) throws SQLException {
        BookingTimeslot bt = new BookingTimeslot();
        bt.setBookingID(rs.getString("BookingID"));
        bt.setTimeSlotID(rs.getString("TimeSlotID"));
        return bt;
    }
}