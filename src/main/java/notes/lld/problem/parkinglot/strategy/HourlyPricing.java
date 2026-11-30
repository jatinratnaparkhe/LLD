package notes.lld.problem.parkinglot.strategy;

import notes.lld.problem.parkinglot.entity.Ticket;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

public class HourlyPricing implements PricingStrategy {
    @Override
    public BigDecimal calculateFee(Ticket ticket, Instant exitTime) {
        Duration duration = Duration.between(ticket.getEntryTime(), exitTime);
        if(duration.isNegative()) {
            throw new IllegalArgumentException("Invalid exit time");
        }
        long hours = duration.toHours();
        if(!duration.minusHours(hours).isZero()) {
            hours++;
        }
        hours = Math.max(1, hours);
        int hourlyRate = switch (ticket.getVehicle().getVehicleType()) {
            case BIKE -> 20;
            case CAR -> 40;
            case TRUCK -> 80;
        };
        return BigDecimal.valueOf(hourlyRate).multiply(BigDecimal.valueOf(hours));
    }
}
