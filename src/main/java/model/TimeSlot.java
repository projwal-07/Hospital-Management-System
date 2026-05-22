package model;

import java.time.LocalTime;

public class TimeSlot {
    private final LocalTime start;
    private final LocalTime end;
    private final String status;

    public TimeSlot(LocalTime start, LocalTime end, String status) {
        this.start = start;
        this.end = end;
        this.status = status;
    }

    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public String getStatus() { return status; }
}
