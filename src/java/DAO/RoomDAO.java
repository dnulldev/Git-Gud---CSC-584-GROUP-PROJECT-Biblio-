package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Room;
import util.DBConnection;

public class RoomDAO {

    public boolean insertRoom(Room room) throws SQLException {
        String sql = "INSERT INTO Room (RoomID, StaffID, RoomName, Capacity, RoomType, Status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, room.getRoomID());
            pstmt.setString(2, room.getStaffID());
            pstmt.setString(3, room.getRoomName());
            pstmt.setInt(4, room.getCapacity());
            pstmt.setString(5, room.getRoomType());
            pstmt.setString(6, room.getStatus() != null ? room.getStatus() : "Available");
            return pstmt.executeUpdate() > 0;
        }
    }

    public Room getRoomById(String roomID) throws SQLException {
        String sql = "SELECT RoomID, StaffID, RoomName, Capacity, RoomType, Status FROM Room WHERE RoomID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Room> getAllRooms() throws SQLException {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT RoomID, StaffID, RoomName, Capacity, RoomType, Status FROM Room";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean updateRoom(Room room) throws SQLException {
        String sql = "UPDATE Room SET StaffID = ?, RoomName = ?, Capacity = ?, RoomType = ?, Status = ? WHERE RoomID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, room.getStaffID());
            pstmt.setString(2, room.getRoomName());
            pstmt.setInt(3, room.getCapacity());
            pstmt.setString(4, room.getRoomType());
            pstmt.setString(5, room.getStatus());
            pstmt.setString(6, room.getRoomID());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteRoom(String roomID) throws SQLException {
        String sql = "DELETE FROM Room WHERE RoomID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomID);
            return pstmt.executeUpdate() > 0;
        }
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setRoomID(rs.getString("RoomID"));
        room.setStaffID(rs.getString("StaffID"));
        room.setRoomName(rs.getString("RoomName"));
        room.setCapacity(rs.getInt("Capacity"));
        room.setRoomType(rs.getString("RoomType"));
        room.setStatus(rs.getString("Status"));
        return room;
    }
}