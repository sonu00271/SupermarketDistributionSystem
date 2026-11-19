
public class ReplenishmentRequest {

    String requestId;
    Store store;
    String productCode;
    int quantity;

    int currentStock;
    int expectedDemand;
    int daysUntilDeadline;

    public ReplenishmentRequest(
            String requestId,
            Store store,
            String productCode,
            int quantity,
            int currentStock,
            int expectedDemand,
            int daysUntilDeadline) {

        this.requestId = requestId;
        this.store = store;
        this.productCode = productCode;
        this.quantity = quantity;
        this.currentStock = currentStock;
        this.expectedDemand = expectedDemand;
        this.daysUntilDeadline = daysUntilDeadline;
    }

    // Calculate how urgently the store needs stock
    public int calculateUrgencyScore() {

        int shortage = Math.max(0, expectedDemand - currentStock);

        int deadlineUrgency =
                Math.max(0, 7 - daysUntilDeadline) * 10;

        return (shortage * 2) + deadlineUrgency;
    }

    // Update current stock
    public void updateCurrentStock(int newStock) {

        if (newStock >= 0) {
            currentStock = newStock;
        }
    }

    // Update expected demand
    public void updateExpectedDemand(int newDemand) {

        if (newDemand >= 0) {
            expectedDemand = newDemand;
        }
    }

    // Update delivery deadline
    public void updateDeadline(int newDays) {

        if (newDays >= 0) {
            daysUntilDeadline = newDays;
        }
    }

    // Display request details
    public void displayRequest() {

        System.out.println("Request ID: " + requestId);
        System.out.println("Store: " + store.storeName);
        System.out.println("Product: " + productCode);
        System.out.println("Requested quantity: " + quantity);
        System.out.println("Current stock: " + currentStock);
        System.out.println("Expected demand: " + expectedDemand);
        System.out.println("Days until deadline: " + daysUntilDeadline);
        System.out.println("Urgency score: " + calculateUrgencyScore());
    }
}
