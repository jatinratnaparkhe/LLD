package notes.lld.problem.elevator.model;

import notes.lld.problem.elevator.enums.Direction;
import notes.lld.problem.elevator.enums.DoorStatus;
import notes.lld.problem.elevator.enums.ElevatorStatus;

import java.util.*;

public class Elevator {
    private final int elevatorId;
    private final int totalFloors;
    private int currentFloor;
    private ElevatorStatus status;
    private Direction direction;
    private final Door door;
    private final NavigableSet<Integer> upStops;
    private final NavigableSet<Integer> downStops;
    private final NavigableSet<Integer> internalStops;

    public Elevator(int elevatorId, int totalFloors) {
        this.elevatorId = elevatorId;
        this.totalFloors = totalFloors;
        this.currentFloor = 0;
        this.status = ElevatorStatus.STOPPED;
        this.direction = Direction.IDLE;
        this.door = new Door();
        this.upStops = new TreeSet<>();
        this.downStops = new TreeSet<>();
        this.internalStops = new TreeSet<>();
    }

    public void moveOneStep() {
        if (door.getStatus() == DoorStatus.OPEN) {
            door.close();
            if (!hasPendingRequests()) {
                direction = Direction.IDLE;
            }
            return;
        }
        if (!hasPendingRequests()) {
            direction = Direction.IDLE;
            status = ElevatorStatus.STOPPED;
            return;
        }
        updateDirection();
        if (shouldStop()) {
            serveCurrentFloor();
            return;
        }
        status = ElevatorStatus.MOVING;
        switch (direction) {
            case UP -> currentFloor++;
            case DOWN -> currentFloor--;
            case IDLE -> {
                status = ElevatorStatus.STOPPED;
                return;
            }
        }
        updateDirection();
        if (shouldStop()) {
            serveCurrentFloor();
        }
    }

    public void addInternalRequest(int floor) {
        internalStops.add(floor);
    }

    public void addExternalRequest(ExternalRequest request) {
        Objects.requireNonNull(request);
        Direction direction = Objects.requireNonNull(request.direction());
        switch (direction) {
            case UP -> {
                if (request.floor() == totalFloors - 1) {
                    throw new IllegalArgumentException("Cannot go UP from the top floor");
                }
                upStops.add(request.floor());
            }
            case DOWN -> {
                if (request.floor() == 0) {
                    throw new IllegalArgumentException("Cannot go DOWN from the ground floor");
                }
                downStops.add(request.floor());
            }
            case IDLE -> throw new IllegalArgumentException("Invalid request direction");
        }
    }

    private void updateDirection() {
        if(direction == Direction.IDLE) {
            if(upStops.contains(currentFloor)) {
                direction = Direction.UP;
            } else if(downStops.contains(currentFloor)) {
                direction = Direction.DOWN;
            } else if(internalStops.contains(currentFloor)) {
                return;
            } else {
                direction = findNearestDirection();
            }
            return;
        }
        if(direction == Direction.UP) {
            if(upStops.contains(currentFloor) || hasRequestsAbove()) return;
            if(downStops.contains(currentFloor) || hasRequestsBelow()) direction = Direction.DOWN;
        } else if(direction == Direction.DOWN) {
            if(downStops.contains(currentFloor) || hasRequestsBelow()) return;
            if(upStops.contains(currentFloor) || hasRequestsAbove()) direction = Direction.UP;
        }
    }

    private boolean shouldStop() {
        if(internalStops.contains(currentFloor)) return true;
        return switch (direction) {
            case UP -> upStops.contains(currentFloor);
            case DOWN -> downStops.contains(currentFloor);
            case IDLE -> false;
        };
    }

    private void serveCurrentFloor() {
        internalStops.remove(currentFloor);
        switch (direction) {
            case UP: upStops.remove(currentFloor);
            case DOWN: downStops.remove(currentFloor);
        }
        status = ElevatorStatus.STOPPED;
        door.open();
    }

    private boolean hasRequestsAbove() {
        return internalStops.higher(currentFloor) != null || upStops.higher(currentFloor) != null || downStops.higher(currentFloor) != null;
    }

    private boolean hasRequestsBelow() {
        return internalStops.lower(currentFloor) != null || upStops.lower(currentFloor) != null || downStops.lower(currentFloor) != null;
    }

    private Direction findNearestDirection() {
        Integer nearestFloor = null;
        for(NavigableSet<Integer> stops : List.of(internalStops, upStops, downStops)) {
            Integer above = stops.higher(currentFloor);
            Integer below = stops.lower(currentFloor);
            if(above != null && (nearestFloor == null || Math.abs(above - currentFloor) < Math.abs(nearestFloor - currentFloor))) {
                nearestFloor = above;
            }
            if(below != null && (nearestFloor == null || Math.abs(below - currentFloor) < Math.abs(nearestFloor - currentFloor))) {
                nearestFloor = below;
            }
        }
        if(nearestFloor == null) {
            return Direction.IDLE;
        }
        return (nearestFloor > currentFloor ? Direction.UP : Direction.DOWN);
    }

    public boolean hasPendingRequests() {
        return !internalStops.isEmpty() || !upStops.isEmpty() || !downStops.isEmpty();
    }

    public int getElevatorId() {
        return elevatorId;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public ElevatorStatus getStatus() {
        return status;
    }

    public DoorStatus getDoorStatus() {
        return door.getStatus();
    }
}
