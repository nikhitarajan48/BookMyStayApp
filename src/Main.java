import java.util.*;

class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

class Reservation {
    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }
}

class RoomInventory {
    private Map<String, Integer> inventory = new HashMap<>();

    public void addRoom(String type, int count) {
        inventory.put(type, count);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, -1);
    }

    public void reduceAvailability(String type) throws InvalidBookingException {
        int available = getAvailability(type);

        if (available <= 0) {
            throw new InvalidBookingException("No rooms available for type: " + type);
        }

        inventory.put(type, available - 1);
    }

    public boolean isValidRoomType(String type) {
        return inventory.containsKey(type);
    }
}

class BookingValidator {

    public void validate(Reservation r, RoomInventory inventory) throws InvalidBookingException {

        if (r.getGuestName() == null || r.getGuestName().isEmpty()) {
            throw new InvalidBookingException("Guest name cannot be empty");
        }

        if (!inventory.isValidRoomType(r.getRoomType())) {
            throw new InvalidBookingException("Invalid room type: " + r.getRoomType());
        }

        if (inventory.getAvailability(r.getRoomType()) <= 0) {
            throw new InvalidBookingException("Room not available: " + r.getRoomType());
        }
    }
}

class BookingService {
    private RoomInventory inventory;
    private int idCounter = 1;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void bookRoom(Reservation r) {
        BookingValidator validator = new BookingValidator();

        try {
            validator.validate(r, inventory);

            String roomId = r.getRoomType().replaceAll(" ", "").toUpperCase() + "-" + (idCounter++);

            inventory.reduceAvailability(r.getRoomType());

            System.out.println("Booking Confirmed:");
            System.out.println("Guest: " + r.getGuestName());
            System.out.println("Room Type: " + r.getRoomType());
            System.out.println("Room ID: " + roomId);
            System.out.println();

        } catch (InvalidBookingException e) {
            System.out.println("Booking Failed:");
            System.out.println(e.getMessage());
            System.out.println();
        }
    }
}

public class Main {

    public static void main(String[] args) {

        RoomInventory inventory = new RoomInventory();
        inventory.addRoom("Single Room", 1);
        inventory.addRoom("Double Room", 0);

        BookingService bookingService = new BookingService(inventory);

        bookingService.bookRoom(new Reservation("Alice", "Single Room"));
        bookingService.bookRoom(new Reservation("", "Single Room"));
        bookingService.bookRoom(new Reservation("Bob", "Suite Room"));
        bookingService.bookRoom(new Reservation("Charlie", "Double Room"));
    }
}
