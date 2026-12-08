package notes.lld.problem.carrental.model;

import notes.lld.problem.carrental.enums.VehicleClass;
import notes.lld.problem.carrental.enums.VehicleStatus;
import notes.lld.problem.carrental.enums.VehicleType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class VehicleInventory {
    private final List<Vehicle> vehicles;

    public VehicleInventory(List<Vehicle> vehicles) {
        this.vehicles = new ArrayList<>(Objects.requireNonNull(vehicles));
    }

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
        System.out.println("Vehicle: " + vehicle.getVehicleId() + " - ADDED");
    }

    public Vehicle getVehicle(int vehicleId) {
        for(Vehicle vehicle : vehicles) {
            if(vehicle.getVehicleId() == vehicleId) {
                return vehicle;
            }
        }
        throw new IllegalArgumentException("No vehicle found with provided Vehicle ID");
    }

    public List<Vehicle> searchVehiclesByClass(VehicleClass vehicleClass) {
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            if(vehicle.getVehicleClass() == vehicleClass) {
                result.add(vehicle);
            }
        }
        return result;
    }

    public List<Vehicle> searchVehiclesByType(VehicleType vehicleType) {
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            if(vehicle.getVehicleType() == vehicleType) {
                result.add(vehicle);
            }
        }
        return result;
    }

    public List<Vehicle> getAvailableVehicles() {
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            if(vehicle.getStatus() == VehicleStatus.AVAILABLE) {
                result.add(vehicle);
            }
        }
        return result;
    }

    public void updateVehicle(int vehicleId, Vehicle vehicleUpdate) {
        for(Vehicle vehicle : vehicles) {
            if(vehicle.getVehicleId() == vehicleId) {
                vehicles.remove(vehicle);
                vehicles.add(vehicleUpdate);
                System.out.println("Vehicle: " + vehicleId + " - UPDATED");
            }
            throw new IllegalArgumentException("No vehicle found with provided Vehicle ID");
        }
    }

    public void reserve(int vehicleId) {
        getVehicle(vehicleId).setStatus(VehicleStatus.RESERVED);
    }

    public void submit(int vehicleId) {
        getVehicle(vehicleId).setStatus(VehicleStatus.AVAILABLE);
    }

    public void dismantle(int vehicleId) {
        getVehicle(vehicleId).setStatus(VehicleStatus.INACTIVE);
    }

    public void removeVehicle(int vehicleId) {
        vehicles.remove(getVehicle(vehicleId));
    }
}
