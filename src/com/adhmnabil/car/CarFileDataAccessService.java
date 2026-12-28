package com.adhmnabil.car;

import com.adhmnabil.file.CsvFile;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;

public class CarFileDataAccessService implements CarDao {
    private final Car[] cars;

    public CarFileDataAccessService(String filePath) {
        Path path = Path.of(filePath);
        String[] rows = CsvFile.readRows(path);
        cars = new Car[rows.length];
        for (int i = 0; i < rows.length; i++) {
            cars[i] = parse(rows[i], path);
        }
    }

    @Override
    public Car[] getCars() {
        return Arrays.copyOf(cars, cars.length);
    }

    @Override
    public Car findCarById(UUID carId) {
        for (Car car : cars) {
            if (car.getId().equals(carId)) {
                return car;
            }
        }
        return null;
    }

    private static Car parse(String row, Path path) {
        String[] values = row.split(",", -1);
        if (values.length != 5) {
            throw new IllegalStateException("Invalid row in %s: %s".formatted(path, row));
        }
        String isElectric = values[4].trim();
        if (!isElectric.equalsIgnoreCase("true") && !isElectric.equalsIgnoreCase("false")) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (isElectric must be true or false)".formatted(path, row));
        }
        try {
            return new Car(
                    UUID.fromString(values[0].trim()),
                    values[1].trim(),
                    new BigDecimal(values[2].trim()),
                    Brand.valueOf(values[3].trim()),
                    Boolean.parseBoolean(isElectric)
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (%s)".formatted(path, row, e.getMessage()), e);
        }
    }
}
