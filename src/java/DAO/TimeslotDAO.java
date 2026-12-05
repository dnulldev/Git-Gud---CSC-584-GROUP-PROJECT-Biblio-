package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Timeslot;
import util.DBConnection;

public class TimeslotDAO {

    public boolean insertTimeslot(Timeslot timeslot) throws SQLException {
        String sql = "INSERT INTO Timeslot (TimeSlotID, StartTime, EndTime, DurationHours) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, timeslot.getTimeSlotID());
            pstmt.setTime(2, timeslot.getStartTime());
            pstmt.setTime(3, timeslot.getEndTime());
            pstmt.setBigDecimal(4, timeslot.getDurationHours());
            return pstmt.executeUpdate() > 0;
        }
    }

    public Timeslot getTimeslotById(String timeSlotID) throws SQLException {
        String sql = "SELECT TimeSlotID, StartTime, EndTime, DurationHours FROM Timeslot WHERE TimeSlotID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, timeSlotID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Timeslot> getAllTimeslots() throws SQLException {
        List<Timeslot> list = new ArrayList<>();
        String sql = "SELECT TimeSlotID, StartTime, EndTime, DurationHours FROM Timeslot";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean updateTimeslot(Timeslot timeslot) throws SQLException {
        String sql = "UPDATE Timeslot SET StartTime = ?, EndTime = ?, DurationHours = ? WHERE TimeSlotID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setTime(1, timeslot.getStartTime());
            pstmt.setTime(2, timeslot.getEndTime());
            pstmt.setBigDecimal(3, timeslot.getDurationHours());
            pstmt.setString(4, timeslot.getTimeSlotID());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteTimeslot(String timeSlotID) throws SQLException {
        String sql = "DELETE FROM Timeslot WHERE TimeSlotID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, timeSlotID);
            return pstmt.executeUpdate() > 0;
        }
    }

    private Timeslot mapRow(ResultSet rs) throws SQLException {
        Timeslot timeslot = new Timeslot();
        timeslot.setTimeSlotID(rs.getString("TimeSlotID"));
        timeslot.setStartTime(rs.getTime("StartTime"));
        timeslot.setEndTime(rs.getTime("EndTime"));
        timeslot.setDurationHours(rs.getBigDecimal("DurationHours"));
        return timeslot;
    }
}