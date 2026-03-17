import java.util.*;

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
    private final Map<String, Integer> inventory = new HashMap<>();

    public synchronized void addRoom(String type, int count) {
        inventory.put(type, count);
    }

    public synchronized int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    public synchronized boolean allocateRoom(String type) {
        int available = getAvailability(type);
        if (available > 0) {
            inventory.put(type, available - 1);
            return true;
        }
        return false;
    }

    public synchronized void increaseAvailability(String type) {
        inventory.put(type, getAvailability(type) + 1);
    }
}

class BookingQueue {
    private final Queue<Reservation> queue = new LinkedList<>();

    public synchronized void addRequest(Reservation r) {
        queue.offer(r);
    }

    public synchronized Reservation getNextRequest() {
        return queue.poll();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }
}

class BookingService implements Runnable {
    private final BookingQueue bookingQueue;
    private final RoomInventory inventory;
    private final String threadName;

    public BookingService(BookingQueue bookingQueue, RoomInventory inventory, String threadName) {
        this.bookingQueue = bookingQueue;
        this.inventory = inventory;
        this.threadName = threadName;
    }

    @Override
    public void run() {
        while (true) {
            Reservation r;
            synchronized (bookingQueue) {
                if (bookingQueue.isEmpty()) break;
                r = bookingQueue.getNextRequest();
            }

            boolean success = inventory.allocateRoom(r.getRoomType());

            if (success) {
                System.out.println(threadName + " booked " + r.getRoomType() + " for " + r.getGuestName());
            } else {
                System.out.println(threadName + " failed to book " + r.getRoomType() + " for " + r.getGuestName() + " (Sold Out)");
            }

            try {
                Thread.sleep(50); // Simulate processing delay
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

public class Main {

    public static void main(String[] args) throws InterruptedException {
        RoomInventory inventory = new RoomInventory();
        inventory.addRoom("Single Room", 2);
        inventory.addRoom("Double Room", 1);

        BookingQueue bookingQueue = new BookingQueue();

        bookingQueue.addRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.addRequest(new Reservation("Bob", "Single Room"));
        bookingQueue.addRequest(new Reservation("Charlie", "Double Room"));
        bookingQueue.addRequest(new Reservation("David", "Single Room"));
        bookingQueue.addRequest(new Reservation("Eve", "Double Room"));

        Thread t1 = new Thread(new BookingService(bookingQueue, inventory, "Thread-1"));
        Thread t2 = new Thread(new BookingService(bookingQueue, inventory, "Thread-2"));

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("\nInventory After Booking:");
        System.out.println("Single Room: " + inventory.getAvailability("Single Room"));
        System.out.println("Double Room: " + inventory.getAvailability("Double Room"));
    }
}
