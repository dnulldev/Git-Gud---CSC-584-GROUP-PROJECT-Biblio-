package model;

import java.io.Serializable;
import java.util.Objects;

public class BookingTimeslot implements Serializable {

    private static final long serialVersionUID = 1L;

    private String bookingID;
    private String timeSlotID;

    public BookingTimeslot() {
    }

    public BookingTimeslot(String bookingID, String timeSlotID) {
        this.bookingID = bookingID;
        this.timeSlotID = timeSlotID;
    }

    public String getBookingID() {
        return bookingID;
    }

    public void setBookingID(String bookingID) {
        this.bookingID = bookingID;
    }

    public String getTimeSlotID() {
        return timeSlotID;
    }

    public void setTimeSlotID(String timeSlotID) {
        this.timeSlotID = timeSlotID;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookingTimeslot)) return false;
        BookingTimeslot that = (BookingTimeslot) o;
        return Objects.equals(bookingID, that.bookingID)
                && Objects.equals(timeSlotID, that.timeSlotID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingID, timeSlotID);
    }

    @Override
    public String toString() {
        return "BookingTimeslot{" +
                "bookingID='" + bookingID + '\'' +
                ", timeSlotID='" + timeSlotID + '\'' +
                '}';
    }
}