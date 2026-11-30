package notes.lld.problem.parkinglot.strategy;


import notes.lld.problem.parkinglot.entity.Floor;
import notes.lld.problem.parkinglot.entity.ParkingSpot;
import notes.lld.problem.parkinglot.entity.Vehicle;

import java.util.List;
import java.util.Optional;

public interface ParkingStrategy {
    Optional<ParkingSpot> findSpot(List<Floor> floors, Vehicle vehicle);
}
