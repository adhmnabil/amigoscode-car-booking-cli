package com.adhmnabil.car;

import com.adhmnabil.file.CsvFile;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Arrays;

public class CarDao {
    private static final Path DEFAULT_PATH = Path.of("data", "cars.csv");

    private final Car[] cars;

    public CarDao() {
        this(DEFAULT_PATH);
    }

    public CarDao(Path path) {
        String[] rows = CsvFile.readRows(path);
        cars = new Car[rows.length];
        for (int i = 0; i < rows.length; i++) {
            cars[i] = parse(rows[i], path);
        }
    }

    public Car[] getAllCars() {
        return Arrays.copyOf(cars, cars.length);
    }

    public Car findByRegNumber(String regNumber) {
        for (Car car : cars) {
            if (car.getRegNumber().equals(regNumber)) {
                return car;
            }
        }
        return null;
    }

    private static Car parse(String row, Path path) {
        String[] values = row.split(",", -1);
        if (values.length != 4) {
            throw new IllegalStateException("Invalid row in %s: %s".formatted(path, row));
        }
        String isElectric = values[3].trim();
        if (!isElectric.equalsIgnoreCase("true") && !isElectric.equalsIgnoreCase("false")) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (isElectric must be true or false)".formatted(path, row));
        }
        try {
            return new Car(
                    values[0].trim(),
                    new BigDecimal(values[1].trim()),
                    Brand.valueOf(values[2].trim()),
                    Boolean.parseBoolean(isElectric)
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (%s)".formatted(path, row, e.getMessage()), e);
        }
    }
}
