package notes.lld.problem.carrental.strategy;

import java.math.BigDecimal;

public class UPIPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean pay(BigDecimal amount) {
        System.out.println("UPI: " + amount.doubleValue());
        System.out.println("PROCESSED");
        return true;
    }
}
