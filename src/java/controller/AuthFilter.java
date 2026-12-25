package controller;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;

@WebFilter(urlPatterns = {"/student-book", "/student-cancel", "/staff-dashboard", "/staff-schedule"})
public class AuthFilter implements Filter {
    @Override
    public void init(FilterConfig config) { }

    @Override
    public void destroy() { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        String needed = req.getServletPath().startsWith("/staff-") ? "staff" : "student";
        if (session == null || !needed.equals(session.getAttribute("role"))) {
            res.sendRedirect("login");
            return;
        }
        res.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }
}
