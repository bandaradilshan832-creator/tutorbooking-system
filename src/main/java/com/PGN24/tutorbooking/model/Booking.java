package com.PGN24.tutorbooking.model;


import java.util.Objects;

public class Booking {

    private String bookingId;
    private String studentId;
    private String tutorId;
    private String sessionDateTime;
    private String status;
    private String subject;

    public Booking() {
    }

    public Booking(String bookingId, String studentId, String tutorId, String sessionDateTime, String status, String subject) {
        this.bookingId = bookingId;
        this.studentId = studentId;
        this.tutorId = tutorId;
        this.sessionDateTime = sessionDateTime;
        this.status = status;
        this.subject = subject;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getTutorId() {
        return tutorId;
    }

    public void setTutorId(String tutorId) {
        this.tutorId = tutorId;
    }

    public String getSessionDateTime() {
        return sessionDateTime;
    }

    public void setSessionDateTime(String sessionDateTime) {
        this.sessionDateTime = sessionDateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    @Override
    public String toString() {
        return String.join(",",
                Objects.toString(bookingId, ""),
                Objects.toString(studentId, ""),
                Objects.toString(tutorId, ""),
                Objects.toString(sessionDateTime, ""),
                Objects.toString(status, ""),
                Objects.toString(subject, "")
        );
    }

    public static Booking fromString(String csvLine) {
        if (csvLine == null || csvLine.isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);
        if (parts.length == 6) {
            return new Booking(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
        }
        System.err.println("Invalid booking CSV line: " + csvLine + " (Expected 6 parts, got " + parts.length + ")");
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Booking booking = (Booking) o;
        return Objects.equals(bookingId, booking.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId);
    }
}
