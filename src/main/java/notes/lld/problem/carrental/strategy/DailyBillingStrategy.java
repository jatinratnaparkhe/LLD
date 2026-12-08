package notes.lld.problem.carrental.strategy;

import notes.lld.problem.carrental.model.Reservation;

import java.math.BigDecimal;
import java.time.Duration;

public class DailyBillingStrategy implements BillingStrategy {
    @Override
    public BigDecimal calculateAmount(Reservation reservation) {
        Duration duration = Duration.between(reservation.getFrom(), reservation.getTill());
        if(duration.isNegative()) {
            throw new IllegalArgumentException("Invalid exit time");
        }
        Duration delay = Duration.between(reservation.getTill(), reservation.getSubmitTime());
        if(delay.isNegative()) {
            delay = Duration.ZERO;
        }
        long days = duration.toDays();
        long offset = delay.toDays();
        if(!duration.minusDays(days).isZero()) {
            days++;
        }
        if(!delay.minusDays(offset).isZero()) {
            offset++;
        }
        days = Math.max(1, days);
        long charge = getCharges(reservation, days, offset);
        return BigDecimal.valueOf(charge);
    }

    private long getCharges(Reservation reservation, long  days, long offset) {
        long standardChargePerType = switch (reservation.getVehicle().getVehicleType()) {
            case CAR -> 400;
            case MOTORCYCLE -> 200;
        };
        long standardChargePerClass = switch (reservation.getVehicle().getVehicleClass()) {
            case LUXURY -> 300;
            case ORDINARY -> 200;
            case BUDGET -> 100;
        };
        long standardCharge = standardChargePerType + standardChargePerClass;
        long totalStandardCharge = days * standardCharge;
        if(offset == 0)
            return totalStandardCharge;
        long penalty = offset * standardCharge * 2;
        return totalStandardCharge + penalty;
    }
}
