package notes.lld.problem.parkinglot.entity;

import notes.lld.problem.parkinglot.enums.TicketStatus;

import java.time.Instant;
import java.util.Objects;

public class Ticket {
    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot spot;
    private final Instant entryTime;
    private Instant exitTime;
    private TicketStatus status;

    public Ticket(String ticketId, Vehicle vehicle, ParkingSpot spot, Instant entryTime) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = entryTime;
        this.status = TicketStatus.ACTIVE;
    }

    public void closeTicket(Instant exitTime) {
        Objects.requireNonNull(exitTime);
        if(status != TicketStatus.ACTIVE) {
            throw new IllegalStateException("Ticket is already closed");
        }
        if(exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("Exit time cannot precede entry time");
        }
        this.exitTime = exitTime;
        this.status = TicketStatus.CLOSED;
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSpot getSpot() {
        return spot;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public Instant getExitTime() {
        return exitTime;
    }

    public TicketStatus getStatus() {
        return status;
    }
}
