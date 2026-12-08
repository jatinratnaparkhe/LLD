package notes.lld.problem.carrental.strategy;

import notes.lld.problem.carrental.model.Reservation;

import java.math.BigDecimal;
import java.time.Duration;

public class HourlyBillingStrategy implements BillingStrategy {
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
        long hours = duration.toHours();
        long offset = delay.toHours();
        if(!duration.minusHours(hours).isZero()) {
            hours++;
        }
        if(!delay.minusHours(offset).isZero()) {
            offset++;
        }
        hours = Math.max(1, hours);
        long charge = getCharges(reservation, hours, offset);
        return BigDecimal.valueOf(charge);
    }

    private long getCharges(Reservation reservation, long  hours, long offset) {
        long standardChargePerType = switch (reservation.getVehicle().getVehicleType()) {
            case CAR -> 100;
            case MOTORCYCLE -> 50;
        };
        long standardChargePerClass = switch (reservation.getVehicle().getVehicleClass()) {
            case LUXURY -> 150;
            case ORDINARY -> 100;
            case BUDGET -> 50;
        };
        long standardCharge = standardChargePerType + standardChargePerClass;
        long totalStandardCharge = hours * standardCharge;
        if(offset == 0)
            return totalStandardCharge;
        long penalty = offset * standardCharge * 2;
        return totalStandardCharge + penalty;
    }
}
