package com.adhmnabil;

import com.adhmnabil.booking.CarBooking;
import com.adhmnabil.booking.CarBookingArrayDataAccessService;
import com.adhmnabil.booking.CarBookingDao;
import com.adhmnabil.booking.CarBookingFileDataAccessService;
import com.adhmnabil.booking.CarBookingService;
import com.adhmnabil.car.Car;
import com.adhmnabil.car.CarArrayDataAccessService;
import com.adhmnabil.car.CarDao;
import com.adhmnabil.car.CarFakerDataAccessService;
import com.adhmnabil.car.CarFileDataAccessService;
import com.adhmnabil.car.CarService;
import com.adhmnabil.user.User;
import com.adhmnabil.user.UserArrayDataAccessService;
import com.adhmnabil.user.UserDao;
import com.adhmnabil.user.UserFakerDataAccessService;
import com.adhmnabil.user.UserFileDataAccessService;
import com.adhmnabil.user.UserService;
import com.github.javafaker.Faker;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    private final UserService userService;
    private final CarBookingService carBookingService;

    public Main(UserService userService, CarBookingService carBookingService) {
        this.userService = userService;
        this.carBookingService = carBookingService;
    }

    public static void main(String[] args) {
        Main app;
        try {
            CarBookingDao carBookingDao = new CarBookingFileDataAccessService("data/bookings.dat");
            // CarBookingDao carBookingDao = new CarBookingArrayDataAccessService();
            CarDao carDao = new CarFileDataAccessService("/data/cars.csv");
            // CarDao carDao = new CarArrayDataAccessService();
            // CarDao carDao = new CarFakerDataAccessService(new Faker(), 10);
            UserDao userDao = new UserFileDataAccessService("/data/users.csv");
            // UserDao userDao = new UserArrayDataAccessService();
            // UserDao userDao = new UserFakerDataAccessService(new Faker(), 10);

            UserService userService = new UserService(userDao);
            CarService carService = new CarService(carDao);
            CarBookingService carBookingService = new CarBookingService(carBookingDao, carService, userService);

            app = new Main(userService, carBookingService);
        } catch (IllegalStateException e) {
            System.out.println("❌ Could not start: " + e.getMessage());
            return;
        }
        app.run(new Scanner(System.in));
    }

    private void run(Scanner scanner) {
        boolean running = true;

        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> bookCar(scanner);
                    case "2" -> deleteBooking(scanner);
                    case "3" -> displayUserBookings(scanner);
                    case "4" -> displayAllBookings();
                    case "5" -> displayCars(carBookingService.getAvailableCars(), "available cars");
                    case "6" -> displayCars(carBookingService.getAvailableElectricCars(), "available electric cars");
                    case "7" -> displayAllUsers();
                    case "8" -> {
                        running = false;
                        System.out.println("Goodbye 👋");
                    }
                    default -> System.out.println("❌ " + choice + " is not a valid option");
                }
            } catch (IllegalStateException | IllegalArgumentException | DateTimeParseException e) {
                System.out.println("❌ " + e.getMessage());
            }
        }
    }

    private void displayMenu() {
        System.out.println("""
                  1 - Book Car
                  2 - Delete Booking
                  3 - View All User Booked Cars
                  4 - View All Bookings
                  5 - View Available Cars
                  6 - View Available Electric Cars
                  7 - View All Users
                  8 - Exit
                """);
    }

    private void bookCar(Scanner scanner) {
        List<Car> availableCars = carBookingService.getAvailableCars();
        if (availableCars.isEmpty()) {
            System.out.println("No cars available for booking");
            return;
        }

        displayCars(availableCars, "available cars");
        System.out.print("select car reg number: ");
        String regNumber = scanner.nextLine().trim();

        displayAllUsers();
        System.out.print("select user id: ");
        User user = findUser(scanner.nextLine().trim());

        System.out.print("start date (yyyy-mm-dd): ");
        LocalDate startDate = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("end date (yyyy-mm-dd): ");
        LocalDate endDate = LocalDate.parse(scanner.nextLine().trim());

        UUID bookingId = carBookingService.bookCar(user.getId(), regNumber, startDate, endDate);
        System.out.println("car booked for " + user.getName() + " booking id " + bookingId);
    }

    private void deleteBooking(Scanner scanner) {
        if (!displayAllBookings()) {
            return;
        }
        System.out.print("enter booking id to cancel: ");
        UUID bookingId = UUID.fromString(scanner.nextLine().trim());
        carBookingService.deleteBooking(bookingId);
        System.out.println("✅ Booking " + bookingId + " cancelled. The car is available again.");
    }

    private void displayUserBookings(Scanner scanner) {
        displayAllUsers();
        System.out.print("➡️ select user id: ");
        User user = findUser(scanner.nextLine().trim());

        List<CarBooking> bookings = carBookingService.getUserBookings(user.getId());
        if (bookings.isEmpty()) {
            System.out.println(" User " + user.getName() + " has no bookings");
            return;
        }
        for (CarBooking booking : bookings) {
            Car car = booking.getCar();
            System.out.printf("Booking %s | %s %s | %s to %s | total %s | %s | booked at %s%n",
                    booking.getBookingId(),
                    car.getBrand(),
                    car.getRegNumber(),
                    booking.getStartDate(),
                    booking.getEndDate(),
                    booking.getPrice(),
                    booking.getStatus(),
                    booking.getBookedAt());
        }
    }

    private boolean displayAllBookings() {
        List<CarBooking> bookings = carBookingService.getBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings available");
            return false;
        }
        bookings.forEach(System.out::println);
        return true;
    }

    private void displayCars(List<Car> cars, String label) {
        if (cars.isEmpty()) {
            System.out.println("No " + label);
            return;
        }
        cars.forEach(System.out::println);
    }

    private void displayAllUsers() {
        List<User> users = userService.getUsers();
        if (users.isEmpty()) {
            System.out.println("❌ No users in the system");
            return;
        }
        users.forEach(System.out::println);
    }

    private User findUser(String input) {
        User user = userService.getUserById(UUID.fromString(input));
        if (user == null) {
            throw new IllegalStateException("No user found with id " + input);
        }
        return user;
    }
}
