package notes.lld.problem.carrental.model;

import notes.lld.problem.carrental.enums.VehicleClass;
import notes.lld.problem.carrental.enums.VehicleStatus;
import notes.lld.problem.carrental.enums.VehicleType;

import java.util.Objects;

public class Vehicle {
    private final int vehicleId;
    private final String numberPlate;
    private final VehicleType vehicleType;
    private final String manufacturer;
    private final String model;
    private final String chasisNumber;
    private final String engineNumber;
    private final int cc;
    private VehicleClass vehicleClass;
    private int kmDriven;
    private int average;
    private VehicleStatus status;

    public Vehicle(int vehicleId, String numberPlate, VehicleType vehicleType, String manufacturer, String model,
                   String chasisNumber, String engineNumber, int cc, VehicleClass vehicleClass, int kmDriven) {
        this.vehicleId = vehicleId;
        this.numberPlate = Objects.requireNonNull(numberPlate);
        this.vehicleType = Objects.requireNonNull(vehicleType);
        this.manufacturer = Objects.requireNonNull(manufacturer);
        this.model = Objects.requireNonNull(model);
        this.chasisNumber = Objects.requireNonNull(chasisNumber);
        this.engineNumber = Objects.requireNonNull(engineNumber);
        if(cc <= 50) {
            throw new IllegalArgumentException("Illegal or insufficient amount of cc");
        }
        this.cc = cc;
        this.vehicleClass = Objects.requireNonNull(vehicleClass);
        this.kmDriven = kmDriven;
        this.status = VehicleStatus.AVAILABLE;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public VehicleClass getVehicleClass() {
        return vehicleClass;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setVehicleClass(VehicleClass vehicleClass) {
        this.vehicleClass = vehicleClass;
    }

    public void drive(int kmDriven) {
        updateKmDriven(kmDriven);
    }

    private void updateKmDriven(int kmDriven) {
        this.kmDriven += kmDriven;
    }

    public void setAverage(int average) {
        this.average = average;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "vehicleId=" + vehicleId +
                ", numberPlate='" + numberPlate + '\'' +
                ", vehicleType=" + vehicleType +
                ", manufacturer='" + manufacturer + '\'' +
                ", model='" + model + '\'' +
                ", cc=" + cc +
                ", vehicleClass=" + vehicleClass +
                ", status=" + status +
                ", kmDriven=" + kmDriven +
                '}';
    }
}
