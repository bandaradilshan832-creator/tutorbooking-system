package com.PGN24.tutorbooking.service;

import com.PGN24.tutorbooking.model.Booking;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Objects;

@Service
public class BookingService {
    private static final String BOOKING_FILE = "bookings.txt";
    private final FileService fileService;

    public BookingService() {
        this.fileService = new FileService();
    }

    public Booking createBooking(Booking booking) {

        if (booking.getStudentId() == null || booking.getStudentId().trim().isEmpty() ||
                booking.getTutorId() == null || booking.getTutorId().trim().isEmpty() ||
                booking.getSessionDateTime() == null || booking.getSessionDateTime().trim().isEmpty()) {
            System.err.println("Booking creation failed: Student ID, Tutor ID, and Session DateTime are required.");
            return null;
        }

        if (booking.getBookingId() == null || booking.getBookingId().trim().isEmpty()) {
            booking.setBookingId("booking-" + UUID.randomUUID().toString());
        }
        if (booking.getStatus() == null || booking.getStatus().trim().isEmpty()) {
            booking.setStatus("SCHEDULED");
        }

        fileService.appendToFile(BOOKING_FILE, booking.toString());
        return booking;
    }

    public Optional<Booking> getBookingById(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return Optional.empty();
        }
        return fileService.readFile(BOOKING_FILE).stream()
                .map(Booking::fromString)
                .filter(Objects::nonNull)
                .filter(b -> bookingId.equals(b.getBookingId()))
                .findFirst();
    }

    public List<Booking> getAllBookings() {
        return fileService.readFile(BOOKING_FILE).stream()
                .map(Booking::fromString)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return fileService.readFile(BOOKING_FILE).stream()
                .map(Booking::fromString)
                .filter(Objects::nonNull)
                .filter(b -> studentId.equals(b.getStudentId()))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByTutorId(String tutorId) {
        if (tutorId == null || tutorId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return fileService.readFile(BOOKING_FILE).stream()
                .map(Booking::fromString)
                .filter(Objects::nonNull)
                .filter(b -> tutorId.equals(b.getTutorId()))
                .collect(Collectors.toList());
    }

    public Booking updateBooking(String bookingId, Booking updatedBookingDetails) {
        Optional<Booking> existingBookingOpt = getBookingById(bookingId);
        if (existingBookingOpt.isEmpty()) {
            System.err.println("Update failed: Booking with ID '" + bookingId + "' not found.");
            return null;
        }

        Booking existingBooking = existingBookingOpt.get();
        String oldBookingString = existingBooking.toString();

        if (updatedBookingDetails.getSessionDateTime() != null && !updatedBookingDetails.getSessionDateTime().trim().isEmpty()) {
            existingBooking.setSessionDateTime(updatedBookingDetails.getSessionDateTime());
        }
        if (updatedBookingDetails.getStatus() != null && !updatedBookingDetails.getStatus().trim().isEmpty()) {
            existingBooking.setStatus(updatedBookingDetails.getStatus());
        }
        if (updatedBookingDetails.getSubject() != null) {
            existingBooking.setSubject(updatedBookingDetails.getSubject());
        }

        fileService.updateLineInFile(BOOKING_FILE, oldBookingString, existingBooking.toString());
        return existingBooking;
    }


    public boolean deleteBooking(String bookingId) {
        Optional<Booking> bookingOpt = getBookingById(bookingId);
        if (bookingOpt.isPresent()) {
            fileService.deleteLineFromFile(BOOKING_FILE, bookingOpt.get().toString());
            return true;
        }
        System.err.println("Deletion failed: Booking with ID '" + bookingId + "' not found.");
        return false;
    }

    public Booking cancelBooking(String bookingId) {
        Optional<Booking> existingBookingOpt = getBookingById(bookingId);
        if (existingBookingOpt.isEmpty()) {
            System.err.println("Cancellation failed: Booking with ID '" + bookingId + "' not found.");
            return null;
        }
        Booking bookingToCancel = existingBookingOpt.get();
        String oldBookingString = bookingToCancel.toString();
        bookingToCancel.setStatus("CANCELLED");
        fileService.updateLineInFile(BOOKING_FILE, oldBookingString, bookingToCancel.toString());
        return bookingToCancel;
    }
}
