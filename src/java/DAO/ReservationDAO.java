package DAO;

import java.sql.*;
import java.util.*;
import java.util.Date;
import java.text.SimpleDateFormat;
import model.BookingView;
import util.DBConnection;

/** All booking rules live here, so students and staff cannot bypass them. */
public class ReservationDAO {
    public static final int MAX_WEEKLY_HOURS = 6;
    private static final Object LOCK = new Object();

    /** Creates (bookingID == null) or edits a booking. Returns null on success, else the reason. */
    public String save(String bookingID, String studID, String roomID, String date, int startHour, int hours)
            throws SQLException {
        java.sql.Date day;
        try {
            day = java.sql.Date.valueOf(date);
        } catch (IllegalArgumentException e) {
            return "Choose a valid date.";
        }
        if (hours < 1 || hours > 3) return "Duration must be 1 to 3 hours.";
        if (startHour < 8 || startHour + hours > 18) return "Bookings must be between 08:00 and 18:00.";
        Calendar start = Calendar.getInstance();
        start.setTime(day);
        start.set(Calendar.HOUR_OF_DAY, startHour);
        if (!start.getTime().after(new Date())) return "That date and time has already passed.";

        Calendar monday = Calendar.getInstance();
        monday.setTime(day);
        monday.add(Calendar.DATE, -((monday.get(Calendar.DAY_OF_WEEK) + 5) % 7));
        java.sql.Date from = new java.sql.Date(monday.getTimeInMillis());
        monday.add(Calendar.DATE, 6);
        java.sql.Date to = new java.sql.Date(monday.getTimeInMillis());
        String self = bookingID == null ? "" : bookingID;

        synchronized (LOCK) {
            try (Connection c = DBConnection.getConnection()) {
                if (count(c, "SELECT COUNT(*) FROM Room WHERE RoomID = ? AND Status = 'Available'", roomID) == 0)
                    return "This room is not available.";
                for (int h = startHour; h < startHour + hours; h++) {
                    if (count(c, "SELECT COUNT(*) FROM Booking b JOIN Booking_Timeslot bt ON b.BookingID = bt.BookingID "
                            + "WHERE b.RoomID = ? AND b.BookDate = ? AND bt.TimeSlotID = ? AND b.Status = 'Confirmed' "
                            + "AND b.BookingID <> ?", roomID, day, slot(h), self) > 0)
                        return "That room is already booked at " + h + ":00. Choose another time or room.";
                }
                int used = count(c, "SELECT COUNT(*) FROM Booking b JOIN Booking_Timeslot bt ON b.BookingID = bt.BookingID "
                        + "WHERE b.StudID = ? AND b.BookDate BETWEEN ? AND ? AND b.Status = 'Confirmed' "
                        + "AND b.BookingID <> ?", studID, from, to, self);
                if (used + hours > MAX_WEEKLY_HOURS)
                    return "Weekly limit is " + MAX_WEEKLY_HOURS + " hours. " + used + " already used that week.";

                c.setAutoCommit(false);
                try {
                    String id = bookingID;
                    if (id == null) {
                        id = "BK" + System.currentTimeMillis();
                        run(c, "INSERT INTO Booking (BookingID, StudID, RoomID, BookDate, Status) "
                                + "VALUES (?, ?, ?, ?, 'Confirmed')", id, studID, roomID, day);
                    } else {
                        run(c, "UPDATE Booking SET RoomID = ?, BookDate = ? WHERE BookingID = ?", roomID, day, id);
                        run(c, "DELETE FROM Booking_Timeslot WHERE BookingID = ?", id);
                    }
                    for (int h = startHour; h < startHour + hours; h++)
                        run(c, "INSERT INTO Booking_Timeslot (BookingID, TimeSlotID) VALUES (?, ?)", id, slot(h));
                    c.commit();
                } catch (SQLException e) {
                    c.rollback();
                    throw e;
                }
            }
        }
        return null;
    }

    /** studID null lists every booking. */
    public List<BookingView> list(String studID) throws SQLException {
        String sql = "SELECT b.BookingID, b.StudID, b.RoomID, r.RoomName, b.BookDate, b.Status, "
                + "MIN(t.StartTime), MAX(t.EndTime), COUNT(*) FROM Booking b "
                + "JOIN Room r ON r.RoomID = b.RoomID "
                + "JOIN Booking_Timeslot bt ON bt.BookingID = b.BookingID "
                + "JOIN Timeslot t ON t.TimeSlotID = bt.TimeSlotID "
                + (studID == null ? "" : "WHERE b.StudID = ? ")
                + "GROUP BY b.BookingID, b.StudID, b.RoomID, r.RoomName, b.BookDate, b.Status "
                + "ORDER BY b.BookDate DESC, MIN(t.StartTime)";
        List<BookingView> out = new ArrayList<>();
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String now = f.format(new Date());
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (studID != null) p.setString(1, studID);
            try (ResultSet s = p.executeQuery()) {
                while (s.next()) {
                    boolean upcoming = (s.getDate(5) + " " + s.getTime(7)).compareTo(now) > 0;
                    out.add(new BookingView(s.getString(1), s.getString(2), s.getString(3), s.getString(4),
                            s.getDate(5).toString(), s.getString(6), s.getTime(7).toString().substring(0, 5),
                            s.getTime(8).toString().substring(0, 5), s.getInt(9), upcoming));
                }
            }
        }
        return out;
    }

    /** Cancels an upcoming booking. A student can only cancel their own; studID null means staff. */
    public boolean cancel(String bookingID, String studID) throws SQLException {
        for (BookingView b : list(studID)) {
            if (b.getBookingID().equals(bookingID) && b.isUpcoming() && b.getStatus().equals("Confirmed")) {
                try (Connection c = DBConnection.getConnection()) {
                    run(c, "UPDATE Booking SET Status = 'Cancelled' WHERE BookingID = ?", bookingID);
                }
                return true;
            }
        }
        return false;
    }

    public void delete(String bookingID) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            run(c, "DELETE FROM Booking_Timeslot WHERE BookingID = ?", bookingID);
            run(c, "DELETE FROM Booking WHERE BookingID = ?", bookingID);
            c.commit();
        }
    }

    /** Closing a room also cancels its upcoming bookings. Returns how many were cancelled. */
    public int setRoomStatus(String roomID, String status) throws SQLException {
        int cancelled = 0;
        synchronized (LOCK) {
            try (Connection c = DBConnection.getConnection()) {
                run(c, "UPDATE Room SET Status = ? WHERE RoomID = ?", status, roomID);
            }
            if (!status.equals("Available"))
                for (BookingView b : list(null))
                    if (b.getRoomID().equals(roomID) && cancel(b.getBookingID(), null)) cancelled++;
        }
        return cancelled;
    }

    private static String slot(int hour) {
        return String.format("T%02d", hour);
    }

    private static PreparedStatement prepare(Connection c, String sql, Object... args) throws SQLException {
        PreparedStatement p = c.prepareStatement(sql);
        for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
        return p;
    }

    private static int count(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement p = prepare(c, sql, args); ResultSet s = p.executeQuery()) {
            s.next();
            return s.getInt(1);
        }
    }

    private static void run(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement p = prepare(c, sql, args)) {
            p.executeUpdate();
        }
    }
}
