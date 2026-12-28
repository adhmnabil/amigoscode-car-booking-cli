package com.adhmnabil.booking;

import java.util.UUID;

public interface CarBookingDao {
    CarBooking[] getBookings();

    CarBooking findBookingById(UUID bookingId);

    CarBooking[] findBookingsByUserId(UUID userId);

    void saveBooking(CarBooking booking);

    void updateBooking(CarBooking booking);

    void deleteBooking(UUID bookingId);
}
