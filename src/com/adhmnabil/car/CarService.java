package com.adhmnabil.car;

import java.util.List;

public class CarService {
    private final CarDao carDao;

    public CarService(CarDao carDao) {
        this.carDao = carDao;
    }

    public List<Car> getAllCars() {
        return carDao.getCars();
    }

    public Car getCar(String regNumber) {
        return carDao.getCars().stream()
                .filter(car -> car.getRegNumber().equals(regNumber))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Car with reg %s not found".formatted(regNumber)));
    }

    public List<Car> getAllElectricCars() {
        return getAllCars().stream()
                .filter(Car::isElectric)
                .toList();
    }
}
