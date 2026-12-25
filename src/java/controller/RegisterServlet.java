package controller;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;
import DAO.StudentDAO;
import model.Student;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Student s = new Student(value(req, "studId"), value(req, "name"), value(req, "phone"),
                value(req, "email"), value(req, "password"), value(req, "course"));
        try {
            StudentDAO dao = new StudentDAO();
            String error = null;
            if (!s.getStudID().matches("\\d{8,12}")) error = "Student ID must be 8 to 12 digits.";
            else if (s.getName().isEmpty() || s.getName().length() > 100) error = "Enter your full name (up to 100 characters).";
            else if (s.getCourse().isEmpty() || s.getCourse().length() > 100) error = "Enter your course.";
            else if (!s.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") || s.getEmail().length() > 100) error = "Enter a valid email address.";
            else if (!s.getPhoneNum().matches("01\\d-?\\d{7,8}")) error = "Enter a phone number such as 012-3456789.";
            else if (s.getPassword().length() < 6 || s.getPassword().length() > 100) error = "Password must be at least 6 characters.";
            else if (dao.getStudentById(s.getStudID()) != null) error = "This Student ID is already registered.";

            if (error != null) {
                req.setAttribute("error", error);
                doGet(req, res);
                return;
            }
            dao.insertStudent(s);
            res.sendRedirect("login?registered=1");
        } catch (SQLException e) {
            throw new ServletException("Database error during registration", e);
        }
    }

    private String value(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
