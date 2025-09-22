package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class DateOption implements Serializable {
    private static final long serialVersionUID = -2202532877961407572L; // for serialization compatibility
    private final LocalDate startDate;
    private final LocalTime startTime; // optional
    private final LocalDate endDate;
    private final LocalTime endTime; // optional
    private final boolean dateOnly;


    // Konstruktor für „nur Tag“
    public DateOption(LocalDate start) {
        this.startDate = start;
        this.startTime = null;
        this.endDate = null;
        this.endTime = null;
        this.dateOnly = true;
    }

    // Konstruktor für Start-/End-Zeit
    public DateOption(LocalDate startDate, LocalTime startTime) {
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = null;
        this.endTime = null;
        this.dateOnly = false;
    }

    // Konstruktor für Start-/End-Zeit mit Datum
    public DateOption(LocalDate startDate, LocalTime startTime, LocalTime endTime) {
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = startDate;
        this.endTime = endTime;
        this.dateOnly = false;
    }
    // Konstruktor für Start-/End-Zeit mit Datum
    public DateOption(LocalDate startDate, LocalTime startTime, LocalDate endDate, LocalTime endTime) {
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = endDate;
        this.endTime = endTime;
        this.dateOnly = false;
    }

    public boolean isDateOnly() {
        return dateOnly;
    }
    public LocalDate getStartDate() {
        return startDate;
    }
    public LocalTime getStartTime() {
        return startTime;
    }
    public LocalDate getEndDate() {
        return endDate;
    }
    public LocalTime getEndTime() {
        return endTime;
    }
    public LocalDateTime getStartDateTime() {
        return startTime != null ? LocalDateTime.of(startDate, startTime) : LocalDateTime.of(startDate, LocalTime.MIDNIGHT);
    }
    public LocalDateTime getEndDateTime() {
        if (endDate != null) {
            return endTime != null ? LocalDateTime.of(endDate, endTime) : LocalDateTime.of(endDate, LocalTime.MIDNIGHT);
        } else {
            return null; // Kein Enddatum gesetzt
        }
    }

    @Override
    public String toString() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        String start = startDate.format(dateFormatter);
        String startTimeStr = startTime != null ? startTime.format(timeFormatter) : "";

        if (dateOnly) {
            return start;
        } else {
            String end = endDate != null && endDate != startDate ? endDate.format(dateFormatter) : "";
            String endTimeStr = endTime != null ? endTime.format(timeFormatter) : "";
            String split = end.isEmpty() && endTimeStr.isEmpty() ? "" : " - ";
            return String.format("%s %s %s %s %s", start, startTimeStr,split, end, endTimeStr);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DateOption)) return false;
        DateOption that = (DateOption) o;
        return dateOnly == that.dateOnly &&
                Objects.equals(startDate, that.startDate) &&
                Objects.equals(startTime, that.startTime) &&
                Objects.equals(endDate, that.endDate) &&
                Objects.equals(endTime, that.endTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startDate, startTime, endDate, endTime, dateOnly);
    }


}