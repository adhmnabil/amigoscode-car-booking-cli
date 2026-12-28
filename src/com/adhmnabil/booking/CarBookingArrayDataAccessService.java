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
        for (CarBooking booking : bookings) {
            if (booking.getBookingId().equals(bookingId)) {
                return booking;
            }
        }
        return null;
    }

    @Override
    public List<CarBooking> findBookingsByUserId(UUID userId) {
        List<CarBooking> result = new ArrayList<>();
        for (CarBooking booking : bookings) {
            if (booking.getUser().getId().equals(userId)) {
                result.add(booking);
            }
        }
        return result;
    }

    @Override
    public void saveBooking(CarBooking booking) {
        bookings.add(booking);
    }

    @Override
    public void updateBooking(CarBooking booking) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).getBookingId().equals(booking.getBookingId())) {
                bookings.set(i, booking);
                return;
            }
        }
        throw new IllegalStateException("Booking %s not found".formatted(booking.getBookingId()));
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
