package com.adhmnabil.car;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.UUID;

public class CarArrayDataAccessService implements CarDao {
    private static final Car[] CARS = {
            new Car(UUID.fromString("00eda1e3-530a-4826-83ec-2e0f1de44041"), "1234", new BigDecimal("89.00"), Brand.TESLA, true),
            new Car(UUID.fromString("656d164a-2cd7-47ed-a0f2-67aef4fa0ddd"), "5678", new BigDecimal("50.00"), Brand.AUDI, false),
            new Car(UUID.fromString("709f66c3-ba07-4629-9233-01faf5e3ba2f"), "9101", new BigDecimal("77.00"), Brand.MERCEDES, false),
            new Car(UUID.fromString("70e73483-a764-4c72-b6f6-6d5d162164de"), "1121", new BigDecimal("95.00"), Brand.BMW, true),
            new Car(UUID.fromString("25c93aef-373e-43c5-94fc-e08f7593c489"), "3141", new BigDecimal("60.00"), Brand.BMW, false)
    };

    @Override
    public Car[] getCars() {
        return Arrays.copyOf(CARS, CARS.length);
    }

    @Override
    public Car findCarById(UUID carId) {
        for (Car car : CARS) {
            if (car.getId().equals(carId)) {
                return car;
            }
        }
        return null;
    }
}
