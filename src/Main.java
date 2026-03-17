abstract class Room {
    private int beds;
    private double size;
    private double price;

    public Room(int beds, double size, double price) {
        this.beds = beds;
        this.size = size;
        this.price = price;
    }

    public int getBeds() {
        return beds;
    }

    public double getSize() {
        return size;
    }

    public double getPrice() {
        return price;
    }

    public abstract String getRoomType();
}

class SingleRoom extends Room {
    public SingleRoom() {
        super(1, 200, 1000);
    }

    public String getRoomType() {
        return "Single Room";
    }
}

class DoubleRoom extends Room {
    public DoubleRoom() {
        super(2, 350, 1800);
    }

    public String getRoomType() {
        return "Double Room";
    }
}

class SuiteRoom extends Room {
    public SuiteRoom() {
        super(3, 600, 3500);
    }

    public String getRoomType() {
        return "Suite Room";
    }
}

public class HotelBookingApp {

    public static void main(String[] args) {

        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        int singleAvailable = 5;
        int doubleAvailable = 3;
        int suiteAvailable = 2;

        System.out.println("Room Type: " + single.getRoomType());
        System.out.println("Beds: " + single.getBeds());
        System.out.println("Size: " + single.getSize());
        System.out.println("Price: " + single.getPrice());
        System.out.println("Available: " + singleAvailable);
        System.out.println();

        System.out.println("Room Type: " + doubleRoom.getRoomType());
        System.out.println("Beds: " + doubleRoom.getBeds());
        System.out.println("Size: " + doubleRoom.getSize());
        System.out.println("Price: " + doubleRoom.getPrice());
        System.out.println("Available: " + doubleAvailable);
        System.out.println();

        System.out.println("Room Type: " + suite.getRoomType());
        System.out.println("Beds: " + suite.getBeds());
        System.out.println("Size: " + suite.getSize());
        System.out.println("Price: " + suite.getPrice());
        System.out.println("Available: " + suiteAvailable);
    }
}
