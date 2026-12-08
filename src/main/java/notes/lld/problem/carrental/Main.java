package notes.lld.problem.carrental;

import notes.lld.problem.carrental.enums.*;
import notes.lld.problem.carrental.model.*;
import notes.lld.problem.carrental.strategy.*;

import java.time.LocalDateTime;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Register vehicles
        Vehicle car1 = new Vehicle(
                101, "KA01AB1234", VehicleType.CAR,
                "Hyundai", "i20", "CH101", "EN101",
                1200, VehicleClass.BUDGET, 15000
        );
        Vehicle car2 = new Vehicle(
                102, "KA01AB5678", VehicleType.CAR,
                "BMW", "X5", "CH102", "EN102",
                3000, VehicleClass.LUXURY, 8000
        );
        Vehicle bike1 = new Vehicle(
                103, "KA01CD1234", VehicleType.MOTORCYCLE,
                "Royal Enfield", "Classic 350",
                "CH103", "EN103",
                350, VehicleClass.ORDINARY, 5000
        );

        // 2. Create inventory and stores
        VehicleInventory inventory1 =
                new VehicleInventory(List.of(car1, car2));
        VehicleInventory inventory2 =
                new VehicleInventory(List.of(bike1));
        Store store1 = new Store(
                1,
                new Location(
                        "Whitefield", "Bengaluru",
                        "Karnataka", "560066"),
                inventory1
        );
        Store store2 = new Store(
                2,
                new Location(
                        "Indiranagar", "Bengaluru",
                        "Karnataka", "560038"),
                inventory2
        );

        // 3. Register users
        User user1 = new User(
                1, "Rahul", "DL001");
        User user2 = new User(
                2, "Amit", "DL002");
        CarRentalSystem system = new CarRentalSystem(
                List.of(store1, store2),
                List.of(user1, user2)
        );

        // 4. Search stores and vehicles
        System.out.println("\n===== STORES =====");
        system.getStoresByCity("Bengaluru").forEach(System.out::println);
        Store selectedStore = system.getStore(1);
        System.out.println("\n===== AVAILABLE VEHICLES =====");
        selectedStore.searchVehicle();
        System.out.println("\n===== BUDGET VEHICLES =====");
        selectedStore.searchVehicle(VehicleClass.BUDGET);
        // Fixed timestamps for reproducible testing
        LocalDateTime from = LocalDateTime.of(2027, 1, 10, 10, 0);
        LocalDateTime till = from.plusHours(3);

        // 5. Create an hourly reservation
        System.out.println("\n===== HOURLY RESERVATION =====");
        Reservation reservation1 = selectedStore.reserve(
                101, user1, from, till,
                new HourlyBillingStrategy()
        );
        System.out.println("Reservation created: " + reservation1.getReservationId());

        // 6. Reject overlapping reservation
        System.out.println("\n===== OVERLAPPING RESERVATION =====");
        try {
            selectedStore.reserve(
                    101, user2,
                    from.plusHours(1),
                    till.plusHours(1),
                    new HourlyBillingStrategy()
            );
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        // 7. Allow a non-overlapping reservation
        System.out.println("\n===== FUTURE RESERVATION =====");
        Reservation reservation2 = selectedStore.reserve(
                101, user2,
                till.plusHours(2),
                till.plusHours(5),
                new HourlyBillingStrategy()
        );
        System.out.println("Future reservation created: " + reservation2.getReservationId());

        // 8. Cancel future reservation
        selectedStore.cancel(reservation2.getReservationId());
        System.out.println("Future reservation cancelled");

        // Verify availability after cancellation
        System.out.println("Available after cancellation: " + selectedStore.checkAvailability(
                        101,
                        till.plusHours(2),
                        till.plusHours(5))
        );

        // 9. Pick up the first vehicle
        System.out.println("\n===== VEHICLE PICKUP =====");
        selectedStore.pickup(reservation1.getReservationId());
        System.out.println("Vehicle status: " + car1.getStatus());

        reservation1.getVehicle().drive(200);

        // 10. Return vehicle 30 minutes late
        System.out.println("\n===== VEHICLE RETURN =====");
        Bill bill1 = selectedStore.submit(reservation1.getReservationId(), till.plusMinutes(30));
        System.out.println("Vehicle status: " + car1.getStatus());

        // 11. Pay using UPI
        System.out.println("\n===== UPI PAYMENT =====");
        selectedStore.pay(bill1, PaymentType.UPI);

        // 12. Reject duplicate payment
        System.out.println("\n===== DUPLICATE PAYMENT =====");
        try {
            selectedStore.pay(bill1, PaymentType.CASH);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        // 13. Create a daily reservation
        System.out.println("\n===== DAILY RESERVATION =====");
        LocalDateTime dailyFrom = from.plusDays(1);
        LocalDateTime dailyTill = dailyFrom.plusDays(2);
        Reservation reservation3 = selectedStore.reserve(
                102, user2,
                dailyFrom, dailyTill,
                new DailyBillingStrategy()
        );
        selectedStore.pickup(reservation3.getReservationId());
        reservation3.getVehicle().drive(350);
        Bill bill2 = selectedStore.submit(reservation3.getReservationId(), dailyTill);

        // 14. Pay using cash
        System.out.println("\n===== CASH PAYMENT =====");
        selectedStore.pay(bill2, PaymentType.CASH);

        // 15. Final inventory status
        System.out.println("\n===== FINAL INVENTORY =====");
        selectedStore.searchVehicle();
        System.out.println("\n===== SIMULATION COMPLETED =====");
    }
}