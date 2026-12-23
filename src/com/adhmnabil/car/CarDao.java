package com.adhmnabil.car;

public interface CarDao {
    Car[] getAllCars();

    Car findByRegNumber(String regNumber);
}
