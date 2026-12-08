package notes.lld.problem.carrental.model;

import notes.lld.problem.carrental.enums.PaymentStatus;
import notes.lld.problem.carrental.enums.PaymentType;
import notes.lld.problem.carrental.strategy.CashPaymentStrategy;
import notes.lld.problem.carrental.strategy.PaymentStrategy;
import notes.lld.problem.carrental.strategy.UPIPaymentStrategy;

import java.math.BigDecimal;
import java.util.Objects;

public class Bill {
    private Reservation reservation;
    private BigDecimal amount;
    private PaymentStrategy paymentStrategy;
    private PaymentStatus paymentStatus;

    public Bill(Reservation reservation, BigDecimal amount) {
        this.reservation = Objects.requireNonNull(reservation);
        this.amount = Objects.requireNonNull(amount);
        this.paymentStatus = PaymentStatus.PENDING;
    }

    public void pay(PaymentType paymentType) {
        if (paymentStatus == PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Bill has already been paid");
        }
        this.paymentStrategy = switch (paymentType) {
            case CASH -> new CashPaymentStrategy();
            case UPI -> new UPIPaymentStrategy();
            default -> throw new IllegalArgumentException("Invalid payment type");
        };
        if(paymentStrategy.pay(amount)) {
            paymentStatus = PaymentStatus.SUCCESS;
        } else {
            paymentStatus = PaymentStatus.FAILED;
            System.out.println("Payment Failed!");
            System.out.println("Please retry payment");
        }
    }

    @Override
    public String toString() {
        return "Bill{" +
                "reservationId=" + reservation.getReservationId() +
                ", amount=" + amount +
                '}';
    }
}
