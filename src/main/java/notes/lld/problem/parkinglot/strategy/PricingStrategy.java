package notes.lld.problem.parkinglot.strategy;

import notes.lld.problem.parkinglot.entity.Ticket;

import java.math.BigDecimal;
import java.time.Instant;

public interface PricingStrategy {
    BigDecimal calculateFee(Ticket ticket, Instant exitTime);
}
