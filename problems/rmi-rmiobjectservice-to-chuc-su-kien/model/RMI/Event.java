package RMI;

import java.io.Serializable;

public class Event implements Serializable {
    private static final long serialVersionUID = 20241131L;
    private String id;
    private String eventName;
    private String eventDate;
    private String eventCode;
    private int expectedAttendance;

    public Event() {}

    public Event(String id, String eventName, String eventDate, int expectedAttendance) {
        this.id = id;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.expectedAttendance = expectedAttendance;
    }

    public String getId() { return id; }
    public String getEventName() { return eventName; }
    public String getEventDate() { return eventDate; }
    public String getEventCode() { return eventCode; }
    public int getExpectedAttendance() { return expectedAttendance; }
    public void setEventCode(String eventCode) { this.eventCode = eventCode; }
}
