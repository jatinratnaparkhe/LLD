package notes.lld.problem.elevator.strategy;

import notes.lld.problem.elevator.enums.Direction;
import notes.lld.problem.elevator.model.Elevator;
import notes.lld.problem.elevator.model.ExternalRequest;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class NearestElevatorStrategy implements ElevatorSelectionStrategy {
    @Override
    public Optional<Elevator> selectElevator(List<Elevator> elevators, ExternalRequest request) {
        return elevators.stream()
                .filter(elevator -> isEligible(elevator, request))
                .min(Comparator.comparingInt(
                        elevator -> Math.abs(elevator.getCurrentFloor() - request.floor())));
    }

    boolean isEligible(Elevator elevator, ExternalRequest request) {
        Direction direction = elevator.getDirection();
        if(direction == Direction.IDLE) return true;
        if(direction != request.direction()) return false;
        return switch (direction) {
            case UP -> elevator.getCurrentFloor() <= request.floor();
            case DOWN -> elevator.getCurrentFloor() >= request.floor();
            default -> true;
        };
    }
}
