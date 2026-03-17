import java.io.*;
import java.util.*;

class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;
    private String guestName;
    private String roomType;
    private String reservationId;

    public Reservation(String guestName, String roomType, String reservationId) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.reservationId = reservationId;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public String getReservationId() { return reservationId; }
}

class RoomInventory implements Serializable {
    private static final long serialVersionUID = 1L;
    private Map<String, Integer> inventory = new HashMap<>();

    public void addRoom(String type, int count) { inventory.put(type, count); }
    public int getAvailability(String type) { return inventory.getOrDefault(type, 0); }
    public void increaseAvailability(String type) { inventory.put(type, getAvailability(type) + 1); }
    public boolean allocateRoom(String type) {
        int available = getAvailability(type);
        if (available > 0) {
            inventory.put(type, available - 1);
            return true;
        }
        return false;
    }

    public Map<String, Integer> getInventoryMap() { return inventory; }
    public void setInventoryMap(Map<String, Integer> map) { inventory = map; }
}

class BookingHistory implements Serializable {
    private static final long serialVersionUID = 1L;
    private Map<String, Reservation> activeReservations = new HashMap<>();

    public void addReservation(Reservation r) { activeReservations.put(r.getReservationId(), r); }
    public boolean exists(String reservationId) { return activeReservations.containsKey(reservationId); }
    public Reservation removeReservation(String reservationId) { return activeReservations.remove(reservationId); }
    public Collection<Reservation> getAllReservations() { return activeReservations.values(); }

    public Map<String, Reservation> getReservationMap() { return activeReservations; }
    public void setReservationMap(Map<String, Reservation> map) { activeReservations = map; }
}

class PersistenceService {
    private static final String INVENTORY_FILE = "inventory.dat";
    private static final String HISTORY_FILE = "history.dat";

    public static void saveInventory(RoomInventory inventory) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(INVENTORY_FILE))) {
            oos.writeObject(inventory);
            System.out.println("Inventory saved successfully.");
        } catch (IOException e) {
            System.out.println("Failed to save inventory: " + e.getMessage());
        }
    }

    public static RoomInventory loadInventory() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(INVENTORY_FILE))) {
            return (RoomInventory) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No previous inventory found, starting fresh.");
            return new RoomInventory();
        }
    }

    public static void saveHistory(BookingHistory history) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(HISTORY_FILE))) {
            oos.writeObject(history);
            System.out.println("Booking history saved successfully.");
        } catch (IOException e) {
            System.out.println("Failed to save booking history: " + e.getMessage());
        }
    }

    public static BookingHistory loadHistory() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(HISTORY_FILE))) {
            return (BookingHistory) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No previous booking history found, starting fresh.");
            return new BookingHistory();
        }
    }
}

public class Main {

    public static void main(String[] args) {

        // Load previous state
        RoomInventory inventory = PersistenceService.loadInventory();
        BookingHistory history = PersistenceService.loadHistory();

        // Initialize inventory if empty
        if (inventory.getInventoryMap().isEmpty()) {
            inventory.addRoom("Single Room", 2);
            inventory.addRoom("Double Room", 1);
        }

        // Simulate bookings
        Reservation r1 = new Reservation("Alice", "Single Room", "SINGLEROOM-1");
        if (inventory.allocateRoom(r1.getRoomType())) history.addReservation(r1);

        Reservation r2 = new Reservation("Bob", "Double Room", "DOUBLEROOM-1");
        if (inventory.allocateRoom(r2.getRoomType())) history.addReservation(r2);

        // Display current state
        System.out.println("Current Bookings:");
        for (Reservation r : history.getAllReservations()) {
            System.out.println(r.getReservationId() + " - " + r.getGuestName() + " (" + r.getRoomType() + ")");
        }

        System.out.println("\nCurrent Inventory:");
        for (Map.Entry<String, Integer> e : inventory.getInventoryMap().entrySet()) {
            System.out.println(e.getKey() + ": " + e.getValue());
        }

        // Save state before shutdown
        PersistenceService.saveInventory(inventory);
        PersistenceService.saveHistory(history);

        System.out.println("\nSystem state persisted successfully. Restart the app to recover previous state.");
    }
}
