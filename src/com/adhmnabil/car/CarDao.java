package com.adhmnabil.car;

import java.math.BigDecimal;
import java.util.Arrays;

public class CarDao {
    private static final Car[] CARS = {
            new Car("1234", new BigDecimal("89.00"), Brand.TESLA, true),
            new Car("5678", new BigDecimal("50.00"), Brand.AUDI, false),
            new Car("9101", new BigDecimal("77.00"), Brand.MERCEDES, false),
            new Car("1121", new BigDecimal("95.00"), Brand.BMW, true),
            new Car("3141", new BigDecimal("60.00"), Brand.BMW, false)
    };

    public Car[] getAllCars() {
        return Arrays.copyOf(CARS, CARS.length);
    }
}
