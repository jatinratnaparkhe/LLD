package notes.lld.problem.elevator.model;

import notes.lld.problem.elevator.enums.Direction;

public record ExternalRequest(
        int floor,
        Direction direction
) {}
