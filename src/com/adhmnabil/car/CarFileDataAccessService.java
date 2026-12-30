package com.adhmnabil.car;

import com.adhmnabil.file.CsvFile;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class CarFileDataAccessService implements CarDao {
    private final List<Car> cars;

    public CarFileDataAccessService(String filePath) {
        Path path = Path.of(filePath);
        cars = CsvFile.readRows(path).stream()
                .map(row -> parse(row, path))
                .toList();
    }

    @Override
    public List<Car> getCars() {
        return cars;
    }

    @Override
    public Car findCarById(UUID carId) {
        return cars.stream()
                .filter(car -> car.getId().equals(carId))
                .findFirst()
                .orElse(null);
    }

    private static Car parse(String row, Path path) {
        List<String> values = CsvFile.splitRow(row);
        if (values.size() != 5) {
            throw new IllegalStateException("Invalid row in %s: %s".formatted(path, row));
        }
        String isElectric = values.get(4).trim();
        if (!isElectric.equalsIgnoreCase("true") && !isElectric.equalsIgnoreCase("false")) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (isElectric must be true or false)".formatted(path, row));
        }
        try {
            return new Car(
                    UUID.fromString(values.get(0).trim()),
                    values.get(1).trim(),
                    new BigDecimal(values.get(2).trim()),
                    Brand.valueOf(values.get(3).trim()),
                    Boolean.parseBoolean(isElectric)
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (%s)".formatted(path, row, e.getMessage()), e);
        }
    }
}
