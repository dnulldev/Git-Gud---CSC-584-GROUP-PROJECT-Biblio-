package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Student;
import util.DBConnection;

public class StudentDAO {

    public boolean insertStudent(Student student) throws SQLException {
        String sql = "INSERT INTO Student (StudID, Name, PhoneNum, Email, Password, Course) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getStudID());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getPhoneNum());
            pstmt.setString(4, student.getEmail());
            pstmt.setString(5, student.getPassword());
            pstmt.setString(6, student.getCourse());
            return pstmt.executeUpdate() > 0;
        }
    }

    public Student getStudentById(String studID) throws SQLException {
        String sql = "SELECT StudID, Name, PhoneNum, Email, Password, Course FROM Student WHERE StudID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT StudID, Name, PhoneNum, Email, Password, Course FROM Student";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean updateStudent(Student student) throws SQLException {
        String sql = "UPDATE Student SET Name = ?, PhoneNum = ?, Email = ?, Password = ?, Course = ? WHERE StudID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getPhoneNum());
            pstmt.setString(3, student.getEmail());
            pstmt.setString(4, student.getPassword());
            pstmt.setString(5, student.getCourse());
            pstmt.setString(6, student.getStudID());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteStudent(String studID) throws SQLException {
        String sql = "DELETE FROM Student WHERE StudID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studID);
            return pstmt.executeUpdate() > 0;
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStudID(rs.getString("StudID"));
        student.setName(rs.getString("Name"));
        student.setPhoneNum(rs.getString("PhoneNum"));
        student.setEmail(rs.getString("Email"));
        student.setPassword(rs.getString("Password"));
        student.setCourse(rs.getString("Course"));
        return student;
    }
}