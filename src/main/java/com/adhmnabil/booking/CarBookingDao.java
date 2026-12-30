package com.adhmnabil.booking;

import java.util.List;
import java.util.UUID;

public interface CarBookingDao {
    List<CarBooking> getBookings();

    CarBooking findBookingById(UUID bookingId);

    List<CarBooking> findBookingsByUserId(UUID userId);

    void saveBooking(CarBooking booking);

    void updateBooking(CarBooking booking);

    void deleteBooking(UUID bookingId);
}
