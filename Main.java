
import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    private static final Path PRODUCT_FILE = Paths.get("products.txt");
    private static final Path INVENTORY_FILE = Paths.get("inventory.txt");
    private static final Path STORE_FILE = Paths.get("stores.txt");
    private static final Path PENDING_FILE = Paths.get("pending_requests.txt");
    private static final Path REQUEST_COUNTER_FILE = Paths.get("request_counter.txt");

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        ArrayList<Product> products = loadProducts();

        DistributionCentre centre =
                new DistributionCentre("London Distribution Centre");

        DistributionCentre centre2 =
                new DistributionCentre("Manchester Distribution Centre");

        loadInventory(centre, centre2);

        ArrayList<Store> stores = loadStores();

        Store.loadAllStoreInventories(stores);

        // ADD NEW PRODUCT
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

            if (duplicateCode || newCode.trim().isEmpty()
                    || newCode.contains("|")) {

                System.out.println("Invalid or duplicate product code.");

            } else {

                System.out.print("Enter product name: ");
                String newName = scanner.nextLine();

                System.out.print("Enter product category: ");
                String newCategory = scanner.nextLine();

                System.out.print("Enter supplier name: ");
                String newSupplier = scanner.nextLine();

                double newPrice = readDouble(scanner,
                        "Enter product price: ");

                int newStock = readInt(scanner,
                        "Enter initial stock quantity: ");

                int newDemand = readInt(scanner,
                        "Enter expected demand: ");

                if (newName.trim().isEmpty()
                        || newCategory.trim().isEmpty()
                        || newSupplier.trim().isEmpty()
                        || newName.contains("|")
                        || newCategory.contains("|")
                        || newSupplier.contains("|")
                        || newPrice < 0
                        || newStock < 0
                        || newDemand < 0) {

                    System.out.println("Invalid product details.");

                } else {

                    Product newProduct = new Product(
                            newCode,
                            newName,
                            newCategory,
                            newSupplier,
                            newPrice,
                            newStock,
                            newDemand
                    );

                    products.add(newProduct);
                    saveProducts(products);

                    if (newStock > 0) {
                        centre.addStock(newCode, newStock);
                    }

                    saveInventory(centre, centre2);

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
            System.out.println("London Distribution Centre has "
                    + londonStock + " units of " + dcSearchCode);
        }

        if (manchesterStock > 0) {
            System.out.println("Manchester Distribution Centre has "
                    + manchesterStock + " units of " + dcSearchCode);
        }

        if (londonStock == 0 && manchesterStock == 0) {
            System.out.println(
                    "Product not found in either distribution centre.");
        }

        // PRODUCT SEARCH
        System.out.println("\nPRODUCT SEARCH");
        System.out.print("Enter product code: ");

        String searchCode = scanner.nextLine();

        boolean productFound = false;

        for (Product product : products) {

            if (product.productCode.equalsIgnoreCase(searchCode)) {

                productFound = true;
                displayProductWithTotalStock(product, centre, centre2);
                break;
            }
        }

        if (!productFound) {
            System.out.println("Product not found.");
        }

        // LOW STOCK SEARCH
        System.out.println("\nLOW STOCK PRODUCTS");

        int threshold = readInt(scanner,
                "Enter low-stock threshold: ");

        for (Product product : products) {

            int totalLowStock =
                    centre.getAvailableStock(product.productCode)
                    + centre2.getAvailableStock(product.productCode);

            if (totalLowStock < threshold) {

                System.out.println("\nProduct Code: " + product.productCode);
                System.out.println("Product Name: " + product.productName);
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

        int minimumDemand = readInt(scanner,
                "Enter minimum expected demand: ");

        for (Product product : products) {

            if (product.expectedDemand >= minimumDemand) {

                System.out.println(product.productName
                        + " - Expected Demand: "
                        + product.expectedDemand);
            }
        }

        // PRICE-BASED PRODUCT SEARCH
        System.out.println("\nPRICE-BASED PRODUCT SEARCH");

        double maximumPrice = readDouble(scanner,
                "Enter maximum product price: ");

        for (Product product : products) {

            if (product.price <= maximumPrice) {

                System.out.println(product.productName
                        + " - Price: £" + product.price);
            }
        }

        // DYNAMIC STOCK UPDATE
        System.out.println("\nDYNAMIC STOCK UPDATE");
        System.out.print(
                "Would you like to add 25 units of Rice? (yes/no): ");

        String dynamicChoice = scanner.nextLine();

        if (dynamicChoice.equalsIgnoreCase("yes")) {

            boolean riceFound = false;

            for (Product product : products) {

                if (product.productCode.equalsIgnoreCase("P003")) {

                    riceFound = true;
                    centre.addStock("P003", 25);

                    System.out.println("Rice stock updated.");
                    break;
                }
            }

            if (!riceFound) {
                System.out.println("Rice (P003) is not in the product catalogue.");
            }

            saveInventory(centre, centre2);

        } else {
            System.out.println("No dynamic stock update made.");
        }

        // PRODUCTS RANKED BY EXPECTED DEMAND
        System.out.println("\nPRODUCTS RANKED BY EXPECTED DEMAND");

        ArrayList<Product> demandRanking =
                new ArrayList<>(products);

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

            System.out.println(product.productName
                    + " - Expected Demand: " + product.expectedDemand);
        }

        // DEMAND ANALYSIS
        System.out.println("\n========== DEMAND ANALYSIS ==========");

        int highDemandCount = 0;
        int lowDemandCount = 0;
        int shortageCount = 0;

        // HIGH-DEMAND PRODUCTS
        System.out.println("\nHIGH-DEMAND PRODUCTS (Demand 60 or more)");

        for (Product product : products) {

            if (product.expectedDemand >= 60) {

                highDemandCount++;

                System.out.println(product.productName
                        + " - Expected Demand: "
                        + product.expectedDemand);
            }
        }

        if (highDemandCount == 0) {
            System.out.println("No high-demand products found.");
        }

        // LOW-DEMAND PRODUCTS
        System.out.println("\nLOW-DEMAND PRODUCTS (Demand below 30)");

        for (Product product : products) {

            if (product.expectedDemand < 30) {

                lowDemandCount++;

                System.out.println(product.productName
                        + " - Expected Demand: "
                        + product.expectedDemand);
            }
        }

        if (lowDemandCount == 0) {
            System.out.println("No low-demand products found.");
        }

        // STOCK SHORTAGE ANALYSIS
        System.out.println("\nSTOCK SHORTAGE ANALYSIS");

        for (Product product : products) {

            int totalStock =
                    centre.getAvailableStock(product.productCode)
                    + centre2.getAvailableStock(product.productCode);

            if (totalStock < product.expectedDemand) {

                shortageCount++;

                int shortage =
                        product.expectedDemand - totalStock;

                System.out.println("\nProduct: " + product.productName);
                System.out.println("Available Stock: " + totalStock);
                System.out.println("Expected Demand: "
                        + product.expectedDemand);
                System.out.println("Shortage: " + shortage + " units");
            }
        }

        if (shortageCount == 0) {
            System.out.println("No stock shortages identified.");
        }

        // DEMAND ANALYSIS SUMMARY
        System.out.println("\nDEMAND ANALYSIS SUMMARY");
        System.out.println("High-demand products: " + highDemandCount);
        System.out.println("Low-demand products: " + lowDemandCount);
        System.out.println("Products with stock shortages: "
                + shortageCount);

        // PRODUCTS SORTED BY PRICE
        System.out.println("\nPRODUCTS SORTED BY PRICE");

        ArrayList<Product> priceRanking = new ArrayList<>(products);

        for (int i = 0; i < priceRanking.size() - 1; i++) {

            for (int j = 0; j < priceRanking.size() - i - 1; j++) {

                if (priceRanking.get(j).price
                        > priceRanking.get(j + 1).price) {

                    Product temporary = priceRanking.get(j);
                    priceRanking.set(j, priceRanking.get(j + 1));
                    priceRanking.set(j + 1, temporary);
                }
            }
        }

        for (Product product : priceRanking) {

            System.out.println(product.productName
                    + " - Price: £" + product.price);
        }

        // REPLENISHMENT MANAGEMENT
        System.out.println("\nREPLENISHMENT MANAGEMENT");
        System.out.print(
                "Would you like to create replenishment requests? (yes/no): ");

        String replenishmentChoice = scanner.nextLine();

        if (replenishmentChoice.equalsIgnoreCase("yes")
        || Files.exists(PENDING_FILE)) {

            if (stores.isEmpty() || products.isEmpty()) {

                System.out.println(
                        "You need registered stores and products first.");

            } else {

                PriorityQueue<ReplenishmentRequest> requestQueue =
        new PriorityQueue<>(
                Comparator.comparingInt(
                        ReplenishmentRequest::calculateUrgencyScore
                ).reversed()
                .thenComparingInt(
                        request -> request.daysUntilDeadline
                )
                .thenComparing(
                        Comparator.comparingInt(
                                (ReplenishmentRequest request) ->
                                        Math.max(
                                                0,
                                                request.expectedDemand
                                                        - request.currentStock
                                        )
                        ).reversed()
                )
                .thenComparing(request -> request.requestId)
        );

                // LOAD PREVIOUS PENDING REQUESTS
                ArrayList<ReplenishmentRequest> previousRequests =
                        loadPendingRequests(stores, products);

                requestQueue.addAll(previousRequests);

                System.out.println(previousRequests.size()
                        + " previous pending requests loaded.");

                // LOAD REQUEST COUNTER
                int requestCounter = loadRequestCounter();

                int numberOfRequests = readInt(scanner,
                        "How many requests would you like to create? ");

                if (numberOfRequests < 0) {
                    numberOfRequests = 0;
                }

                for (int i = 0; i < numberOfRequests; i++) {

                    System.out.println("\nCREATE REPLENISHMENT REQUEST");
                    System.out.println("----------------------------");
                    System.out.println("REGISTERED STORES");

                    for (int j = 0; j < stores.size(); j++) {
                        System.out.println((j + 1) + ". "
                                + stores.get(j).storeName);
                    }

                    int storeNumber = readInt(scanner,
                            "Select store number: ");

                    if (storeNumber < 1 || storeNumber > stores.size()) {
                        System.out.println("Invalid store selection.");
                        i--;
                        continue;
                    }

                    Store selectedStore = stores.get(storeNumber - 1);

                    System.out.println("\nAVAILABLE PRODUCTS");

                    for (Product product : products) {
                        System.out.println(product.productCode
                                + " - " + product.productName);
                    }

                    System.out.print("Enter product code: ");
                    String requestedProductCode = scanner.nextLine();

                    Product selectedProduct = null;

                    for (Product product : products) {
                        if (product.productCode.equalsIgnoreCase(
                                requestedProductCode)) {
                            selectedProduct = product;
                            break;
                        }
                    }

                    if (selectedProduct == null) {
                        System.out.println("Product not found.");
                        i--;
                        continue;
                    }

                    int requestedQuantity = readInt(scanner,
                            "Enter requested quantity: ");

                    int currentStoreStock =
                            selectedStore.getStock(
                                    selectedProduct.productCode);

                    System.out.println("Current stock at "
                            + selectedStore.storeName + ": "
                            + currentStoreStock);

                    int expectedDemand = readInt(scanner,
                            "Enter expected demand: ");

                    int daysUntilDeadline = readInt(scanner,
                            "Enter days until deadline: ");

                    if (requestedQuantity <= 0
                            || expectedDemand < 0
                            || daysUntilDeadline < 0) {

                        System.out.println("Invalid request details.");
                        i--;
                        continue;
                    }

                    String requestId = String.format(
                            "R%03d", requestCounter);

                    ReplenishmentRequest request =
                            new ReplenishmentRequest(
                                    requestId,
                                    selectedStore,
                                    selectedProduct.productCode,
                                    requestedQuantity,
                                    currentStoreStock,
                                    expectedDemand,
                                    daysUntilDeadline
                            );

                    requestQueue.add(request);

                    System.out.println("\nRequest created successfully!");
                    request.displayRequest();

                    requestCounter++;

                    saveRequestCounter(requestCounter);
                }

                // UPDATE REPLENISHMENT REQUEST PRIORITY
                System.out.print(
                        "\nWould you like to update a request's priority? (yes/no): ");

                String updateChoice = scanner.nextLine();

                if (updateChoice.equalsIgnoreCase("yes")) {

                    if (requestQueue.isEmpty()) {
                        System.out.println("There are no requests to update.");

                    } else {

                        System.out.println("\nCURRENT REQUESTS");

                        for (ReplenishmentRequest request : requestQueue) {
                            request.displayRequest();
                            System.out.println("----------------------------");
                        }

                        System.out.print("Enter request ID to update: ");
                        String updateId = scanner.nextLine();

                        ReplenishmentRequest selectedRequest = null;

                        for (ReplenishmentRequest request : requestQueue) {

                            if (request.requestId.equalsIgnoreCase(updateId)) {
                                selectedRequest = request;
                                break;
                            }
                        }

                        if (selectedRequest != null) {

                            requestQueue.remove(selectedRequest);

                            int newStock = readInt(scanner,
                                    "Enter updated current stock: ");

                            int newDemand = readInt(scanner,
                                    "Enter updated expected demand: ");

                            int newDeadline = readInt(scanner,
                                    "Enter updated days until deadline: ");

                            if (newStock >= 0
                                    && newDemand >= 0
                                    && newDeadline >= 0) {

                                selectedRequest.updateCurrentStock(newStock);
                                selectedRequest.updateExpectedDemand(newDemand);
                                selectedRequest.updateDeadline(newDeadline);

                                System.out.println(
                                        "\nRequest updated successfully!");

                                selectedRequest.displayRequest();

                            } else {
                                System.out.println(
                                        "Invalid values. Original request details retained.");
                            }

                            requestQueue.add(selectedRequest);

                        } else {

                            System.out.println("Request ID not found.");
                        }
                    }
                }

                // PROCESS REQUESTS
                System.out.println("\nPROCESSING REPLENISHMENT REQUESTS");
                System.out.println("---------------------------------");

                ArrayList<ReplenishmentRequest> pendingRequests =
                        new ArrayList<>();

                while (!requestQueue.isEmpty()) {

                    ReplenishmentRequest request = requestQueue.poll();

                    System.out.println("\nProcessing request: "
                            + request.requestId);

                    request.displayRequest();

                    int needed = request.quantity;

                    // CHECK STOCK IN BOTH DISTRIBUTION CENTRES
                    int londonAvailable =
                            centre.getAvailableStock(request.productCode);

                    int manchesterAvailable =
                            centre2.getAvailableStock(request.productCode);

                    int allocatedFromLondon = 0;
                    int allocatedFromManchester = 0;

                    // USE THE DISTRIBUTION CENTRE WITH MORE STOCK FIRST
                    // IF STOCK IS EQUAL, LONDON IS USED FIRST
                    if (londonAvailable >= manchesterAvailable) {

                        allocatedFromLondon =
                                Math.min(londonAvailable, needed);

                        if (allocatedFromLondon > 0) {
                            centre.removeStock(
                                    request.productCode,
                                    allocatedFromLondon);
                        }

                        int stillNeeded =
                                needed - allocatedFromLondon;

                        allocatedFromManchester =
                                Math.min(manchesterAvailable, stillNeeded);

                        if (allocatedFromManchester > 0) {
                            centre2.removeStock(
                                    request.productCode,
                                    allocatedFromManchester);
                        }

                    } else {

                        allocatedFromManchester =
                                Math.min(manchesterAvailable, needed);

                        if (allocatedFromManchester > 0) {
                            centre2.removeStock(
                                    request.productCode,
                                    allocatedFromManchester);
                        }

                        int stillNeeded =
                                needed - allocatedFromManchester;

                        allocatedFromLondon =
                                Math.min(londonAvailable, stillNeeded);

                        if (allocatedFromLondon > 0) {
                            centre.removeStock(
                                    request.productCode,
                                    allocatedFromLondon);
                        }
                    }

                    int totalAllocated =
                            allocatedFromLondon + allocatedFromManchester;

                    int remaining = needed - totalAllocated;

                    System.out.println("Requested: " + needed);
                    System.out.println("Allocated from London: "
                            + allocatedFromLondon);
                    System.out.println("Allocated from Manchester: "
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
                                request.productCode, totalAllocated);

                        int updatedStoreStock =
                                request.store.getStock(request.productCode);

                        ArrayList<ReplenishmentRequest> requestsToReorder =
                                new ArrayList<>(requestQueue);

                        requestQueue.clear();

                        for (ReplenishmentRequest queuedRequest :
                                requestsToReorder) {

                            if (queuedRequest.store.storeName.equalsIgnoreCase(
                                    request.store.storeName)
                                    && queuedRequest.productCode.equalsIgnoreCase(
                                    request.productCode)) {

                                queuedRequest.updateCurrentStock(
                                        updatedStoreStock);
                            }
                        }

                        requestQueue.addAll(requestsToReorder);
                    }

                    if (remaining > 0) {
                        request.quantity = remaining;
                        pendingRequests.add(request);
                    }
                }

                savePendingRequests(pendingRequests);

                // OPTIONAL NEW STOCK DELIVERY
                if (!pendingRequests.isEmpty()) {

                    System.out.println("\nPENDING REPLENISHMENT REQUESTS");
                    System.out.println("------------------------------");

                    for (ReplenishmentRequest pending : pendingRequests) {
                        System.out.println(pending.requestId
                                + " - " + pending.store.storeName
                                + " - " + pending.productCode
                                + " - Remaining: " + pending.quantity);
                    }

                    System.out.print(
                            "\nWould you like to add new stock to Manchester? (yes/no): ");

                    String deliveryChoice = scanner.hasNextLine()
                             ? scanner.nextLine().trim()
                             : "no";
                    if (deliveryChoice.equalsIgnoreCase("yes")) {

                        System.out.print(
                                "Enter product code for new delivery: ");

                        String deliveryCode = scanner.nextLine();

                        int deliveryQuantity = readInt(scanner,
                                "Enter delivery quantity: ");

                        boolean validProduct = false;

                        for (Product product : products) {
                            if (product.productCode.equalsIgnoreCase(
                                    deliveryCode)) {
                                validProduct = true;
                                break;
                            }
                        }

                        if (validProduct && deliveryQuantity > 0) {

                            centre2.addStock(deliveryCode, deliveryQuantity);

                            System.out.println(
                                    "New stock delivery completed.");

                            System.out.println(
                                    "\nRETRYING PENDING REQUESTS");

                            // RETRY MATCHING REQUESTS IN URGENCY-PRIORITY ORDER
                            PriorityQueue<ReplenishmentRequest> retryQueue =
                                    new PriorityQueue<>(
                                            Comparator.comparingInt(
                                                    ReplenishmentRequest::calculateUrgencyScore
                                            ).reversed()
                                    );

                            for (ReplenishmentRequest pending : pendingRequests) {
                                if (pending.productCode.equalsIgnoreCase(deliveryCode)) {
                                    retryQueue.add(pending);
                                }
                            }

                            while (!retryQueue.isEmpty()) {

                                ReplenishmentRequest pending = retryQueue.poll();

                                int needed = pending.quantity;

                                // CHECK STOCK IN BOTH CENTRES AGAIN
                                int londonAvailable =
                                        centre.getAvailableStock(pending.productCode);

                                int manchesterAvailable =
                                        centre2.getAvailableStock(pending.productCode);

                                int retryFromLondon = 0;
                                int retryFromManchester = 0;

                                // USE THE CENTRE WITH MORE STOCK FIRST
                                if (londonAvailable >= manchesterAvailable) {

                                    retryFromLondon =
                                            Math.min(londonAvailable, needed);

                                    if (retryFromLondon > 0) {
                                        centre.removeStock(
                                                pending.productCode,
                                                retryFromLondon);
                                    }

                                    int stillNeeded = needed - retryFromLondon;

                                    retryFromManchester =
                                            Math.min(manchesterAvailable, stillNeeded);

                                    if (retryFromManchester > 0) {
                                        centre2.removeStock(
                                                pending.productCode,
                                                retryFromManchester);
                                    }

                                } else {

                                    retryFromManchester =
                                            Math.min(manchesterAvailable, needed);

                                    if (retryFromManchester > 0) {
                                        centre2.removeStock(
                                                pending.productCode,
                                                retryFromManchester);
                                    }

                                    int stillNeeded = needed - retryFromManchester;

                                    retryFromLondon =
                                            Math.min(londonAvailable, stillNeeded);

                                    if (retryFromLondon > 0) {
                                        centre.removeStock(
                                                pending.productCode,
                                                retryFromLondon);
                                    }
                                }

                                int retryTotal =
                                        retryFromLondon + retryFromManchester;

                                int remaining = needed - retryTotal;

                                if (retryTotal > 0) {
                                    pending.store.receiveStock(
                                            pending.productCode, retryTotal);

                                    System.out.println(
                                            pending.requestId + " received "
                                            + retryTotal + " units.");
                                }

                                // Update the stock figure used to calculate
                                // urgency for other requests from this store
                                // for the same product.
                                int updatedStoreStock =
                                        pending.store.getStock(pending.productCode);

                                for (ReplenishmentRequest otherPending : pendingRequests) {
                                    if (otherPending.store.storeName.equalsIgnoreCase(
                                                pending.store.storeName)
                                            && otherPending.productCode.equalsIgnoreCase(
                                                pending.productCode)) {
                                        otherPending.updateCurrentStock(
                                                updatedStoreStock);
                                    }
                                }

                                if (remaining == 0) {
                                    System.out.println(
                                            pending.requestId + " fully fulfilled.");
                                    pendingRequests.remove(pending);
                                } else {
                                    pending.quantity = remaining;
                                    System.out.println(
                                            pending.requestId + " still has "
                                            + remaining + " units pending.");
                                }

                                // Rebuild the queue because updated stock may
                                // have changed the urgency scores.
                                ArrayList<ReplenishmentRequest> requestsToReorder =
                                        new ArrayList<>(retryQueue);

                                retryQueue.clear();
                                retryQueue.addAll(requestsToReorder);

                                // A partial allocation means no more stock
                                // remains for this product at either centre.
                                if (remaining > 0) {
                                    break;
                                }
                            }

                        } else {
                            System.out.println(
                                    "Invalid product code or delivery quantity.");
                        }
                    }
                }

                // DISPLAY FINAL PENDING REQUESTS
                System.out.println(
                        "\nFINAL PENDING REPLENISHMENT REQUESTS");

                if (pendingRequests.isEmpty()) {
                    System.out.println("No pending requests.");
                } else {
                    for (ReplenishmentRequest pending : pendingRequests) {
                        System.out.println(
                                pending.requestId + " - "
                                + pending.store.storeName + " - "
                                + pending.productCode + " - Remaining: "
                                + pending.quantity);
                    }
                }

                // SAVE PENDING REQUESTS
                savePendingRequests(pendingRequests);

                saveInventory(centre, centre2);
                Store.saveAllStoreInventories(stores);
            }

        } else {
            System.out.println("Replenishment management skipped.");
        }

        // DISPLAY FINAL INVENTORY
        centre.displayInventory();
        centre2.displayInventory();

        // FINAL PRODUCT CATALOGUE
        System.out.println("\nFINAL PRODUCT CATALOGUE");

        for (Product product : products) {
            displayProductWithTotalStock(product, centre, centre2);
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
                saveProducts(products);

                centre.inventory.remove(removeCode);
                centre2.inventory.remove(removeCode);

                for (Store store : stores) {
                    store.inventory.remove(removeCode);
                }

                saveInventory(centre, centre2);
                Store.saveAllStoreInventories(stores);

                System.out.println(productToRemove.productName
                        + " (" + productToRemove.productCode
                        + ") has been removed successfully.");

            } else {
                System.out.println("Product not found.");
            }

        } else {
            System.out.println("No product removed.");
        }

        // STORE MANAGEMENT
        System.out.println("\nSTORE MANAGEMENT");
        System.out.println("1. Add a new store");
        System.out.println("2. Display all stores");
        System.out.println("3. Search for a store");
        System.out.println("4. Remove a store");

        int storeChoice = readInt(scanner, "Choose an option: ");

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

                if (newStoreName.trim().isEmpty()
                        || newStoreName.contains("|")) {
                    System.out.println("Invalid store name.");

                } else if (storeExists) {
                    System.out.println("This store already exists.");

                } else {
                    stores.add(new Store(newStoreName));
                    saveStores(stores);
                    Store.saveAllStoreInventories(stores);
                    System.out.println("New store added successfully.");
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
                        System.out.println("Store found: " + store.storeName);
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
                    Store.saveAllStoreInventories(stores);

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

        // SUPPLIER MANAGEMENT
        System.out.println("\nSUPPLIER MANAGEMENT");
        System.out.println("1. Update supplier information");
        System.out.println("2. Display all product suppliers");

        int supplierChoice = readInt(scanner, "Choose an option: ");

        switch (supplierChoice) {

            case 1:

                System.out.print("Enter product code: ");
                String supplierProductCode = scanner.nextLine();

                Product supplierProduct = null;

                for (Product product : products) {
                    if (product.productCode.equalsIgnoreCase(supplierProductCode)) {
                        supplierProduct = product;
                        break;
                    }
                }

                if (supplierProduct != null) {

                    System.out.println("Product: " + supplierProduct.productName);
                    System.out.println("Current Supplier: "
                            + supplierProduct.supplierName);

                    System.out.print("Enter new supplier name: ");
                    String updatedSupplier = scanner.nextLine();

                    if (updatedSupplier.trim().isEmpty()
                            || updatedSupplier.contains("|")) {

                        System.out.println("Invalid supplier name.");

                    } else {

                        supplierProduct.supplierName = updatedSupplier.trim();

                        saveProducts(products);

                        System.out.println("Supplier information updated successfully.");
                    }

                } else {

                    System.out.println("Product not found.");
                }

                break;

            case 2:

                System.out.println("\nPRODUCT SUPPLIER LIST");

                for (Product product : products) {

                    System.out.println(
                            product.productCode + " - "
                            + product.productName + " - Supplier: "
                            + product.supplierName);
                }

                break;

            default:

                System.out.println("Invalid supplier management option.");
        }

        // SAVE FINAL DATA
        saveProducts(products);
        saveInventory(centre, centre2);
        Store.saveAllStoreInventories(stores);

        System.out.println("\nAll data saved successfully.");

        scanner.close();
    }

    private static int readInt(Scanner scanner, String message) {

        while (true) {

            System.out.print(message);

            try {
                int value = Integer.parseInt(scanner.nextLine());
                return value;

            } catch (NumberFormatException e) {
                System.out.println(
                        "Please enter a valid whole number.");
            }
        }
    }

    // READ DECIMAL INPUT
    private static double readDouble(Scanner scanner, String message) {

        while (true) {

            System.out.print(message);

            try {
                double value = Double.parseDouble(scanner.nextLine());

                if (Double.isFinite(value)) {
                    return value;
                }

                System.out.println("Please enter a valid price.");

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // LOAD PRODUCTS
    private static ArrayList<Product> loadProducts() {

        ArrayList<Product> products = new ArrayList<>();

        if (Files.exists(PRODUCT_FILE)) {

            try {

                for (String line : Files.readAllLines(PRODUCT_FILE)) {

                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] details = line.split("\\|", -1);

                    // SUPPORT OLD FIVE-FIELD AND NEW SIX-FIELD RECORDS
                    if (details.length != 5 && details.length != 6) {
                        System.out.println(
                                "Skipping invalid product record: " + line);
                        continue;
                    }

                    try {

                        String code = details[0];
                        String name = details[1];
                        String category = details[2];

                        String supplier;
                        double price;
                        int demand;

                        if (details.length == 6) {
                            supplier = details[3];
                            price = Double.parseDouble(details[4]);
                            demand = Integer.parseInt(details[5]);
                        } else {
                            supplier = "Not specified";
                            price = Double.parseDouble(details[3]);
                            demand = Integer.parseInt(details[4]);
                        }

                        products.add(new Product(
                                code, name, category, supplier,
                                price, 0, demand));

                    } catch (NumberFormatException e) {
                        System.out.println(
                                "Skipping invalid product record: " + line);
                    }
                }

            } catch (IOException e) {
                System.out.println(
                        "Could not load products: " + e.getMessage());
            }

        } else {

            products.add(new Product(
                    "P001", "Milk", "Dairy", "Not specified",
                    1.75, 0, 70));

            products.add(new Product(
                    "P002", "Bread", "Bakery", "Not specified",
                    1.20, 0, 90));

            products.add(new Product(
                    "P003", "Rice", "Grains", "Not specified",
                    2.50, 0, 40));

            products.add(new Product(
                    "P004", "Cheese", "Dairy", "Not specified",
                    3.00, 0, 25));

            saveProducts(products);
        }

        return products;
    }

    // SAVE PRODUCTS
    private static void saveProducts(ArrayList<Product> products) {

        ArrayList<String> productLines = new ArrayList<>();

        for (Product product : products) {

            if (product.productCode.contains("|")
                    || product.productName.contains("|")
                    || product.category.contains("|")
                    || product.supplierName.contains("|")) {
                continue;
            }

            productLines.add(
                    product.productCode + "|"
                    + product.productName + "|"
                    + product.category + "|"
                    + product.supplierName + "|"
                    + product.price + "|"
                    + product.expectedDemand);
        }

        try {
            Files.write(PRODUCT_FILE, productLines);
            System.out.println("Product list saved successfully.");

        } catch (IOException e) {
            System.out.println(
                    "Could not save products: " + e.getMessage());
        }
    }

    // LOAD DISTRIBUTION CENTRE INVENTORY
    private static void loadInventory(
            DistributionCentre centre,
            DistributionCentre centre2) {

        if (Files.exists(INVENTORY_FILE)) {

            centre.inventory.clear();
            centre2.inventory.clear();

            try {

                for (String line : Files.readAllLines(INVENTORY_FILE)) {

                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] details = line.split("\\|", -1);

                    if (details.length != 3) {
                        continue;
                    }

                    try {

                        String centreName = details[0];
                        String productCode = details[1];

                        int quantity = Integer.parseInt(details[2]);

                        if (quantity < 0) {
                            continue;
                        }

                        if (centreName.equalsIgnoreCase(centre.centreName)) {
                            centre.inventory.put(productCode, quantity);

                        } else if (centreName.equalsIgnoreCase(
                                centre2.centreName)) {
                            centre2.inventory.put(productCode, quantity);
                        }

                    } catch (NumberFormatException e) {
                        System.out.println(
                                "Skipping invalid inventory record.");
                    }
                }

                System.out.println("Inventory loaded successfully.");

            } catch (IOException e) {
                System.out.println(
                        "Could not load inventory: " + e.getMessage());
            }

        } else {

            centre.addStock("P001", 50);
            centre.addStock("P002", 15);
            centre.addStock("P003", 30);
            centre.addStock("P004", 10);

            centre2.addStock("P001", 100);
            centre2.addStock("P002", 60);
            centre2.addStock("P004", 40);

            saveInventory(centre, centre2);
        }
    }

    // SAVE DISTRIBUTION CENTRE INVENTORY
    private static void saveInventory(
            DistributionCentre centre,
            DistributionCentre centre2) {

        ArrayList<String> inventoryLines = new ArrayList<>();

        for (String productCode : centre.inventory.keySet()) {
            inventoryLines.add(
                    centre.centreName + "|"
                    + productCode + "|"
                    + centre.inventory.get(productCode));
        }

        for (String productCode : centre2.inventory.keySet()) {
            inventoryLines.add(
                    centre2.centreName + "|"
                    + productCode + "|"
                    + centre2.inventory.get(productCode));
        }

        try {
            Files.write(INVENTORY_FILE, inventoryLines);
            System.out.println("Inventory saved successfully.");

        } catch (IOException e) {
            System.out.println(
                    "Could not save inventory: " + e.getMessage());
        }
    }

    // LOAD STORES

    // LOAD STORES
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

            stores.add(new Store("Eltham Supermarket"));
            stores.add(new Store("Greenwich Supermarket"));
            stores.add(new Store("Lewisham Supermarket"));

            saveStores(stores);
        }

        return stores;
    }

    // SAVE STORES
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

    // SAVE PENDING REQUESTS
    private static void savePendingRequests(
            ArrayList<ReplenishmentRequest> requests) {

        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(PENDING_FILE.toFile()))) {

            for (ReplenishmentRequest request : requests) {

                writer.write(
                        request.requestId + "|"
                        + request.store.storeName + "|"
                        + request.productCode + "|"
                        + request.quantity + "|"
                        + request.currentStock + "|"
                        + request.expectedDemand + "|"
                        + request.daysUntilDeadline
                );

                writer.newLine();
            }

            System.out.println("Pending requests saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving pending requests: "
                    + e.getMessage());
        }
    }

    // LOAD PENDING REQUESTS
    private static ArrayList<ReplenishmentRequest> loadPendingRequests(
            ArrayList<Store> stores,
            ArrayList<Product> products) {

        ArrayList<ReplenishmentRequest> requests =
                new ArrayList<>();

        if (!Files.exists(PENDING_FILE)) {
            return requests;
        }

        try (BufferedReader reader =
                     new BufferedReader(
                             new FileReader(PENDING_FILE.toFile()))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length != 7) {
                    continue;
                }

                Store selectedStore = null;
                boolean productExists = false;

                for (Store store : stores) {
                    if (store.storeName.equalsIgnoreCase(data[1])) {
                        selectedStore = store;
                        break;
                    }
                }

                for (Product product : products) {
                    if (product.productCode.equalsIgnoreCase(data[2])) {
                        productExists = true;
                        break;
                    }
                }

                if (selectedStore == null || !productExists) {
                    continue;
                }

                try {

                    int quantity = Integer.parseInt(data[3]);
                    int currentStock = Integer.parseInt(data[4]);
                    int demand = Integer.parseInt(data[5]);
                    int deadline = Integer.parseInt(data[6]);

                    if (quantity <= 0 || currentStock < 0
                            || demand < 0 || deadline < 0) {
                        continue;
                    }

                    ReplenishmentRequest request =
                            new ReplenishmentRequest(
                                    data[0],
                                    selectedStore,
                                    data[2],
                                    quantity,
                                    currentStock,
                                    demand,
                                    deadline
                            );

                    requests.add(request);

                } catch (NumberFormatException e) {
                    System.out.println(
                            "Skipping invalid pending request.");
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading pending requests: "
                    + e.getMessage());
        }

        return requests;
    }

    // LOAD NEXT REQUEST ID
    private static int loadRequestCounter() {

        int nextCounter = 1;

        if (Files.exists(REQUEST_COUNTER_FILE)) {

            try {
                String value = Files.readString(
                        REQUEST_COUNTER_FILE).trim();

                nextCounter = Integer.parseInt(value);

                if (nextCounter < 1) {
                    nextCounter = 1;
                }

            } catch (IOException | NumberFormatException e) {
                System.out.println(
                        "Could not load request counter.");
                nextCounter = 1;
            }
        }

        // ALSO CHECK SAVED PENDING REQUESTS TO AVOID DUPLICATE IDS
        if (Files.exists(PENDING_FILE)) {

            try {

                for (String line : Files.readAllLines(PENDING_FILE)) {

                    String[] data = line.split("\\|", -1);

                    if (data.length > 0
                            && data[0].matches("R\\d+")) {

                        int existingNumber =
                                Integer.parseInt(data[0].substring(1));

                        nextCounter = Math.max(
                                nextCounter, existingNumber + 1);
                    }
                }

            } catch (IOException | NumberFormatException e) {
                System.out.println(
                        "Could not check previous request IDs.");
            }
        }

        saveRequestCounter(nextCounter);

        return nextCounter;
    }

    // SAVE REQUEST COUNTER
    private static void saveRequestCounter(int counter) {

        try {
            Files.writeString(
                    REQUEST_COUNTER_FILE,
                    String.valueOf(counter));

        } catch (IOException e) {
            System.out.println(
                    "Could not save request counter: " + e.getMessage());
        }
    }

    // DISPLAY PRODUCT WITH TOTAL STOCK
    public static void displayProductWithTotalStock(
            Product product,
            DistributionCentre centre,
            DistributionCentre centre2) {

        int londonStock =
                centre.getAvailableStock(product.productCode);

        int manchesterStock =
                centre2.getAvailableStock(product.productCode);

        int totalStock = londonStock + manchesterStock;

        System.out.println("\nProduct Name: " + product.productName);
        System.out.println("Product Code: " + product.productCode);
        System.out.println("Category: " + product.category);
        System.out.println("Supplier: " + product.supplierName);
        System.out.println("Price: £" + product.price);
        System.out.println("London Stock: " + londonStock);
        System.out.println("Manchester Stock: " + manchesterStock);
        System.out.println("Total Stock: " + totalStock);
        System.out.println("Expected Demand: " + product.expectedDemand);
    }
}


