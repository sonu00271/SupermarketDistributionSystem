import java.util.HashMap;

public class Store {

    String storeName;

    HashMap<String, Integer> inventory = new HashMap<>();

    public Store(String storeName) {
        this.storeName = storeName;
    }

    // Receive products from a distribution centre
    public void receiveStock(String productCode, int quantity) {

        if (quantity <= 0) {
            System.out.println("Invalid delivery quantity.");
            return;
        }

        int currentStock = inventory.getOrDefault(productCode, 0);

        inventory.put(productCode, currentStock + quantity);

        System.out.println(quantity + " units delivered to " + storeName);
    }

    // Display the store's stock
    public void displayStock(String productCode) {

        int quantity = inventory.getOrDefault(productCode, 0);

        System.out.println(
            productCode + " stock at " + storeName + ": " + quantity
        );
    }
}