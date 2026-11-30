package notes.lld.problem.parkinglot.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Floor {
    private final String floorId;
    private final List<ParkingSpot> spots;

    public Floor(String floorId) {
        this.floorId = floorId;
        this.spots = new ArrayList<>();
    }

    public List<ParkingSpot> getAvailableSpots() {
        List<ParkingSpot> availableSpots = new ArrayList<>();
        for(ParkingSpot spot : spots) {
            if(spot.isAvailable()) {
                availableSpots.add(spot);
            }
        }
        return availableSpots;
    }

    public void addSpot(ParkingSpot spot) {
        spots.add(Objects.requireNonNull(spot));
    }

    public String getFloorId() {
        return floorId;
    }

    public List<ParkingSpot> getSpots() {
        return List.copyOf(spots);
    }
}
