package notes.lld.problem.parkinglot.entity;

import notes.lld.problem.parkinglot.enums.SpotType;

import java.util.Objects;

public class ParkingSpot {
    private final String spotId;
    private final SpotType spotType;
    private Vehicle parkedVehicle;

    public ParkingSpot(String spotId, SpotType spotType) {
        this.spotId = spotId;
        this.spotType = spotType;
    }

    public boolean isAvailable() {
        return (parkedVehicle == null);
    }

    public boolean canFit(Vehicle vehicle) {
        return (spotType.canFit(vehicle.getVehicleType()));
    }

    public void park(Vehicle vehicle) {
        Objects.requireNonNull(vehicle);
        if(!isAvailable()) {
            throw new IllegalStateException("Parking slot is already occupied");
        }
        if(!canFit(vehicle)) {
            throw new IllegalArgumentException("Invalid vehicle type for this parking slot");
        }
        parkedVehicle = vehicle;
    }

    public void unpark() {
        if(isAvailable()) {
            throw new IllegalStateException("Parking slot is already empty");
        }
        parkedVehicle = null;
    }

    public String getSpotId() {
        return spotId;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }
}
