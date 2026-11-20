
public class Product {

    String productCode;
    String productName;
    String category;
    String supplierName;
    double price;
    int stockQuantity;
    int expectedDemand;

    // Constructor with supplier information
    public Product(String productCode, String productName,
                   String category, String supplierName,
                   double price, int stockQuantity,
                   int expectedDemand) {

        this.productCode = productCode;
        this.productName = productName;
        this.category = category;
        this.supplierName = supplierName;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.expectedDemand = expectedDemand;
    }

    // Old constructor kept for compatibility
    public Product(String productCode, String productName,
                   String category, double price,
                   int stockQuantity, int expectedDemand) {

        this(productCode, productName, category,
             "Not specified", price, stockQuantity,
             expectedDemand);
    }

    public void addStock(int quantity) {

        if (quantity > 0) {
            stockQuantity += quantity;
            System.out.println(quantity + " units added successfully.");
        } else {
            System.out.println("Please enter a valid quantity.");
        }
    }

    public void removeStock(int quantity) {

        if (quantity <= 0) {
            System.out.println("Please enter a valid quantity.");
        } else if (quantity <= stockQuantity) {
            stockQuantity -= quantity;
            System.out.println(quantity + " units removed successfully.");
        } else {
            System.out.println("Not enough stock available.");
        }
    }

    public void displayProduct() {

        System.out.println("Product Code: " + productCode);
        System.out.println("Product Name: " + productName);
        System.out.println("Category: " + category);
        System.out.println("Supplier: " + supplierName);
        System.out.println("Price: £" + price);
        System.out.println("Stock: " + stockQuantity);
        System.out.println("Expected Demand: " + expectedDemand);
    }
}
