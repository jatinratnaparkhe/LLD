package notes.lld.problem.carrental.model;

import notes.lld.problem.carrental.enums.ReservationStatus;
import notes.lld.problem.carrental.enums.VehicleStatus;
import notes.lld.problem.carrental.strategy.BillingStrategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Reservation {
    private int reservationId;
    private User user;
    private Vehicle vehicle;
    private LocalDateTime from;
    private LocalDateTime till;
    private LocalDateTime submitTime;
    private BillingStrategy billingStrategy;
    private ReservationStatus reservationStatus;

    public Reservation(int reservationId, User user, Vehicle vehicle, LocalDateTime from, LocalDateTime till,
                       BillingStrategy billingStrategy) {
        this.reservationId = reservationId;
        this.user = Objects.requireNonNull(user);
        this.vehicle = Objects.requireNonNull(vehicle);
        if(from.isAfter(till)) {
            throw new IllegalArgumentException("Reservation starting time cannot be greater than end time");
        }
        this.from = Objects.requireNonNull(from);
        this.till = Objects.requireNonNull(till);
        this.billingStrategy = Objects.requireNonNull(billingStrategy);
        this.reservationStatus = ReservationStatus.SCHEDULED;
    }

    public void cancel() {
        if (reservationStatus != ReservationStatus.SCHEDULED) {
            throw new IllegalStateException("Only scheduled reservations can be cancelled");
        }
        this.reservationStatus = ReservationStatus.CANCELED;
    }

    public void pickup() {
        if (reservationStatus != ReservationStatus.SCHEDULED) {
            throw new IllegalStateException("Reservation cannot be picked up");
        }
        this.reservationStatus = ReservationStatus.IN_PROGRESS;
    }

    public Bill completeAndBill(LocalDateTime submitTime) {
        if (reservationStatus != ReservationStatus.IN_PROGRESS) {
            throw new IllegalStateException("Reservation is not in progress");
        }
        Objects.requireNonNull(submitTime);
        if (submitTime.isBefore(from)) {
            throw new IllegalArgumentException("Invalid submission time");
        }
        this.submitTime = submitTime;
        BigDecimal amount = billingStrategy.calculateAmount(this);
        Bill bill = new Bill(this, amount);
        reservationStatus = ReservationStatus.COMPLETED;
        System.out.println(bill);
        return bill;
    }

    public int getReservationId() {
        return reservationId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDateTime getFrom() {
        return from;
    }

    public LocalDateTime getTill() {
        return till;
    }

    public LocalDateTime getSubmitTime() {
        return submitTime;
    }

    public ReservationStatus getReservationStatus() {
        return reservationStatus;
    }
}
