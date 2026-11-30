package notes.lld.problem.parkinglot.entity;

import notes.lld.problem.parkinglot.enums.VehicleType;

import java.util.Locale;
import java.util.Objects;

public class Vehicle {
    private final String vehicleNumber;
    private final VehicleType vehicleType;

    public Vehicle(String vehicleNumber, VehicleType vehicleType) {
        Objects.requireNonNull(vehicleNumber);
        if(vehicleNumber.isBlank()) {
            throw new IllegalArgumentException("Vehicle number cannot be empty");
        }
        this.vehicleNumber = vehicleNumber.strip().toUpperCase(Locale.ROOT);
        this.vehicleType = vehicleType;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }
}
