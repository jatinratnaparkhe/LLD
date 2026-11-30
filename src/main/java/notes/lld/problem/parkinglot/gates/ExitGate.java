package notes.lld.problem.parkinglot.gates;

import notes.lld.problem.parkinglot.ParkingLot;
import notes.lld.problem.parkinglot.entity.Payment;
import notes.lld.problem.parkinglot.strategy.PaymentStrategy;

public class ExitGate {
    private final String gateId;
    private final ParkingLot parkingLot;

    public ExitGate(String gateId, ParkingLot parkingLot) {
        this.gateId = gateId;
        this.parkingLot = parkingLot;
    }

    public Payment exit(String ticketId, PaymentStrategy paymentStrategy) {
        return parkingLot.unparkVehicle(ticketId, paymentStrategy);
    }

    public String getGateId() {
        return gateId;
    }
}
