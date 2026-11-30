package notes.lld.problem.parkinglot.enums;

public enum VehicleType {
    BIKE(1),
    CAR(2),
    TRUCK(3);

    private final int requiredCapacity;

    VehicleType(int requiredCapacity) {
        this.requiredCapacity = requiredCapacity;
    }

    public int getRequiredCapacity() {
        return requiredCapacity;
    }
}
