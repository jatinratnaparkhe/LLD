package notes.lld.problem.parkinglot.strategy;

import notes.lld.problem.parkinglot.entity.Floor;
import notes.lld.problem.parkinglot.entity.ParkingSpot;
import notes.lld.problem.parkinglot.entity.Vehicle;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class BestFitParking implements ParkingStrategy {
    @Override
    public Optional<ParkingSpot> findSpot(List<Floor> floors, Vehicle vehicle) {
        return floors.stream()
                .flatMap(floor -> floor.getAvailableSpots().stream())
                .filter(spot -> spot.canFit(vehicle))
                .min(Comparator.comparingInt(spot -> spot.getSpotType().getCapacity()));
    }
}
