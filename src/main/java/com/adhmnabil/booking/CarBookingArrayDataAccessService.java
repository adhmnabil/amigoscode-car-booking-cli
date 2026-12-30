package com.adhmnabil.booking;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CarBookingArrayDataAccessService implements CarBookingDao {
    private final List<CarBooking> bookings = new ArrayList<>();

    @Override
    public List<CarBooking> getBookings() {
        return new ArrayList<>(bookings);
    }

    @Override
    public CarBooking findBookingById(UUID bookingId) {
        return bookings.stream()
                .filter(booking -> booking.getBookingId().equals(bookingId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<CarBooking> findBookingsByUserId(UUID userId) {
        return bookings.stream()
                .filter(booking -> booking.getUser().getId().equals(userId))
                .toList();
    }

    @Override
    public void saveBooking(CarBooking booking) {
        bookings.add(booking);
    }

    @Override
    public void updateBooking(CarBooking booking) {
        if (bookings.stream().noneMatch(existing -> existing.getBookingId().equals(booking.getBookingId()))) {
            throw new IllegalStateException("Booking %s not found".formatted(booking.getBookingId()));
        }
        bookings.replaceAll(existing -> existing.getBookingId().equals(booking.getBookingId()) ? booking : existing);
    }

    @Override
    public void deleteBooking(UUID bookingId) {
        CarBooking booking = findBookingById(bookingId);
        if (booking == null) {
            throw new IllegalStateException("Booking %s not found".formatted(bookingId));
        }
        updateBooking(booking.cancelled());
    }
}
