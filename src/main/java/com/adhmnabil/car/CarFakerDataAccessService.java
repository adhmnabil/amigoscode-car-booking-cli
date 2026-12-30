package com.adhmnabil.car;

import com.github.javafaker.Faker;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public class CarFakerDataAccessService implements CarDao {
    private final List<Car> cars;

    public CarFakerDataAccessService(Faker faker, int count) {
        cars = Stream.generate(() -> faker.bothify("???-####").toUpperCase())
                .distinct()
                .limit(count)
                .map(regNumber -> new Car(
                        UUID.randomUUID(),
                        regNumber,
                        BigDecimal.valueOf(faker.number().numberBetween(4000, 15001), 2),
                        faker.options().option(Brand.class),
                        faker.bool().bool()
                ))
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
}
