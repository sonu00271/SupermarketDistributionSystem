
import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // CREATE PRODUCTS
        ArrayList<Product> products = new ArrayList<>();

        products.add(new Product("P001", 
        "Milk", "Dairy", 1.75, 50, 70));
        products.add(new Product("P002", "Bread", "Bakery", 1.20, 15, 90));
        products.add(new Product("P003", "Rice", "Grains", 2.50, 30, 40));
        products.add(new Product("P004", "Cheese", "Dairy", 3.00, 10, 25));

        // CREATE DISTRIBUTION CENTRES
        DistributionCentre centre =
                new DistributionCentre("London Distribution Centre");

        DistributionCentre centre2 =
                new DistributionCentre("Manchester Distribution Centre");

        // INITIAL STOCK IN LONDON
        centre.addStock("P001", 50);
        centre.addStock("P002", 15);
        centre.addStock("P003", 30);
        centre.addStock("P004", 10);

        // INITIAL STOCK IN MANCHESTER
        centre2.addStock("P001", 100);
        centre2.addStock("P002", 60);
        centre2.addStock("P004", 40);

        // ADD A NEW PRODUCT
        System.out.println("\nADD NEW PRODUCT");
        System.out.print("Would you like to add a new product? (yes/no): ");

        String addChoice = scanner.nextLine();

        if (addChoice.equalsIgnoreCase("yes")) {

            System.out.print("Enter product code: ");
            String newCode = scanner.nextLine();

            boolean duplicateCode = false;

            for (Product product : products) {
                if (product.productCode.equalsIgnoreCase(newCode)) {
                    duplicateCode = true;
                    break;
                }
            }

            if (duplicateCode || newCode.trim().isEmpty()) {

                System.out.println("Invalid or duplicate product code.");

            } else {

                System.out.print("Enter product name: ");
                String newName = scanner.nextLine();

                System.out.print("Enter product category: ");
                String newCategory = scanner.nextLine();

                System.out.print("Enter product price: ");
                double newPrice = scanner.nextDouble();

                System.out.print("Enter initial stock quantity: ");
                int newStock = scanner.nextInt();

                System.out.print("Enter expected demand: ");
                int newDemand = scanner.nextInt();
                scanner.nextLine();

                if (newName.trim().isEmpty()
                        || newCategory.trim().isEmpty()
                        || newPrice < 0
                        || newStock < 0
                        || newDemand < 0) {

                    System.out.println("Invalid product details.");

                } else {

                    Product newProduct = new Product(
                            newCode,
                            newName,
                            newCategory,
                            newPrice,
                            newStock,
                            newDemand
                    );

                    products.add(newProduct);

                    if (newStock > 0) {
                        centre.addStock(newCode, newStock);
                    }

                    System.out.println("New product added successfully!");
                    newProduct.displayProduct();
                }
            }

        } else {

            System.out.println("No new product added.");
        }

        // DISTRIBUTION CENTRE PRODUCT SEARCH
        System.out.println("\nDISTRIBUTION CENTRE PRODUCT SEARCH");
        System.out.print("Enter product code to search: ");

        String dcSearchCode = scanner.nextLine();

        int londonStock = centre.getAvailableStock(dcSearchCode);
        int manchesterStock = centre2.getAvailableStock(dcSearchCode);

        if (londonStock > 0) {
            System.out.println(
                    "London Distribution Centre has "
                    + londonStock + " units of " + dcSearchCode);
        }

        if (manchesterStock > 0) {
            System.out.println(
                    "Manchester Distribution Centre has "
                    + manchesterStock + " units of " + dcSearchCode);
        }

        if (londonStock == 0 && manchesterStock == 0) {
            System.out.println("Product not found in either distribution centre.");
        }

        // PRODUCT SEARCH
        System.out.println("\nPRODUCT SEARCH");
        System.out.print("Enter product code: ");

        String searchCode = scanner.nextLine();

        boolean productFound = false;

        for (Product product : products) {

            if (product.productCode.equalsIgnoreCase(searchCode)) {

                productFound = true;

                System.out.println("Product found:");
                System.out.println();

                displayProductWithTotalStock(product, centre, centre2);
                break;
            }
        }

        if (!productFound) {
            System.out.println("Product not found.");
        }

        // LOW STOCK SEARCH
        System.out.println("\nLOW STOCK PRODUCTS");
        System.out.print("Enter low-stock threshold: ");

        int threshold = scanner.nextInt();
        scanner.nextLine();

        for (Product product : products) {

            int londonLowStock =
                    centre.getAvailableStock(product.productCode);

            int manchesterLowStock =
                    centre2.getAvailableStock(product.productCode);

            int totalLowStock =
                    londonLowStock + manchesterLowStock;

            if (totalLowStock < threshold) {

                System.out.println();
                System.out.println("Product Code: " + product.productCode);
                System.out.println("Product Name: " + product.productName);
                System.out.println("London Stock: " + londonLowStock);
                System.out.println("Manchester Stock: " + manchesterLowStock);
                System.out.println("Total Stock: " + totalLowStock);
            }
        }

        // CATEGORY SEARCH
        System.out.println("\nCATEGORY SEARCH");
        System.out.print("Enter category to search: ");

        String categorySearch = scanner.nextLine();

        boolean categoryFound = false;

        for (Product product : products) {

            if (product.category.equalsIgnoreCase(categorySearch)) {

                categoryFound = true;

                displayProductWithTotalStock(product, centre, centre2);
                System.out.println();
            }
        }

        if (!categoryFound) {
            System.out.println("No products found in this category.");
        }

        // EXPECTED DEMAND SEARCH
        System.out.println("\nEXPECTED DEMAND SEARCH");
        System.out.print("Enter minimum expected demand: ");

        int minimumDemand = scanner.nextInt();
        scanner.nextLine();

        for (Product product : products) {

            if (product.expectedDemand >= minimumDemand) {

                System.out.println(
                        product.productName
                        + " - Expected Demand: "
                        + product.expectedDemand);
            }
        }

        // PRICE-BASED PRODUCT SEARCH
        System.out.println("\nPRICE-BASED PRODUCT SEARCH");
        System.out.print("Enter maximum product price: ");

        double maximumPrice = scanner.nextDouble();
        scanner.nextLine();

        for (Product product : products) {

            if (product.price <= maximumPrice) {

                System.out.println(
                        product.productName
                        + " - Price: £" + product.price);
            }
        }

        // DYNAMIC STOCK UPDATE
        System.out.println("\nDYNAMIC STOCK UPDATE");

        for (Product product : products) {

            if (product.productCode.equals("P003")) {

                product.addStock(25);
                centre.addStock("P003", 25);

                System.out.println(
                        "Updated Rice stock: "
                        + centre.getAvailableStock("P003"));
            }
        }

        // PRODUCTS RANKED BY EXPECTED DEMAND
        System.out.println("\nPRODUCTS RANKED BY EXPECTED DEMAND");

        ArrayList<Product> demandRanking =
                new ArrayList<>(products);

        // BUBBLE SORT - HIGHEST DEMAND FIRST
        for (int i = 0; i < demandRanking.size() - 1; i++) {

            for (int j = 0; j < demandRanking.size() - i - 1; j++) {

                if (demandRanking.get(j).expectedDemand
                        < demandRanking.get(j + 1).expectedDemand) {

                    Product temporary = demandRanking.get(j);

                    demandRanking.set(j, demandRanking.get(j + 1));

                    demandRanking.set(j + 1, temporary);
                }
            }
        }

        for (Product product : demandRanking) {

            System.out.println(
                    product.productName
                    + " - Expected Demand: "
                    + product.expectedDemand);
        }

        // PRODUCTS SORTED BY PRICE
        System.out.println("\nPRODUCTS SORTED BY PRICE");

        // BUBBLE SORT - LOWEST PRICE FIRST
        for (int i = 0; i < products.size() - 1; i++) {

            for (int j = 0; j < products.size() - i - 1; j++) {

                if (products.get(j).price
                        > products.get(j + 1).price) {

                    Product temporary = products.get(j);

                    products.set(j, products.get(j + 1));

                    products.set(j + 1, temporary);
                }
            }
        }

        for (Product product : products) {

            System.out.println(
                    product.productName
                    + " - Price: £" + product.price);
        }

        // LOAD REGISTERED STORES
        ArrayList<Store> stores = loadStores();

        // CREATE STORES FOR REPLENISHMENT REQUESTS
        Store eltham = new Store("Eltham Supermarket");
        Store greenwich = new Store("Greenwich Supermarket");
        Store lewisham = new Store("Lewisham Supermarket");

        // CREATE REPLENISHMENT REQUESTS
        PriorityQueue<ReplenishmentRequest> requestQueue =
                new PriorityQueue<>(
                        Comparator.comparingInt(
                                ReplenishmentRequest::calculateUrgencyScore
                        ).reversed()
                );

        requestQueue.add(new ReplenishmentRequest(
                "R001", eltham, "P001", 20, 5, 40, 5));

        requestQueue.add(new ReplenishmentRequest(
                "R002", greenwich, "P001", 30, 2, 50, 1));

        requestQueue.add(new ReplenishmentRequest(
                "R003", lewisham, "P001", 120, 20, 30, 3));

        // PENDING REQUESTS
        ArrayList<ReplenishmentRequest> pendingRequests =
                new ArrayList<>();

        // PROCESS REPLENISHMENT REQUESTS
        System.out.println("\nPROCESSING REPLENISHMENT REQUESTS");

        while (!requestQueue.isEmpty()) {

            ReplenishmentRequest request = requestQueue.poll();

            System.out.println(
                    "\nProcessing request: " + request.requestId);

            request.displayRequest();

            int needed = request.quantity;

            // ALLOCATE FROM LONDON FIRST
            int allocatedFromLondon = Math.min(
                    centre.getAvailableStock(request.productCode),
                    needed
            );

            if (allocatedFromLondon > 0) {

                centre.removeStock(
                        request.productCode,
                        allocatedFromLondon
                );
            }

            int stillNeeded = needed - allocatedFromLondon;

            // ALLOCATE REMAINING STOCK FROM MANCHESTER
            int allocatedFromManchester = Math.min(
                    centre2.getAvailableStock(request.productCode),
                    stillNeeded
            );

            if (allocatedFromManchester > 0) {

                centre2.removeStock(
                        request.productCode,
                        allocatedFromManchester
                );
            }

            int totalAllocated =
                    allocatedFromLondon + allocatedFromManchester;

            int remaining = needed - totalAllocated;

            System.out.println("Requested: " + needed);

            System.out.println(
                    "Allocated from London: " + allocatedFromLondon);

            System.out.println(
                    "Allocated from Manchester: "
                    + allocatedFromManchester);

            System.out.println("Total allocated: " + totalAllocated);

            if (remaining == 0) {

                System.out.println("Request fully allocated.");

            } else {

                System.out.println(
                        "Partial allocation: stock is insufficient.");

                System.out.println(
                        "Unfulfilled quantity: " + remaining);
            }

            if (totalAllocated > 0) {

                request.store.receiveStock(
                        request.productCode,
                        totalAllocated
                );
            }

            // SAVE REMAINING QUANTITY AS A PENDING REQUEST
            if (remaining > 0) {

                request.quantity = remaining;
                pendingRequests.add(request);
            }
        }

        // NEW STOCK DELIVERY
        System.out.println("\nNEW STOCK DELIVERY");
        centre2.addStock("P001", 20);

        // RETRY PENDING REQUESTS
        System.out.println("\nRETRYING PENDING REQUESTS");

        for (int i = 0; i < pendingRequests.size(); i++) {

            ReplenishmentRequest pending =
                    pendingRequests.get(i);

            System.out.println(
                    "\nRetrying request: " + pending.requestId);

            int needed = pending.quantity;

            int retryFromLondon = Math.min(
                    centre.getAvailableStock(pending.productCode),
                    needed
            );

            if (retryFromLondon > 0) {

                centre.removeStock(
                        pending.productCode,
                        retryFromLondon
                );
            }

            int stillNeeded = needed - retryFromLondon;

            int retryFromManchester = Math.min(
                    centre2.getAvailableStock(pending.productCode),
                    stillNeeded
            );

            if (retryFromManchester > 0) {

                centre2.removeStock(
                        pending.productCode,
                        retryFromManchester
                );
            }

            int retryTotal =
                    retryFromLondon + retryFromManchester;

            int remaining = needed - retryTotal;

            System.out.println(
                    "Allocated from London: " + retryFromLondon);

            System.out.println(
                    "Allocated from Manchester: "
                    + retryFromManchester);

            if (retryTotal > 0) {

                pending.store.receiveStock(
                        pending.productCode,
                        retryTotal
                );
            }

            if (remaining == 0) {

                pendingRequests.remove(i);
                i--;

                System.out.println(
                        "Pending request fully fulfilled.");

            } else {

                pending.quantity = remaining;

                System.out.println(
                        "Still pending: " + remaining + " units.");
            }
        }

        // DISPLAY PENDING REQUESTS
        System.out.println("\nPENDING REPLENISHMENT REQUESTS");
        System.out.println("--------------------------");

        if (pendingRequests.isEmpty()) {

            System.out.println("No pending requests.");

        } else {

            for (ReplenishmentRequest pending : pendingRequests) {

                System.out.println(
                        "Request ID: " + pending.requestId);

                System.out.println(
                        "Store: " + pending.store.storeName);

                System.out.println(
                        "Product: " + pending.productCode);

                System.out.println(
                        "Remaining quantity: " + pending.quantity);
            }
        }

        // DISPLAY FINAL INVENTORY
        centre.displayInventory();
        centre2.displayInventory();

        // FINAL PRODUCT CATALOGUE
        System.out.println("\nFINAL PRODUCT CATALOGUE");

        for (Product product : products) {

            displayProductWithTotalStock(
                    product, centre, centre2);
        }

        // REMOVE PRODUCT
        System.out.println("\nREMOVE PRODUCT");
        System.out.print("Would you like to remove a product? (yes/no): ");

        String removeChoice = scanner.nextLine();

        if (removeChoice.equalsIgnoreCase("yes")) {

            System.out.print("Enter product code to remove: ");

            String removeCode = scanner.nextLine();

            Product productToRemove = null;

            for (Product product : products) {

                if (product.productCode.equalsIgnoreCase(removeCode)) {

                    productToRemove = product;
                    break;
                }
            }

            if (productToRemove != null) {

                products.remove(productToRemove);

                centre.inventory.remove(removeCode);
                centre2.inventory.remove(removeCode);

                System.out.println(
                        productToRemove.productName
                        + " (" + productToRemove.productCode
                        + ") has been removed successfully.");

            } else {

                System.out.println("Product not found.");
            }

        } else {

            System.out.println("No product removed.");
        }

        // STORE MANAGEMENT MENU
        System.out.println("\nSTORE MANAGEMENT");
        System.out.println("1. Add a new store");
        System.out.println("2. Display all stores");
        System.out.println("3. Search for a store");
        System.out.println("4. Remove a store");
        System.out.print("Choose an option: ");

        int storeChoice = scanner.nextInt();
        scanner.nextLine();

        switch (storeChoice) {

            case 1:

                System.out.print("Enter new store name: ");
                String newStoreName = scanner.nextLine();

                boolean storeExists = false;

                for (Store store : stores) {

                    if (store.storeName.equalsIgnoreCase(newStoreName)) {
                        storeExists = true;
                        break;
                    }
                }

                if (newStoreName.trim().isEmpty()) {

                    System.out.println("Store name cannot be empty.");

                } else if (storeExists) {

                    System.out.println("This store already exists.");

                } else {

                    Store newStore = new Store(newStoreName);
                    stores.add(newStore);
                    saveStores(stores);

                    System.out.println(
                            "New store added successfully.");
                }

                break;

            case 2:

                System.out.println("\nREGISTERED STORES");

                if (stores.isEmpty()) {

                    System.out.println("No stores registered.");

                } else {

                    for (Store store : stores) {
                        System.out.println(store.storeName);
                    }
                }

                break;

            case 3:

                System.out.print("Enter store name to search: ");
                String searchStoreName = scanner.nextLine();

                boolean storeFound = false;

                for (Store store : stores) {

                    if (store.storeName.equalsIgnoreCase(searchStoreName)) {

                        System.out.println(
                                "Store found: " + store.storeName);

                        storeFound = true;
                        break;
                    }
                }

                if (!storeFound) {
                    System.out.println("Store not found.");
                }

                break;

            case 4:

                System.out.print("Enter store name to remove: ");
                String removeStoreName = scanner.nextLine();

                Store storeToRemove = null;

                for (Store store : stores) {

                    if (store.storeName.equalsIgnoreCase(removeStoreName)) {

                        storeToRemove = store;
                        break;
                    }
                }

                if (storeToRemove != null) {

                    stores.remove(storeToRemove);
                    saveStores(stores);

                    System.out.println(
                            storeToRemove.storeName
                            + " removed successfully.");

                } else {

                    System.out.println("Store not found.");
                }

                break;

            default:

                System.out.println("Invalid store management option.");
        }

        scanner.close();
    }

    // FILE USED TO SAVE REGISTERED STORE NAMES
    private static final Path STORE_FILE = Paths.get("stores.txt");

    // LOAD STORES FROM THE FILE
    private static ArrayList<Store> loadStores() {

        ArrayList<Store> stores = new ArrayList<>();

        if (Files.exists(STORE_FILE)) {

            try {
                for (String name : Files.readAllLines(STORE_FILE)) {

                    if (!name.trim().isEmpty()) {
                        stores.add(new Store(name.trim()));
                    }
                }

            } catch (IOException e) {
                System.out.println(
                        "Could not load stores: " + e.getMessage());
            }

        } else {

            // ADD DEFAULT STORES WHEN THE FILE DOES NOT EXIST
            stores.add(new Store("Eltham Supermarket"));
            stores.add(new Store("Greenwich Supermarket"));
            stores.add(new Store("Lewisham Supermarket"));

            saveStores(stores);
        }

        return stores;
    }

    // SAVE REGISTERED STORE NAMES TO THE FILE
    private static void saveStores(ArrayList<Store> stores) {

        ArrayList<String> storeNames = new ArrayList<>();

        for (Store store : stores) {
            storeNames.add(store.storeName);
        }

        try {
            Files.write(STORE_FILE, storeNames);
            System.out.println("Store list saved successfully.");

        } catch (IOException e) {
            System.out.println(
                    "Could not save stores: " + e.getMessage());
        }
    }

    // DISPLAY PRODUCT WITH STOCK FROM BOTH CENTRES
    public static void displayProductWithTotalStock(
            Product product,
            DistributionCentre centre,
            DistributionCentre centre2) {

        int londonStock =
                centre.getAvailableStock(product.productCode);

        int manchesterStock =
                centre2.getAvailableStock(product.productCode);

        int totalStock = londonStock + manchesterStock;

        System.out.println("Product Name: " + product.productName);
        System.out.println("Product Code: " + product.productCode);
        System.out.println("Category: " + product.category);
        System.out.println("Price: £" + product.price);
        System.out.println("London Stock: " + londonStock);
        System.out.println("Manchester Stock: " + manchesterStock);
        System.out.println("Total Stock: " + totalStock);
        System.out.println("Expected Demand: " + product.expectedDemand);
    }
}
