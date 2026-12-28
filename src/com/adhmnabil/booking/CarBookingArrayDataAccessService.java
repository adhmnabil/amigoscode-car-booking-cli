package com.adhmnabil.booking;

import java.util.UUID;

public class CarBookingArrayDataAccessService implements CarBookingDao {
    private CarBooking[] bookings = new CarBooking[10];
    private int size = 0;

    @Override
    public CarBooking[] getBookings() {
        CarBooking[] result = new CarBooking[size];
        for (int i = 0; i < size; i++) {
            result[i] = bookings[i];
        }
        return result;
    }

    @Override
    public CarBooking findBookingById(UUID bookingId) {
        for (int i = 0; i < size; i++) {
            if (bookings[i].getBookingId().equals(bookingId)) {
                return bookings[i];
            }
        }
        return null;
    }

    @Override
    public CarBooking[] findBookingsByUserId(UUID userId) {
        int count = 0;
        for (int i = 0; i < size; i++) {
            if (bookings[i].getUser().getId().equals(userId)) {
                count++;
            }
        }

        CarBooking[] result = new CarBooking[count];
        int index = 0;
        for (int i = 0; i < size; i++) {
            if (bookings[i].getUser().getId().equals(userId)) {
                result[index++] = bookings[i];
            }
        }
        return result;
    }

    @Override
    public void saveBooking(CarBooking booking) {
        if (size == bookings.length) {
            CarBooking[] bigger = new CarBooking[bookings.length * 2];
            for (int i = 0; i < bookings.length; i++) {
                bigger[i] = bookings[i];
            }
            bookings = bigger;
        }
        bookings[size++] = booking;
    }

    @Override
    public void updateBooking(CarBooking booking) {
        for (int i = 0; i < size; i++) {
            if (bookings[i].getBookingId().equals(booking.getBookingId())) {
                bookings[i] = booking;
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
