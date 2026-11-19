
import java.util.HashMap;
import java.util.Map;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.ArrayList;

public class Store {

    String storeName;

    // Stores product codes and their stock quantities
    HashMap<String, Integer> inventory = new HashMap<>();

    private static final Path STORE_INVENTORY_FILE =
            Paths.get("store_inventory.txt");

    public Store(String storeName) {
        this.storeName = storeName;
    }

    // Receive products from a distribution centre
    public void receiveStock(String productCode, int quantity) {

        if (productCode == null || productCode.trim().isEmpty()) {
            System.out.println("Invalid product code.");
            return;
        }

        if (quantity <= 0) {
            System.out.println("Invalid delivery quantity.");
            return;
        }

        int currentStock = inventory.getOrDefault(productCode, 0);
        inventory.put(productCode, currentStock + quantity);

        System.out.println(quantity + " units delivered to " + storeName);
    }

    // Get current stock of a product
    public int getStock(String productCode) {
        return inventory.getOrDefault(productCode, 0);
    }

    // Check whether the store has enough stock
    public boolean hasEnoughStock(String productCode, int quantity) {
        if (quantity <= 0) {
            return false;
        }

        return getStock(productCode) >= quantity;
    }

    // Remove stock from the store
    public boolean removeStock(String productCode, int quantity) {

        if (quantity <= 0) {
            System.out.println("Invalid quantity.");
            return false;
        }

        int currentStock = getStock(productCode);

        if (quantity > currentStock) {
            System.out.println("Not enough stock in " + storeName);
            return false;
        }

        inventory.put(productCode, currentStock - quantity);

        System.out.println(quantity + " units removed from " + storeName);
        return true;
    }

    // Display stock of one product
    public void displayStock(String productCode) {
        int quantity = getStock(productCode);

        System.out.println(
                productCode + " stock at " + storeName + ": " + quantity
        );
    }

    // Display all products held by the store
    public void displayAllStock() {

        System.out.println("\nSTORE INVENTORY: " + storeName);

        if (inventory.isEmpty()) {
            System.out.println("No stock available.");
            return;
        }

        for (Map.Entry<String, Integer> item : inventory.entrySet()) {
            System.out.println(
                    item.getKey() + " : " + item.getValue() + " units"
            );
        }
    }

    // Save all store inventories to a file
    public static void saveAllStoreInventories(List<Store> stores) {

        List<String> lines = new ArrayList<>();

        for (Store store : stores) {
            for (Map.Entry<String, Integer> item :
                    store.inventory.entrySet()) {

                lines.add(
                        store.storeName + "|" +
                        item.getKey() + "|" +
                        item.getValue()
                );
            }
        }

        try {
            Files.write(STORE_INVENTORY_FILE, lines);
            System.out.println("Store inventories saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving store inventories: "
                    + e.getMessage());
        }
    }

    // Load saved store inventories from a file
    public static void loadAllStoreInventories(List<Store> stores) {

        if (!Files.exists(STORE_INVENTORY_FILE)) {
            System.out.println("No previous store inventory found.");
            return;
        }

        try {
            List<String> lines = Files.readAllLines(STORE_INVENTORY_FILE);

            for (String line : lines) {

                String[] parts = line.split("\\|");

                if (parts.length != 3) {
                    continue;
                }

                String storeName = parts[0];
                String productCode = parts[1];

                try {
                    int quantity = Integer.parseInt(parts[2]);

                    for (Store store : stores) {
                        if (store.storeName.equalsIgnoreCase(storeName)) {
                            if (quantity >= 0) {
                                store.inventory.put(productCode, quantity);
                            }
                            break;
                        }
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Skipping invalid inventory quantity.");
                }
            }

            System.out.println("Store inventories loaded successfully.");

        } catch (IOException e) {
            System.out.println("Error loading store inventories: "
                    + e.getMessage());
        }
    }
}
