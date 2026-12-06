package notes.lld.problem.elevator.strategy;

import notes.lld.problem.elevator.model.Elevator;
import notes.lld.problem.elevator.model.ExternalRequest;

import java.util.List;
import java.util.Optional;

public interface ElevatorSelectionStrategy {
    Optional<Elevator> selectElevator(List<Elevator> elevators, ExternalRequest request);
}
