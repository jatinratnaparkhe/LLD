package notes.lld.problem.parkinglot.strategy;

import notes.lld.problem.parkinglot.entity.Payment;

import java.math.BigDecimal;
import java.util.UUID;

public class CashPayment implements PaymentStrategy {
    @Override
    public Payment pay(String ticketId, BigDecimal amount) {
        Payment payment = new Payment(UUID.randomUUID().toString(), ticketId, amount);
        payment.markSuccessful();
        System.out.println("Ticket Ref: " + ticketId);
        System.out.println("CASH Payment : " + amount);
        System.out.println("PROCESSED!");
        return payment;
    }
}
