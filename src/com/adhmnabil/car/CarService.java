package com.adhmnabil.car;

import java.util.ArrayList;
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
        for (Car car : carDao.getCars()) {
            if (car.getRegNumber().equals(regNumber)) {
                return car;
            }
        }
        throw new IllegalStateException("Car with reg %s not found".formatted(regNumber));
    }

    public List<Car> getAllElectricCars() {
        List<Car> electricCars = new ArrayList<>();
        for (Car car : getAllCars()) {
            if (car.isElectric()) {
                electricCars.add(car);
            }
        }
        return electricCars;
    }
}
