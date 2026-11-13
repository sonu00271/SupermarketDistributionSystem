
import java.util.HashMap;

public class DistributionCentre {

    String centreName;

    // Store product codes and their stock quantities
    HashMap<String, Integer> inventory = new HashMap<>();

    public DistributionCentre(String centreName) {
        this.centreName = centreName;
    }

    // Add stock to the distribution centre
    public void addStock(String productCode, int quantity) {

        if (quantity <= 0) {
            System.out.println("Enter a valid quantity.");
            return;
        }

        int currentStock = inventory.getOrDefault(productCode, 0);

        inventory.put(productCode, currentStock + quantity);

        System.out.println(quantity + " units added to " + centreName);
    }

    // Check available stock
    public int getAvailableStock(String productCode) {
        return inventory.getOrDefault(productCode, 0);
    }

    // Remove stock safely
    public boolean removeStock(String productCode, int quantity) {

        if (quantity <= 0) {
            System.out.println("Enter a valid quantity.");
            return false;
        }

        int availableStock = getAvailableStock(productCode);

        if (quantity > availableStock) {
            System.out.println("Not enough stock available.");
            return false;
        }

        inventory.put(productCode, availableStock - quantity);

        System.out.println(quantity + " units removed from " + centreName);

        return true;
    }

    // Allocate stock to a store
    public int allocateStock(String productCode, int requestedQuantity) {

        if (requestedQuantity <= 0) {
            System.out.println("Invalid requested quantity.");
            return 0;
        }

        int availableStock = getAvailableStock(productCode);

        int allocatedQuantity = Math.min(
            availableStock,
            requestedQuantity
        );

        inventory.put(
            productCode,
            availableStock - allocatedQuantity
        );

        System.out.println("Requested: " + requestedQuantity);
        System.out.println("Allocated: " + allocatedQuantity);

        if (allocatedQuantity < requestedQuantity) {
            System.out.println("Partial allocation: not enough stock.");
        } else {
            System.out.println("Request fully allocated.");
        }

        return allocatedQuantity;
    }

    // Display all stock in the distribution centre
    public void displayInventory() {

        System.out.println("\nINVENTORY AT " + centreName);

        if (inventory.isEmpty()) {
            System.out.println("No stock available.");
            return;
        }

        for (String productCode : inventory.keySet()) {

            System.out.println(
                productCode + " : " + inventory.get(productCode) + " units"
            );
        }
    }
}
