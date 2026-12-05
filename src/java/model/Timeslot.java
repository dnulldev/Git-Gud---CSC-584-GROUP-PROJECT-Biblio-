package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Time;
import java.util.Objects;

public class Timeslot implements Serializable {

    private static final long serialVersionUID = 1L;

    private String timeSlotID;
    private Time startTime;
    private Time endTime;
    private BigDecimal durationHours;

    public Timeslot() {
    }

    public Timeslot(String timeSlotID, Time startTime, Time endTime, BigDecimal durationHours) {
        this.timeSlotID = timeSlotID;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationHours = durationHours;
    }

    public String getTimeSlotID() {
        return timeSlotID;
    }

    public void setTimeSlotID(String timeSlotID) {
        this.timeSlotID = timeSlotID;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(BigDecimal durationHours) {
        this.durationHours = durationHours;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Timeslot)) return false;
        Timeslot timeslot = (Timeslot) o;
        return Objects.equals(timeSlotID, timeslot.timeSlotID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timeSlotID);
    }

    @Override
    public String toString() {
        return "Timeslot{" +
                "timeSlotID='" + timeSlotID + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", durationHours=" + durationHours +
                '}';
    }
}