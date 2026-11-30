package notes.lld.problem.parkinglot.entity;

import notes.lld.problem.parkinglot.enums.PaymentStatus;

import java.math.BigDecimal;
import java.util.Objects;

public class Payment {
    private final String paymentId;
    private final String ticketId;
    private BigDecimal amount;
    private PaymentStatus status;

    public Payment(String paymentId, String ticketId, BigDecimal amount) {
        this.paymentId = Objects.requireNonNull(paymentId);
        this.ticketId = Objects.requireNonNull(ticketId);
        this.amount = Objects.requireNonNull(amount);
        if(amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        this.status = PaymentStatus.PENDING;
    }

    public void markSuccessful() {
        validatePendingStatus();
        this.status = PaymentStatus.SUCCESS;
    }

    public void markFailed() {
        validatePendingStatus();
        this.status = PaymentStatus.FAILED;
    }

    private void validatePendingStatus() {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Payment is already processed");
        }
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getTicketId() {
        return ticketId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }
}
