package com.adhmnabil.car;

public class CarService {
    private final CarDao carDao;

    public CarService(CarDao carDao) {
        this.carDao = carDao;
    }

    public Car[] getAllCars() {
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

    public Car[] getAllElectricCars() {
        Car[] cars = getAllCars();
        int count = 0;
        for (Car car : cars) {
            if (car.isElectric()) {
                count++;
            }
        }

        Car[] electricCars = new Car[count];
        int index = 0;
        for (Car car : cars) {
            if (car.isElectric()) {
                electricCars[index++] = car;
            }
        }
        return electricCars;
    }
}
