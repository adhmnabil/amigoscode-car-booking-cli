package com.adhmnabil.booking;

import com.adhmnabil.car.Car;
import com.adhmnabil.car.CarService;
import com.adhmnabil.user.User;
import com.adhmnabil.user.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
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

        User user = getExistingUser(userId);

        Car car = carService.getCar(regNumber);
        if (isBooked(car, carBookingDao.getBookings())) {
            throw new IllegalStateException("Car %s is already booked".formatted(regNumber));
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        BigDecimal totalPrice = car.getRentalPricePerDay().multiply(BigDecimal.valueOf(days));

        UUID bookingId = UUID.randomUUID();
        carBookingDao.saveBooking(new CarBooking(
                bookingId, user, car, startDate, endDate, totalPrice, BookingStatus.ACTIVE,
                LocalDateTime.now()
        ));
        return bookingId;
    }

    public void deleteBooking(UUID bookingId) {
        CarBooking booking = carBookingDao.findBookingById(bookingId);
        if (booking == null) {
            throw new IllegalStateException("Booking %s not found".formatted(bookingId));
        }
        if (booking.getStatus() != BookingStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Booking %s cannot be cancelled because it is %s".formatted(bookingId, booking.getStatus()));
        }
        carBookingDao.updateBooking(booking.cancelled());
    }

    public List<CarBooking> getBookings() {
        return carBookingDao.getBookings();
    }

    public List<CarBooking> getUserBookings(UUID userId) {
        getExistingUser(userId);
        return carBookingDao.findBookingsByUserId(userId);
    }

    private User getExistingUser(UUID userId) {
        User user = userService.getUserById(userId);
        if (user == null) {
            throw new IllegalStateException("No user found with id %s".formatted(userId));
        }
        return user;
    }

    public List<Car> getAvailableCars() {
        return filterAvailable(carService.getAllCars());
    }

    public List<Car> getAvailableElectricCars() {
        return filterAvailable(carService.getAllElectricCars());
    }

    private List<Car> filterAvailable(List<Car> cars) {
        List<CarBooking> bookings = carBookingDao.getBookings();
        List<Car> available = new ArrayList<>();
        for (Car car : cars) {
            if (!isBooked(car, bookings)) {
                available.add(car);
            }
        }
        return available;
    }

    private boolean isBooked(Car car, List<CarBooking> bookings) {
        for (CarBooking booking : bookings) {
            if (booking.getStatus() == BookingStatus.ACTIVE && booking.getCar().equals(car)) {
                return true;
            }
        }
        return false;
    }
}
