package notes.lld.problem.parkinglot.gates;

import notes.lld.problem.parkinglot.ParkingLot;
import notes.lld.problem.parkinglot.entity.Ticket;
import notes.lld.problem.parkinglot.entity.Vehicle;

public class EntryGate {
    private final String gateId;
    private final ParkingLot parkingLot;

    public EntryGate(String gateId, ParkingLot parkingLot) {
        this.gateId = gateId;
        this.parkingLot = parkingLot;
    }

    public Ticket enter(Vehicle vehicle) {
        return parkingLot.parkVehicle(vehicle);
    }

    public String getGateId() {
        return gateId;
    }
}
