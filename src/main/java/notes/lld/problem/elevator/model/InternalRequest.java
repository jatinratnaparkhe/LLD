package notes.lld.problem.elevator.model;

public record InternalRequest(
        int elevatorId,
        int destinationFloor
) {}
