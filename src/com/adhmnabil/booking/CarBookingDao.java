package com.adhmnabil.booking;

import java.util.UUID;

public class CarBookingDao {
    private CarBooking[] carBookings = new CarBooking[10];
    private int size = 0;

    public CarBooking[] getCarBookings() {
        CarBooking[] result = new CarBooking[size];
        for (int i = 0; i < size; i++) {
            result[i] = carBookings[i];
        }
        return result;
    }

    public CarBooking findById(UUID bookingId) {
        for (int i = 0; i < size; i++) {
            if (carBookings[i].getBookingId().equals(bookingId)) {
                return carBookings[i];
            }
        }
        return null;
    }

    public CarBooking[] findByUserId(UUID userId) {
        int count = 0;
        for (int i = 0; i < size; i++) {
            if (carBookings[i].getUser().getId().equals(userId)) {
                count++;
            }
        }

        CarBooking[] result = new CarBooking[count];
        int index = 0;
        for (int i = 0; i < size; i++) {
            if (carBookings[i].getUser().getId().equals(userId)) {
                result[index++] = carBookings[i];
            }
        }
        return result;
    }

    public void book(CarBooking carBooking) {
        if (size == carBookings.length) {
            CarBooking[] bigger = new CarBooking[carBookings.length * 2];
            for (int i = 0; i < carBookings.length; i++) {
                bigger[i] = carBookings[i];
            }
            carBookings = bigger;
        }
        carBookings[size++] = carBooking;
    }
}
