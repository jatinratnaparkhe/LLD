package notes.lld.problem.parkinglot;


import notes.lld.problem.parkinglot.entity.*;
import notes.lld.problem.parkinglot.enums.SpotType;
import notes.lld.problem.parkinglot.enums.VehicleType;
import notes.lld.problem.parkinglot.gates.EntryGate;
import notes.lld.problem.parkinglot.gates.ExitGate;
import notes.lld.problem.parkinglot.strategy.*;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Create parking floors
        Floor floor1 = createFloor("F1");
        Floor floor2 = createFloor("F2");

        // 2. Initialise strategies
        ParkingStrategy parkingStrategy = new BestFitParking();
        PricingStrategy pricingStrategy = new HourlyPricing();

        // 3. Initialise parking lot
        ParkingLot parkingLot = new ParkingLot("PL-001", List.of(floor1, floor2), parkingStrategy, pricingStrategy);

        // 4. Initialise entry and exit gates
        EntryGate entryGate1 = new EntryGate("ENTRY-1", parkingLot);
        EntryGate entryGate2 = new EntryGate("ENTRY-2", parkingLot);
        ExitGate exitGate1 = new ExitGate("EXIT-1", parkingLot);
        ExitGate exitGate2 = new ExitGate("EXIT-2", parkingLot);

        // 5. Create vehicles
        Vehicle bike = new Vehicle("KA53XX9999", VehicleType.BIKE);
        Vehicle car = new Vehicle("MP07XX7171", VehicleType.CAR);
        Vehicle truck = new Vehicle("PB35XX8080", VehicleType.TRUCK);

        // 6. Simulate vehicle entry
        System.out.println("===== VEHICLE ENTRY =====");
        Ticket bikeTicket = entryGate1.enter(bike);
        Ticket carTicket = entryGate2.enter(car);
        Ticket truckTicket = entryGate1.enter(truck);
        printTicket(bikeTicket);
        printTicket(carTicket);
        printTicket(truckTicket);

        // 7. Initialise payment strategies
        PaymentStrategy cashPayment = new CashPayment();
        PaymentStrategy upiPayment = new UpiPayment();

        // 8. Simulate vehicle exit
        System.out.println("\n===== VEHICLE EXIT =====");
        Payment bikePayment = exitGate1.exit(bikeTicket.getTicketId(), upiPayment);
        Payment carPayment = exitGate2.exit(carTicket.getTicketId(), upiPayment);
        Payment truckPayment = exitGate1.exit(truckTicket.getTicketId(), cashPayment);
        printPayment(bikePayment);
        printPayment(carPayment);
        printPayment(truckPayment);

        // 9. Verify released spot can be reused
        System.out.println("\n===== NEW VEHICLE ENTRY =====");
        Vehicle anotherCar = new Vehicle("MH01XX1111", VehicleType.CAR);
        Ticket anotherTicket = entryGate2.enter(anotherCar);
        printTicket(anotherTicket);
        Payment anotherPayment = exitGate1.exit(anotherTicket.getTicketId(), cashPayment);
        printPayment(anotherPayment);

        System.out.println("\n===== PARKING LOT SUMMARY =====");
        System.out.println("Parking Lot: " + parkingLot.getLotId());
        System.out.println("Total Revenue: Rs." + parkingLot.getEarningPot());
        System.out.println("Active Tickets: " + parkingLot.getActiveTickets().size());
    }

    private static Floor createFloor(String floorId) {

        Floor floor = new Floor(floorId);

        floor.addSpot(new ParkingSpot(
                floorId + "-S1", SpotType.SMALL));

        floor.addSpot(new ParkingSpot(
                floorId + "-S2", SpotType.SMALL));

        floor.addSpot(new ParkingSpot(
                floorId + "-S3", SpotType.MEDIUM));

        floor.addSpot(new ParkingSpot(
                floorId + "-S4", SpotType.MEDIUM));

        floor.addSpot(new ParkingSpot(
                floorId + "-S5", SpotType.LARGE));

        floor.addSpot(new ParkingSpot(
                floorId + "-S6", SpotType.LARGE));

        return floor;
    }

    private static void printTicket(Ticket ticket) {

        System.out.printf(
                "Vehicle: %s | Spot: %s | Ticket: %s | Status: %s%n",
                ticket.getVehicle().getVehicleNumber(),
                ticket.getSpot().getSpotId(),
                ticket.getTicketId(),
                ticket.getStatus()
        );
    }

    private static void printPayment(Payment payment) {

        System.out.printf(
                "Ticket: %s | Amount: Rs.%s | Status: %s%n",
                payment.getTicketId(),
                payment.getAmount(),
                payment.getStatus()
        );
    }
}
