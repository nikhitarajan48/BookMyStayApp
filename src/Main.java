import java.util.*;

class AddOnService {
    private String name;
    private double price;

    public AddOnService(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}

class AddOnServiceManager {
    private Map<String, List<AddOnService>> serviceMap = new HashMap<>();

    public void addService(String reservationId, AddOnService service) {
        serviceMap.putIfAbsent(reservationId, new ArrayList<>());
        serviceMap.get(reservationId).add(service);
    }

    public List<AddOnService> getServices(String reservationId) {
        return serviceMap.getOrDefault(reservationId, new ArrayList<>());
    }

    public double calculateTotalCost(String reservationId) {
        double total = 0;
        for (AddOnService service : getServices(reservationId)) {
            total += service.getPrice();
        }
        return total;
    }

    public void displayServices(String reservationId) {
        List<AddOnService> services = getServices(reservationId);

        System.out.println("Services for Reservation: " + reservationId);

        for (AddOnService s : services) {
            System.out.println("- " + s.getName() + " : " + s.getPrice());
        }

        System.out.println("Total Add-On Cost: " + calculateTotalCost(reservationId));
        System.out.println();
    }
}

public class Main {

    public static void main(String[] args) {

        String reservationId1 = "SINGLEROOM-1";
        String reservationId2 = "DOUBLEROOM-2";

        AddOnService wifi = new AddOnService("WiFi", 200);
        AddOnService breakfast = new AddOnService("Breakfast", 500);
        AddOnService spa = new AddOnService("Spa", 1500);

        AddOnServiceManager manager = new AddOnServiceManager();

        manager.addService(reservationId1, wifi);
        manager.addService(reservationId1, breakfast);

        manager.addService(reservationId2, spa);

        manager.displayServices(reservationId1);
        manager.displayServices(reservationId2);
    }
}
