package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Staff;
import util.DBConnection;

public class StaffDAO {

    public boolean insertStaff(Staff staff) throws SQLException {
        String sql = "INSERT INTO Staff (StaffID, Name, PhoneNum, Email, Password, Role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, staff.getStaffID());
            pstmt.setString(2, staff.getName());
            pstmt.setString(3, staff.getPhoneNum());
            pstmt.setString(4, staff.getEmail());
            pstmt.setString(5, staff.getPassword());
            pstmt.setString(6, staff.getRole());
            return pstmt.executeUpdate() > 0;
        }
    }

    public Staff getStaffById(String staffID) throws SQLException {
        String sql = "SELECT StaffID, Name, PhoneNum, Email, Password, Role FROM Staff WHERE StaffID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, staffID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Staff> getAllStaff() throws SQLException {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT StaffID, Name, PhoneNum, Email, Password, Role FROM Staff";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean updateStaff(Staff staff) throws SQLException {
        String sql = "UPDATE Staff SET Name = ?, PhoneNum = ?, Email = ?, Password = ?, Role = ? WHERE StaffID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, staff.getName());
            pstmt.setString(2, staff.getPhoneNum());
            pstmt.setString(3, staff.getEmail());
            pstmt.setString(4, staff.getPassword());
            pstmt.setString(5, staff.getRole());
            pstmt.setString(6, staff.getStaffID());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteStaff(String staffID) throws SQLException {
        String sql = "DELETE FROM Staff WHERE StaffID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, staffID);
            return pstmt.executeUpdate() > 0;
        }
    }

    private Staff mapRow(ResultSet rs) throws SQLException {
        Staff staff = new Staff();
        staff.setStaffID(rs.getString("StaffID"));
        staff.setName(rs.getString("Name"));
        staff.setPhoneNum(rs.getString("PhoneNum"));
        staff.setEmail(rs.getString("Email"));
        staff.setPassword(rs.getString("Password"));
        staff.setRole(rs.getString("Role"));
        return staff;
    }
}