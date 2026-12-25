package controller;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;
import DAO.StaffDAO;
import DAO.StudentDAO;
import model.Staff;
import model.Student;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String id = req.getParameter("userId");
        String password = req.getParameter("password");
        String role = "staff".equals(req.getParameter("role")) ? "staff" : "student";
        id = id == null ? "" : id.trim();
        try {
            Object user = null;
            if (role.equals("staff")) {
                Staff s = new StaffDAO().getStaffById(id);
                if (s != null && s.getPassword().equals(password)) user = s;
            } else {
                Student s = new StudentDAO().getStudentById(id);
                if (s != null && s.getPassword().equals(password)) user = s;
            }
            if (user == null) {
                req.setAttribute("error", "Wrong ID or password. Check that the correct tab is selected.");
                doGet(req, res);
                return;
            }
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("userId", id);
            session.setAttribute("role", role);
            res.sendRedirect(role.equals("staff") ? "staff-dashboard" : "student-book");
        } catch (SQLException e) {
            throw new ServletException("Database error during login", e);
        }
    }
}
