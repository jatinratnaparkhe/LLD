package notes.lld.problem.elevator;

import notes.lld.problem.elevator.enums.Direction;
import notes.lld.problem.elevator.enums.DoorStatus;
import notes.lld.problem.elevator.model.Elevator;
import notes.lld.problem.elevator.model.ExternalRequest;
import notes.lld.problem.elevator.strategy.ElevatorSelectionStrategy;

import java.util.*;

public class ElevatorSystem {
    private final int totalFloors;
    private final int totalElevators;
    private final List<Elevator> elevators;
    private ElevatorSelectionStrategy selectionStrategy;
    private Queue<ExternalRequest> pendingRequests;

    public ElevatorSystem(int totalFloors, int totalElevators, ElevatorSelectionStrategy selectionStrategy) {
        Objects.requireNonNull(selectionStrategy);
        if(totalFloors < 2) {
            throw new IllegalArgumentException("At least 2 floors requires");
        }
        if(totalElevators < 1) {
            throw new IllegalArgumentException("Invalid number of elevators specified");
        }
        this.totalFloors = totalFloors;
        this.totalElevators = totalElevators;
        this.elevators = new ArrayList<>();
        for(int i = 1; i <= totalElevators; i++) {
            elevators.add(new Elevator(i, totalFloors));
            System.out.println("Elevator[" + i + "] registered in " + getClass().getSimpleName());
        }
        this.selectionStrategy = selectionStrategy;
        this.pendingRequests = new ArrayDeque<>();
    }

    public void selectFloor(int id, int floor) {
        validateFloor(floor);
        Elevator elevator = findElevator(id);
        elevator.addInternalRequest(floor);
    }

    private Elevator findElevator(int id) {
        for (Elevator elevator : elevators) {
            if(elevator.getElevatorId() == id) {
                return elevator;
            }
        }
        throw new IllegalArgumentException("Invalid elevator ID provided");
    }

    public void requestElevator(int floor, Direction direction) {
        Objects.requireNonNull(direction);
        validateFloor(floor);
        validateDirection(floor, direction);
        ExternalRequest request = new ExternalRequest(floor, direction);
        if(!assignRequest(request)) {
            if(!pendingRequests.contains(request)) {
                pendingRequests.offer(request);
            }
            System.out.println("Request queued: " + request);
        }
    }

    private boolean assignRequest(ExternalRequest request) {
        Optional<Elevator> selectedElevator = selectionStrategy.selectElevator(List.copyOf(elevators), request);
        if(selectedElevator.isEmpty()) return false;
        Elevator elevator = selectedElevator.get();
        elevator.addExternalRequest(request);
        System.out.printf("Elevator %d assigned to floor %d (%s)%n", elevator.getElevatorId(), request.floor(), request.direction());
        return true;
    }

    public void step() {
        processPendingRequests();
        for (Elevator elevator : elevators) {
            elevator.moveOneStep();
        }
    }

    private void processPendingRequests() {
        int pendingCount = pendingRequests.size();
        for(int i = 0; i < pendingCount; i++) {
            ExternalRequest request = pendingRequests.remove();
            if(!assignRequest(request)) {
                pendingRequests.offer(request);
            }
        }
    }

    public boolean hasPendingWork() {

        return !pendingRequests.isEmpty()
                || elevators.stream().anyMatch(elevator -> elevator.hasPendingRequests()
                        || elevator.getDoorStatus() == DoorStatus.OPEN);
    }

    public void displayStatus() {
        for(Elevator elevator : elevators) {
            System.out.printf("Elevator: %d | Floor: %d | Direction: %s | Status: %s | Door: %s%n",
                    elevator.getElevatorId(), elevator.getCurrentFloor(), elevator.getDirection(),
                    elevator.getStatus(), elevator.getDoorStatus());
        }
        System.out.println("Pending external requests: " + pendingRequests.size());
    }

    private void validateFloor(int floor) {
        if (floor < 0 || floor >= totalFloors) {
            throw new IllegalArgumentException("Invalid floor: " + floor);
        }
    }

    private void validateDirection(int floor, Direction direction) {
        if (direction == Direction.IDLE) {
            throw new IllegalArgumentException("Invalid request direction");
        }
        if (floor == 0 && direction == Direction.DOWN) {
            throw new IllegalArgumentException("Cannot go DOWN from ground floor");
        }

        if (floor == totalFloors - 1 && direction == Direction.UP) {
            throw new IllegalArgumentException("Cannot go UP from top floor");
        }
    }
}
