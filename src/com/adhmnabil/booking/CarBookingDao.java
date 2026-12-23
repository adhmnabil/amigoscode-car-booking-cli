package com.adhmnabil.booking;

import com.adhmnabil.car.Car;
import com.adhmnabil.car.CarDao;
import com.adhmnabil.file.CsvFile;
import com.adhmnabil.user.User;
import com.adhmnabil.user.UserDao;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class CarBookingDao {
    private static final Path DEFAULT_PATH = Path.of("data", "bookings.csv");
    private static final String HEADER =
            "bookingId,userId,regNumber,startDate,endDate,totalPrice,status,bookedAt";

    private final Path path;
    private final UserDao userDao;
    private final CarDao carDao;
    private CarBooking[] carBookings = new CarBooking[10];
    private int size = 0;

    public CarBookingDao(UserDao userDao, CarDao carDao) {
        this(DEFAULT_PATH, userDao, carDao);
    }

    public CarBookingDao(Path path, UserDao userDao, CarDao carDao) {
        this.path = path;
        this.userDao = userDao;
        this.carDao = carDao;
        if (Files.exists(path)) {
            for (String row : CsvFile.readRows(path)) {
                add(parse(row));
            }
        }
    }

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
        add(carBooking);
        save();
    }

    public void update(CarBooking carBooking) {
        if (findById(carBooking.getBookingId()) == null) {
            throw new IllegalStateException("Booking %s not found".formatted(carBooking.getBookingId()));
        }
        save();
    }

    private void add(CarBooking carBooking) {
        if (size == carBookings.length) {
            CarBooking[] bigger = new CarBooking[carBookings.length * 2];
            for (int i = 0; i < carBookings.length; i++) {
                bigger[i] = carBookings[i];
            }
            carBookings = bigger;
        }
        carBookings[size++] = carBooking;
    }

    private void save() {
        String[] rows = new String[size];
        for (int i = 0; i < size; i++) {
            rows[i] = format(carBookings[i]);
        }
        CsvFile.writeRows(path, HEADER, rows);
    }

    private static String format(CarBooking booking) {
        return String.join(",",
                booking.getBookingId().toString(),
                booking.getUser().getId().toString(),
                booking.getCar().getRegNumber(),
                booking.getStartDate().toString(),
                booking.getEndDate().toString(),
                booking.getTotalPrice().toPlainString(),
                booking.getStatus().name(),
                booking.getBookedAt().toString());
    }

    private CarBooking parse(String row) {
        String[] values = row.split(",", -1);
        if (values.length != 8) {
            throw new IllegalStateException("Invalid row in %s: %s".formatted(path, row));
        }
        try {
            UUID userId = UUID.fromString(values[1].trim());
            User user = userDao.findById(userId);
            if (user == null) {
                throw new IllegalStateException(
                        "Invalid row in %s: %s (no user with id %s)".formatted(path, row, userId));
            }

            String regNumber = values[2].trim();
            Car car = carDao.findByRegNumber(regNumber);
            if (car == null) {
                throw new IllegalStateException(
                        "Invalid row in %s: %s (no car with reg %s)".formatted(path, row, regNumber));
            }

            return new CarBooking(
                    UUID.fromString(values[0].trim()),
                    user,
                    car,
                    LocalDate.parse(values[3].trim()),
                    LocalDate.parse(values[4].trim()),
                    new BigDecimal(values[5].trim()),
                    BookingStatus.valueOf(values[6].trim()),
                    LocalDateTime.parse(values[7].trim())
            );
        } catch (IllegalArgumentException | DateTimeException e) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (%s)".formatted(path, row, e.getMessage()), e);
        }
    }
}
