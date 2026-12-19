package com.adhmnabil.booking;

import com.adhmnabil.car.Car;
import com.adhmnabil.car.CarService;
import com.adhmnabil.user.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class CarBookingService {
    private final CarBookingDao carBookingDao = new CarBookingDao();
    private final CarService carService = new CarService();

    public UUID bookCar(User user, String regNumber, LocalDate startDate, LocalDate endDate) {
        if (!endDate.isAfter(startDate)) {
            throw new IllegalStateException("End date must be after start date");
        }

        Car car = carService.getCar(regNumber);
        if (isBooked(car)) {
            throw new IllegalStateException("Car %s is already booked".formatted(regNumber));
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        BigDecimal totalPrice = car.getRentalPricePerDay().multiply(BigDecimal.valueOf(days));

        UUID bookingId = UUID.randomUUID();
        carBookingDao.book(new CarBooking(
                bookingId, user, car, startDate, endDate, totalPrice, BookingStatus.ACTIVE
        ));
        return bookingId;
    }

    public void cancelBooking(UUID bookingId) {
        for (CarBooking booking : carBookingDao.getCarBookings()) {
            if (booking.getBookingId().equals(bookingId)) {
                if (booking.getStatus() == BookingStatus.CANCELLED) {
                    throw new IllegalStateException("Booking %s is already cancelled".formatted(bookingId));
                }
                booking.setStatus(BookingStatus.CANCELLED);
                return;
            }
        }
        throw new IllegalStateException("Booking %s not found".formatted(bookingId));
    }

    public CarBooking[] getBookings() {
        return carBookingDao.getCarBookings();
    }

    public Car[] getUserBookedCars(UUID userId) {
        CarBooking[] bookings = carBookingDao.getCarBookings();
        int count = 0;
        for (CarBooking booking : bookings) {
            if (isActiveBookingForUser(booking, userId)) {
                count++;
            }
        }

        Car[] userCars = new Car[count];
        int index = 0;
        for (CarBooking booking : bookings) {
            if (isActiveBookingForUser(booking, userId)) {
                userCars[index++] = booking.getCar();
            }
        }
        return userCars;
    }

    public Car[] getAvailableCars() {
        return filterAvailable(carService.getAllCars());
    }

    public Car[] getAvailableElectricCars() {
        return filterAvailable(carService.getAllElectricCars());
    }

    private Car[] filterAvailable(Car[] cars) {
        int count = 0;
        for (Car car : cars) {
            if (!isBooked(car)) {
                count++;
            }
        }

        Car[] available = new Car[count];
        int index = 0;
        for (Car car : cars) {
            if (!isBooked(car)) {
                available[index++] = car;
            }
        }
        return available;
    }

    private boolean isBooked(Car car) {
        for (CarBooking booking : carBookingDao.getCarBookings()) {
            if (booking.getStatus() == BookingStatus.ACTIVE && booking.getCar().equals(car)) {
                return true;
            }
        }
        return false;
    }

    private boolean isActiveBookingForUser(CarBooking booking, UUID userId) {
        return booking.getStatus() == BookingStatus.ACTIVE
                && booking.getUser().getId().equals(userId);
    }
}
