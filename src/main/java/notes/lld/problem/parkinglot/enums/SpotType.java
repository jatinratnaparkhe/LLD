package notes.lld.problem.parkinglot.enums;

import notes.lld.problem.parkinglot.entity.Vehicle;

public enum SpotType {
    SMALL(1),
    MEDIUM(2),
    LARGE(3);

    private final int capacity;

    SpotType(int capacity) {
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean canFit(VehicleType vehicleType) {
        return (capacity >= vehicleType.getRequiredCapacity());
    }
}
