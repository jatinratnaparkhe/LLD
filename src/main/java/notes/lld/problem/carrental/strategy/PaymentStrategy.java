package notes.lld.problem.carrental.strategy;

import notes.lld.problem.carrental.model.Bill;

import java.math.BigDecimal;

public interface PaymentStrategy {
    boolean pay(BigDecimal amount);
}
