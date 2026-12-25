package model;

import java.io.Serializable;

/** A booking joined with its room and timeslots, for display. */
public class BookingView implements Serializable {
    private String bookingID;
    private String studID;
    private String roomID;
    private String roomName;
    private String bookDate;
    private String status;
    private String startTime;
    private String endTime;
    private int hours;
    private boolean upcoming;

    public BookingView() { }

    public BookingView(String bookingID, String studID, String roomID, String roomName, String bookDate, String status, String startTime, String endTime, int hours, boolean upcoming) {
        this.bookingID = bookingID;
        this.studID = studID;
        this.roomID = roomID;
        this.roomName = roomName;
        this.bookDate = bookDate;
        this.status = status;
        this.startTime = startTime;
        this.endTime = endTime;
        this.hours = hours;
        this.upcoming = upcoming;
    }

    public String getBookingID() { return bookingID; }
    public String getStudID() { return studID; }
    public String getRoomID() { return roomID; }
    public String getRoomName() { return roomName; }
    public String getBookDate() { return bookDate; }
    public String getStatus() { return status; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public int getHours() { return hours; }
    public boolean isUpcoming() { return upcoming; }
}
