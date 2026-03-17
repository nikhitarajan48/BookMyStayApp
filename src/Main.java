import java.util.*;

class Reservation {
    private String guestName;
    private String roomType;
    private String reservationId;

    public Reservation(String guestName, String roomType, String reservationId) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.reservationId = reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public String getReservationId() {
        return reservationId;
    }
}

class RoomInventory {
    private Map<String, Integer> inventory = new HashMap<>();

    public void addRoom(String type, int count) {
        inventory.put(type, count);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    public void increaseAvailability(String type) {
        inventory.put(type, getAvailability(type) + 1);
    }

    public void reduceAvailability(String type) throws Exception {
        int available = getAvailability(type);
        if (available <= 0) {
            throw new Exception("No rooms available for type: " + type);
        }
        inventory.put(type, available - 1);
    }

    public boolean isValidRoomType(String type) {
        return inventory.containsKey(type);
    }
}

class BookingHistory {
    private Map<String, Reservation> activeReservations = new HashMap<>();
    private Stack<String> cancelledRoomIds = new Stack<>();

    public void addReservation(Reservation r) {
        activeReservations.put(r.getReservationId(), r);
    }

    public boolean exists(String reservationId) {
        return activeReservations.containsKey(reservationId);
    }

    public Reservation removeReservation(String reservationId) {
        if (exists(reservationId)) {
            cancelledRoomIds.push(reservationId);
            return activeReservations.remove(reservationId);
        }
        return null;
    }

    public Collection<Reservation> getAllReservations() {
        return activeReservations.values();
    }

    public Stack<String> getCancelledRoomIds() {
        return cancelledRoomIds;
    }
}

class CancellationService {
    private RoomInventory inventory;
    private BookingHistory history;

    public CancellationService(RoomInventory inventory, BookingHistory history) {
        this.inventory = inventory;
        this.history = history;
    }

    public void cancelReservation(String reservationId) {
        if (!history.exists(reservationId)) {
            System.out.println("Cancellation Failed: Reservation not found or already cancelled: " + reservationId);
            System.out.println();
            return;
        }

        Reservation r = history.removeReservation(reservationId);

        inventory.increaseAvailability(r.getRoomType());

        System.out.println("Cancellation Successful:");
        System.out.println("Reservation ID: " + r.getReservationId());
        System.out.println("Guest: " + r.getGuestName());
        System.out.println("Room Type: " + r.getRoomType());
        System.out.println();
    }
}

public class Main {

    public static void main(String[] args) throws Exception {

        RoomInventory inventory = new RoomInventory();
        inventory.addRoom("Single Room", 2);
        inventory.addRoom("Double Room", 1);

        BookingHistory history = new BookingHistory();

        Reservation r1 = new Reservation("Alice", "Single Room", "SINGLEROOM-1");
        Reservation r2 = new Reservation("Bob", "Double Room", "DOUBLEROOM-2");

        history.addReservation(r1);
        history.addReservation(r2);

        CancellationService cancellationService = new CancellationService(inventory, history);

        // Attempt valid cancellation
        cancellationService.cancelReservation("SINGLEROOM-1");

        // Attempt invalid cancellation (already cancelled)
        cancellationService.cancelReservation("SINGLEROOM-1");

        // Attempt cancellation for a non-existent reservation
        cancellationService.cancelReservation("SINGLEROOM-99");

        // Inventory check after cancellations
        System.out.println("Inventory After Cancellations:");
        System.out.println("Single Room: " + inventory.getAvailability("Single Room"));
        System.out.println("Double Room: " + inventory.getAvailability("Double Room"));
    }
}
