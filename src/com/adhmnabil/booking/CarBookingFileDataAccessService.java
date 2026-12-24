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
        CarBooking[] existing = readBookings();
        CarBooking[] updated = new CarBooking[existing.length + 1];
        for (int i = 0; i < existing.length; i++) {
            updated[i] = existing[i];
        }
        updated[existing.length] = booking;
        writeBookings(updated);
    }

    @Override
    public void deleteBooking(UUID bookingId) {
        CarBooking[] existing = readBookings();
        int matchIndex = -1;
        for (int i = 0; i < existing.length; i++) {
            if (existing[i].getBookingId().equals(bookingId)) {
                matchIndex = i;
                break;
            }
        }
        if (matchIndex == -1) {
            throw new IllegalStateException("Booking %s not found".formatted(bookingId));
        }

        CarBooking[] remaining = new CarBooking[existing.length - 1];
        int index = 0;
        for (int i = 0; i < existing.length; i++) {
            if (i != matchIndex) {
                remaining[index++] = existing[i];
            }
        }
        writeBookings(remaining);
    }

    private CarBooking[] readBookings() {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            return new CarBooking[0];
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            return (CarBooking[]) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new IllegalStateException("Could not read bookings from %s".formatted(filePath), e);
        }
    }

    private void writeBookings(CarBooking[] bookings) {
        Path path = Path.of(filePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(path))) {
                out.writeObject(bookings);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not write bookings to %s".formatted(filePath), e);
        }
    }
}
