package controller;

import DAO.ReservationDAO;
import DAO.RoomDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import model.BookingView;

@WebServlet(urlPatterns = {"/student-book", "/student-cancel", "/staff-dashboard", "/staff-schedule"})
public class ReservationServlet extends HttpServlet {
    private final ReservationDAO dao = new ReservationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String page = req.getServletPath().substring(1);
        HttpSession session = req.getSession();
        String studID = page.startsWith("student") ? (String) session.getAttribute("userId") : null;
        try {
            List<BookingView> bookings = dao.list(studID);
            req.setAttribute("bookings", bookings);
            req.setAttribute("ok", session.getAttribute("ok"));
            if (page.equals("student-book")) prepareBooking(req, bookings);
            if (page.equals("staff-dashboard")) prepareDashboard(req, bookings);
            req.setAttribute("bookingsJson", toJson(bookings));
            req.setAttribute("rooms", new RoomDAO().getAllRooms());
            req.setAttribute("today", new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
            req.setAttribute("message", session.getAttribute("message"));
            session.removeAttribute("message");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/" + page + ".jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String page = req.getServletPath().substring(1);
        HttpSession session = req.getSession();
        String userID = (String) session.getAttribute("userId");
        boolean staff = "staff".equals(session.getAttribute("role"));
        String action = String.valueOf(req.getParameter("action"));
        String id = req.getParameter("bookingID");
        String message = "Request not allowed.";
        try {
            if (action.equals("book") && !staff) {
                String error = save(req, null, userID);
                page += "?date=" + clean(req.getParameter("date")) + "&start=" + clean(req.getParameter("start"))
                        + "&hours=" + clean(req.getParameter("hours"));
                message = error == null ? "Booking confirmed." : error;
            } else if (action.equals("cancel") && !staff) {
                message = dao.cancel(id, userID) ? "Booking cancelled." : "That booking cannot be cancelled.";
            } else if (action.equals("edit") && staff) {
                message = "Only upcoming confirmed bookings can be edited.";
                for (BookingView b : dao.list(null)) {
                    if (b.getBookingID().equals(id) && b.isUpcoming() && b.getStatus().equals("Confirmed")) {
                        String error = save(req, id, b.getStudID());
                        message = error == null ? "Booking updated." : error;
                    }
                }
            } else if (action.equals("delete") && staff) {
                dao.delete(id);
                message = "Booking deleted.";
            } else if (action.equals("room") && staff) {
                String status = "Available".equals(req.getParameter("status")) ? "Available" : "Under Maintenance";
                int n = dao.setRoomStatus(req.getParameter("roomID"), status);
                message = "Room updated. " + n + " upcoming booking(s) cancelled.";
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        session.setAttribute("ok", message.matches("(Booking (confirmed|cancelled|updated|deleted)|Room updated).*"));
        session.setAttribute("message", message);
        res.sendRedirect(page);
    }

    /** Totals for the dashboard cards and charts. */
    private void prepareDashboard(HttpServletRequest req, List<BookingView> bookings) throws SQLException {
        Map<String, Integer> perRoom = new LinkedHashMap<>();
        for (model.Room room : new RoomDAO().getAllRooms()) {
            perRoom.put(room.getRoomName(), 0);
        }
        int available = 0;
        for (model.Room room : new RoomDAO().getAllRooms()) {
            if ("Available".equals(room.getStatus())) available++;
        }
        Map<String, Integer> perMonth = new TreeMap<>();
        int confirmed = 0;
        for (BookingView b : bookings) {
            if (!b.getStatus().equals("Confirmed")) continue;
            confirmed++;
            String month = b.getBookDate().substring(0, 7);
            perMonth.put(month, perMonth.containsKey(month) ? perMonth.get(month) + 1 : 1);
            if (perRoom.containsKey(b.getRoomName())) perRoom.put(b.getRoomName(), perRoom.get(b.getRoomName()) + 1);
        }
        req.setAttribute("total", bookings.size());
        req.setAttribute("confirmed", confirmed);
        req.setAttribute("cancelled", bookings.size() - confirmed);
        req.setAttribute("available", available);
        req.setAttribute("percent", bookings.isEmpty() ? 0 : Math.round(confirmed * 100f / bookings.size()));
        req.setAttribute("perRoom", perRoom);
        req.setAttribute("perMonth", perMonth);
        req.setAttribute("roomMax", perRoom.isEmpty() ? 1 : Math.max(1, Collections.max(perRoom.values())));
        req.setAttribute("monthMax", perMonth.isEmpty() ? 1 : Math.max(1, Collections.max(perMonth.values())));
    }

    /** Works out the valid choices, this week's hours and which rooms are taken. */
    private void prepareBooking(HttpServletRequest req, List<BookingView> mine) throws SQLException {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Calendar now = Calendar.getInstance();
        int hourNow = now.get(Calendar.HOUR_OF_DAY);
        Calendar first = (Calendar) now.clone();
        if (hourNow >= 17) first.add(Calendar.DATE, 1);
        String minDate = format.format(first.getTime());

        String date = String.valueOf(req.getParameter("date"));
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}") || date.compareTo(minDate) < 0) date = minDate;
        java.sql.Date day = java.sql.Date.valueOf(date);
        date = day.toString();

        int firstHour = date.equals(format.format(now.getTime())) ? Math.max(8, hourNow + 1) : 8;
        int start = Math.min(17, Math.max(firstHour, number(req.getParameter("start"), firstHour)));
        int maxHours = Math.min(3, 18 - start);
        int hours = Math.min(maxHours, Math.max(1, number(req.getParameter("hours"), 1)));
        String from = String.format("%02d:00", start);
        String to = String.format("%02d:00", start + hours);

        Set<String> taken = new HashSet<>();
        for (BookingView b : dao.list(null)) {
            if (b.getStatus().equals("Confirmed") && b.getBookDate().equals(date)
                    && b.getStartTime().compareTo(to) < 0 && b.getEndTime().compareTo(from) > 0) {
                taken.add(b.getRoomID());
            }
        }

        Calendar monday = Calendar.getInstance();
        monday.setTime(day);
        monday.add(Calendar.DATE, -((monday.get(Calendar.DAY_OF_WEEK) + 5) % 7));
        String weekStart = format.format(monday.getTime());
        monday.add(Calendar.DATE, 6);
        String weekEnd = format.format(monday.getTime());
        int used = 0;
        for (BookingView b : mine) {
            if (b.getStatus().equals("Confirmed") && b.getBookDate().compareTo(weekStart) >= 0
                    && b.getBookDate().compareTo(weekEnd) <= 0) {
                used += b.getHours();
            }
        }

        req.setAttribute("minDate", minDate);
        req.setAttribute("date", date);
        req.setAttribute("firstHour", firstHour);
        req.setAttribute("start", start);
        req.setAttribute("maxHours", maxHours);
        req.setAttribute("hours", hours);
        req.setAttribute("from", from);
        req.setAttribute("to", to);
        req.setAttribute("taken", taken);
        req.setAttribute("used", used);
        req.setAttribute("left", Math.max(0, ReservationDAO.MAX_WEEKLY_HOURS - used));
        req.setAttribute("weekStart", weekStart);
        req.setAttribute("weekEnd", weekEnd);
    }

    private int number(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Keeps only characters that are safe to put back into the address. */
    private String clean(String value) {
        return value == null ? "" : value.replaceAll("[^0-9-]", "");
    }

    private String save(HttpServletRequest req, String id, String studID) throws SQLException {
        try {
            return dao.save(id, studID, req.getParameter("roomID"), String.valueOf(req.getParameter("date")),
                    Integer.parseInt(req.getParameter("start")), Integer.parseInt(req.getParameter("hours")));
        } catch (NumberFormatException e) {
            return "Choose a start time and duration.";
        }
    }

    /** Data for the staff calendar. */
    private String toJson(List<BookingView> bookings) {
        StringBuilder json = new StringBuilder("[");
        for (BookingView b : bookings) {
            if (json.length() > 1) json.append(',');
            json.append("{\"bookId\":").append(quote(b.getBookingID()))
                .append(",\"studId\":").append(quote(b.getStudID()))
                .append(",\"roomId\":").append(quote(b.getRoomID()))
                .append(",\"roomName\":").append(quote(b.getRoomName()))
                .append(",\"bookDate\":").append(quote(b.getBookDate()))
                .append(",\"startTime\":").append(quote(b.getStartTime()))
                .append(",\"endTime\":").append(quote(b.getEndTime()))
                .append(",\"hours\":").append(b.getHours())
                .append(",\"status\":").append(quote(b.getStatus())).append('}');
        }
        return json.append(']').toString();
    }

    private String quote(String s) {
        return '"' + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("<", "\\u003c") + '"';
    }
}