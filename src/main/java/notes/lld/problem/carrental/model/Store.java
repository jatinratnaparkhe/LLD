package notes.lld.problem.carrental.model;

import notes.lld.problem.carrental.enums.*;
import notes.lld.problem.carrental.strategy.BillingStrategy;

import java.lang.runtime.ObjectMethods;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Store {
    private static int reservationCount = 0;
    private final int storeId;
    private Location location;
    private VehicleInventory inventory;
    private List<Reservation> reservations;

    public Store(int storeId, Location location, VehicleInventory inventory) {
        this.storeId = storeId;
        this.location = Objects.requireNonNull(location);
        this.inventory = Objects.requireNonNull(inventory);
        this.reservations = new ArrayList<>();
    }

    public void searchVehicle(VehicleClass vehicleClass) {
        List<Vehicle> response = inventory.searchVehiclesByClass(vehicleClass);
        if(response.isEmpty()) {
            System.out.println("No eligible vehicle found for this VehicleClass");
        } else {
            print(response);
        }
    }

    public void searchVehicle(VehicleType vehicleType) {
        List<Vehicle> response = inventory.searchVehiclesByType(vehicleType);
        if(response.isEmpty()) {
            System.out.println("No eligible vehicle found for this VehicleType");
        } else {
            print(response);
        }
    }

    public void searchVehicle() {
        List<Vehicle> response = inventory.getAvailableVehicles();
        if(response.isEmpty()) {
            System.out.println("No vehicles are available currently");
        } else {
            print(response);
        }
    }

    public boolean checkAvailability(int vehicleId, LocalDateTime fromRequest, LocalDateTime tillRequest) {
        if (!fromRequest.isBefore(tillRequest)) {
            throw new IllegalArgumentException("Invalid reservation period");
        }
        Vehicle vehicle = inventory.getVehicle(vehicleId);
        if (vehicle.getStatus() == VehicleStatus.INACTIVE) {
            return false;
        }
        for (Reservation reservation : reservations) {
            if (reservation.getVehicle().getVehicleId() != vehicleId) {
                continue;
            }
            if (reservation.getReservationStatus() == ReservationStatus.CANCELED ||
                    reservation.getReservationStatus() == ReservationStatus.COMPLETED) {
                continue;
            }
            if (reservation.getFrom().isBefore(tillRequest) && reservation.getTill().isAfter(fromRequest)) {
                return false;
            }
        }
        return true;
    }

    public Reservation reserve(int vehicleId, User user, LocalDateTime from, LocalDateTime till, BillingStrategy billingStrategy) {
        if(!checkAvailability(vehicleId, from, till)) {
            throw new IllegalArgumentException("Requested vehicle is not available at requested time");
        }
        Vehicle vehicle = inventory.getVehicle(vehicleId);
        Reservation reservation = new Reservation(getReservationId(), user, vehicle, from, till, billingStrategy);
        reservations.add(reservation);
        return reservation;
    }

    public void pickup(int reservationId) {
        Reservation reservation = getReservation(reservationId);
        if(reservation == null) {
            throw new IllegalArgumentException("No such reservation made");
        }
        Vehicle vehicle = reservation.getVehicle();
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("Vehicle is currently unavailable");
        }
        reservation.pickup();
        vehicle.setStatus(VehicleStatus.RESERVED);
    }

    public void cancel(int reservationId) {
        Reservation reservation = getReservation(reservationId);
        if(reservation == null) {
            throw new IllegalArgumentException("No such reservation made");
        }
        reservation.cancel();
    }

    public Bill submit(int reservationId, LocalDateTime submitTime) {
        Objects.requireNonNull(submitTime);
        Reservation reservation = getReservation(reservationId);
        if(reservation == null) {
            throw new IllegalArgumentException("No such reservation made");
        }
        Bill bill = reservation.completeAndBill(submitTime);
        reservation.getVehicle().setStatus(VehicleStatus.AVAILABLE);
        return bill;
    }

    public void pay(Bill bill, PaymentType paymentType) {
        Objects.requireNonNull(bill);
        Objects.requireNonNull(paymentType);
        bill.pay(paymentType);

    }

    public Reservation getReservation(int reservationId) {
        for (Reservation reservation: reservations) {
            if(reservation.getReservationId() == reservationId) {
                return reservation;
            }
        }
        return null;
    }

    public void print(List<Vehicle> vehicles) {
        for(Vehicle vehicle : vehicles) {
            System.out.println(vehicle);
        }
    }

    public int getStoreId() {
        return storeId;
    }

    public Location getLocation() {
        return location;
    }

    private static int getReservationId() {
        return ++reservationCount;
    }

    @Override
    public String toString() {
        return "Store{" +
                "storeId=" + storeId +
                ", location=" + location +
                '}';
    }
}
