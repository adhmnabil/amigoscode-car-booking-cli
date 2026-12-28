package com.adhmnabil.booking;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class CarBookingFileDataAccessService implements CarBookingDao {
    private final String filePath;

    public CarBookingFileDataAccessService(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public CarBooking[] getBookings() {
        return readBookings();
    }

    @Override
    public CarBooking findBookingById(UUID bookingId) {
        for (CarBooking booking : readBookings()) {
            if (booking.getBookingId().equals(bookingId)) {
                return booking;
            }
        }
        return null;
    }

    @Override
    public CarBooking[] findBookingsByUserId(UUID userId) {
        CarBooking[] bookings = readBookings();
        int count = 0;
        for (CarBooking booking : bookings) {
            if (booking.getUser().getId().equals(userId)) {
                count++;
            }
        }

        CarBooking[] result = new CarBooking[count];
        int index = 0;
        for (CarBooking booking : bookings) {
            if (booking.getUser().getId().equals(userId)) {
                result[index++] = booking;
            }
        }
        return result;
    }

    @Override
    public void saveBooking(CarBooking booking) {
        writeBookings(readBookings(), booking);
    }

    @Override
    public void updateBooking(CarBooking booking) {
        CarBooking[] bookings = readBookings();
        for (int i = 0; i < bookings.length; i++) {
            if (bookings[i].getBookingId().equals(booking.getBookingId())) {
                bookings[i] = booking;
                writeBookings(bookings, null);
                return;
            }
        }
        throw new IllegalStateException("Booking %s not found".formatted(booking.getBookingId()));
    }

    @Override
    public void deleteBooking(UUID bookingId) {
        CarBooking booking = findBookingById(bookingId);
        if (booking == null) {
            throw new IllegalStateException("Booking %s not found".formatted(bookingId));
        }
        updateBooking(booking.cancelled());
    }

    private CarBooking[] readBookings() {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            return new CarBooking[0];
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            CarBooking[] bookings = new CarBooking[in.readInt()];
            for (int i = 0; i < bookings.length; i++) {
                bookings[i] = (CarBooking) in.readObject();
            }
            return bookings;
        } catch (IOException | ClassNotFoundException | ClassCastException | NegativeArraySizeException e) {
            throw new IllegalStateException("Could not read bookings from %s".formatted(filePath), e);
        }
    }

    private void writeBookings(CarBooking[] bookings, CarBooking newBooking) {
        Path path = Path.of(filePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(path))) {
                out.writeInt(newBooking == null ? bookings.length : bookings.length + 1);
                for (CarBooking booking : bookings) {
                    out.writeObject(booking);
                }
                if (newBooking != null) {
                    out.writeObject(newBooking);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not write bookings to %s".formatted(filePath), e);
        }
    }
}
