package notes.lld.problem.carrental.strategy;

import java.math.BigDecimal;

public class CashPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean pay(BigDecimal amount) {
        System.out.println("CASH: " + amount.doubleValue());
        System.out.println("PROCESSED");
        return true;
    }
}
