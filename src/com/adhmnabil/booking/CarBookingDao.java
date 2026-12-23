package com.adhmnabil.booking;

import java.util.UUID;

public interface CarBookingDao {
    CarBooking[] getCarBookings();

    CarBooking findById(UUID bookingId);

    CarBooking[] findByUserId(UUID userId);

    void book(CarBooking carBooking);

    void update(CarBooking carBooking);
}
