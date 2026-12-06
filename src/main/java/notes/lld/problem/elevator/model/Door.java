package notes.lld.problem.elevator.model;

import notes.lld.problem.elevator.enums.DoorStatus;

public class Door {
    private DoorStatus status;

    public Door() {
        status = DoorStatus.CLOSED;
    }

    public void open() {
        status = DoorStatus.OPEN;
    }

    public void close() {
        status = DoorStatus.CLOSED;
    }

    public DoorStatus getStatus() {
        return status;
    }
}
