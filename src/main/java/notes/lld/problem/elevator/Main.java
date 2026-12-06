package notes.lld.problem.elevator;

import notes.lld.problem.elevator.enums.Direction;
import notes.lld.problem.elevator.model.Elevator;
import notes.lld.problem.elevator.strategy.NearestElevatorStrategy;

public class Main {
    public static void main(String[] args) {
        ElevatorSystem system = new ElevatorSystem(10, 2, new NearestElevatorStrategy());
        // External requests
        system.requestElevator(3, Direction.UP);
        system.requestElevator(7, Direction.DOWN);
        // Simulate initial movement
        for (int i = 0; i < 4; i++) {
            System.out.println("\n===== STEP " + i + " =====");
            system.step();
            system.displayStatus();
        }
        // Simulate internal destination requests
        system.selectFloor(1, 8);
        system.selectFloor(2, 2);
        // Continue until all requests are processed
        int step = 4;
        while (system.hasPendingWork() && step <= 100) {
            System.out.println("\n===== STEP " + step++ + " =====");
            system.step();
            system.displayStatus();
        }
        if (system.hasPendingWork()) {
            System.out.println("Simulation step limit reached");
        } else {
            System.out.println("\nAll requests completed!");
        }
    }
}
