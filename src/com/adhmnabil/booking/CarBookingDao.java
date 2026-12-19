package com.adhmnabil.booking;

public class CarBookingDao {
    private static CarBooking[] carBookings = new CarBooking[10];
    private static int size = 0;

    public CarBooking[] getCarBookings() {
        CarBooking[] result = new CarBooking[size];
        for (int i = 0; i < size; i++) {
            result[i] = carBookings[i];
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
