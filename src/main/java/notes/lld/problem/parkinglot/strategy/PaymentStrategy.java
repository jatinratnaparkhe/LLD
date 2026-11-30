package notes.lld.problem.parkinglot.strategy;

import notes.lld.problem.parkinglot.entity.Payment;

import java.math.BigDecimal;

public interface PaymentStrategy {
    Payment pay(String ticketId, BigDecimal amount);
}
