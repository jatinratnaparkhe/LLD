package notes.lld.problem.carrental.strategy;

import notes.lld.problem.carrental.model.Reservation;

import java.math.BigDecimal;

public interface BillingStrategy {
    BigDecimal calculateAmount(Reservation reservation);
}
