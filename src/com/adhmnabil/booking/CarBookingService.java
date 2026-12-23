package com.adhmnabil.booking;

import com.adhmnabil.car.Car;
import com.adhmnabil.car.CarService;
import com.adhmnabil.user.User;
import com.adhmnabil.user.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class CarBookingService {
    private final CarBookingDao carBookingDao;
    private final CarService carService;
    private final UserService userService;

    public CarBookingService(CarBookingDao carBookingDao, CarService carService, UserService userService) {
        this.carBookingDao = carBookingDao;
        this.carService = carService;
        this.userService = userService;
    }

    public UUID bookCar(UUID userId, String regNumber, LocalDate startDate, LocalDate endDate) {
        if (LocalDate.now().isAfter(startDate)) {
            throw new IllegalStateException("Start date cannot be in the past");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalStateException("End date must be after start date");
        }

        User user = userService.getUserById(userId);
        if (user == null) {
            throw new IllegalStateException("No user found with id %s".formatted(userId));
        }

        Car car = carService.getCar(regNumber);
        if (isBooked(car)) {
            throw new IllegalStateException("Car %s is already booked".formatted(regNumber));
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        BigDecimal totalPrice = car.getRentalPricePerDay().multiply(BigDecimal.valueOf(days));

        UUID bookingId = UUID.randomUUID();
        carBookingDao.book(new CarBooking(
                bookingId, user, car, startDate, endDate, totalPrice, BookingStatus.ACTIVE,
                LocalDateTime.now()
        ));
        return bookingId;
    }

    public void cancelBooking(UUID bookingId) {
        CarBooking booking = carBookingDao.findById(bookingId);
        if (booking == null) {
            throw new IllegalStateException("Booking %s not found".formatted(bookingId));
        }
        booking.cancel();
        carBookingDao.update(booking);
    }

    public CarBooking[] getBookings() {
        return carBookingDao.getCarBookings();
    }

    public CarBooking[] getUserBookings(UUID userId) {
        return carBookingDao.findByUserId(userId);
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
}
