package com.adhmnabil.booking;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class CarBookingFileDataAccessService implements CarBookingDao {
    private final String filePath;

    public CarBookingFileDataAccessService(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<CarBooking> getBookings() {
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
    public List<CarBooking> findBookingsByUserId(UUID userId) {
        List<CarBooking> result = new ArrayList<>();
        for (CarBooking booking : readBookings()) {
            if (booking.getUser().getId().equals(userId)) {
                result.add(booking);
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
        List<CarBooking> bookings = new ArrayList<>(readBookings());
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).getBookingId().equals(booking.getBookingId())) {
                bookings.set(i, booking);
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

    private List<CarBooking> readBookings() {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            return Collections.emptyList();
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            int count = in.readInt();
            if (count < 0) {
                throw new StreamCorruptedException("Negative booking count " + count);
            }
            List<CarBooking> bookings = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                bookings.add((CarBooking) in.readObject());
            }
            return bookings;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new IllegalStateException("Could not read bookings from %s".formatted(filePath), e);
        }
    }

    private void writeBookings(List<CarBooking> bookings, CarBooking newBooking) {
        Path path = Path.of(filePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(path))) {
                out.writeInt(newBooking == null ? bookings.size() : bookings.size() + 1);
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
