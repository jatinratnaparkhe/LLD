package notes.lld.problem.parkinglot;

import notes.lld.problem.parkinglot.entity.*;
import notes.lld.problem.parkinglot.enums.PaymentStatus;
import notes.lld.problem.parkinglot.enums.TicketStatus;
import notes.lld.problem.parkinglot.exception.ParkingFullException;
import notes.lld.problem.parkinglot.strategy.ParkingStrategy;
import notes.lld.problem.parkinglot.strategy.PaymentStrategy;
import notes.lld.problem.parkinglot.strategy.PricingStrategy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public class ParkingLot {
    private BigDecimal earningPot = BigDecimal.valueOf(0);
    private final String lotId;
    private final List<Floor> floors;
    private final Map<String, Ticket> activeTickets;
    private final ParkingStrategy parkingStrategy;
    private final PricingStrategy pricingStrategy;

    public ParkingLot(String lotId,
                       List<Floor> floors,
                       ParkingStrategy parkingStrategy,
                       PricingStrategy pricingStrategy) {
        this.lotId = Objects.requireNonNull(lotId);
        this.floors = List.copyOf(floors);
        this.activeTickets = new HashMap<>();
        this.parkingStrategy = Objects.requireNonNull(parkingStrategy);
        this.pricingStrategy = Objects.requireNonNull(pricingStrategy);
    }

    public synchronized Ticket parkVehicle(Vehicle vehicle) {
        Objects.requireNonNull(vehicle);
        boolean alreadyParked = activeTickets.values()
                .stream()
                .anyMatch(ticket -> ticket.getVehicle()
                        .getVehicleNumber()
                        .equals(vehicle.getVehicleNumber()));

        if (alreadyParked) {
            throw new IllegalStateException("Vehicle is already parked");
        }
        ParkingSpot spot = parkingStrategy.findSpot(floors, vehicle)
                .orElseThrow(() -> new ParkingFullException("No compatible parking slot available"));
        Ticket ticket = new Ticket(UUID.randomUUID().toString(), vehicle, spot, Instant.now());
        spot.park(vehicle);
        activeTickets.put(ticket.getTicketId(), ticket);
        return ticket;
    }

    public synchronized Payment unparkVehicle(String ticketId, PaymentStrategy paymentStrategy) {
        Objects.requireNonNull(paymentStrategy);
        Ticket ticket = activeTickets.get(ticketId);
        if(ticket == null || ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new IllegalArgumentException("Inactive or invalid ticked ID");
        }
        Instant exitTime = Instant.now();
        BigDecimal amount = pricingStrategy.calculateFee(ticket, exitTime);
        Payment payment = Objects.requireNonNull(paymentStrategy.pay(ticketId, amount));
        if (!ticketId.equals(payment.getTicketId()) || amount.compareTo(payment.getAmount()) != 0) {
            throw new IllegalStateException("Mismatched payment result");
        }
        if(payment.getStatus() != PaymentStatus.SUCCESS) {
            return payment;
        }
        ticket.getSpot().unpark();
        ticket.closeTicket(exitTime);
        activeTickets.remove(ticketId);
        earningPot = earningPot.add(amount);
        return payment;
    }

    public synchronized BigDecimal getEarningPot() {
        return earningPot;
    }

    public String getLotId() {
        return lotId;
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public Map<String, Ticket> getActiveTickets() {
        return Map.copyOf(activeTickets);
    }

    public ParkingStrategy getParkingStrategy() {
        return parkingStrategy;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }
}
