
import java.util.ArrayList;
import java.util.Collections;
import java.util.PriorityQueue;
import java.util.Random;

public class PerformanceTest {

    private static volatile int result;

    private static final int WARMUP_RUNS = 5;
    private static final int MEASURED_RUNS = 10;
    private static final int SEARCH_REPETITIONS = 1000;

    public static void main(String[] args) {

        int[] datasetSizes = {100, 1000, 5000, 10000};

        Random random = new Random(42);

        System.out.println("==============================================================");
        System.out.println("       SUPERMARKET SYSTEM PERFORMANCE TEST");
        System.out.println("==============================================================");

        System.out.println("Warm-up runs: " + WARMUP_RUNS);
        System.out.println("Measured runs: " + MEASURED_RUNS);
        System.out.println("Search repetitions: " + SEARCH_REPETITIONS);

        System.out.printf("%-12s %-18s %-18s %-18s %-18s%n",
                "Records",
                "Linear (ms)",
                "Binary (ms)",
                "Sorting (ms)",
                "Priority Queue (ms)");

        for (int size : datasetSizes) {

            ArrayList<Integer> products = new ArrayList<>();

            for (int i = 0; i < size; i++) {
                products.add(i * 2);
            }

            // The target does not exist in the dataset.
            // Both searches must examine the complete search range.
            int target = size * 2 + 1;

            // WARM-UP TESTS
            for (int i = 0; i < WARMUP_RUNS; i++) {

                result = linearSearch(products, target);
                result = binarySearch(products, target);

                ArrayList<Integer> sortingData =
                        new ArrayList<>(products);

                Collections.shuffle(sortingData, random);
                Collections.sort(sortingData);

                runPriorityQueue(size, random);
            }

            // LINEAR SEARCH
            long linearTotal = 0;

            for (int i = 0; i < MEASURED_RUNS; i++) {

                long start = System.nanoTime();

                for (int j = 0; j < SEARCH_REPETITIONS; j++) {
                    result = linearSearch(products, target);
                }

                linearTotal += System.nanoTime() - start;
            }

            // BINARY SEARCH
            long binaryTotal = 0;

            for (int i = 0; i < MEASURED_RUNS; i++) {

                long start = System.nanoTime();

                for (int j = 0; j < SEARCH_REPETITIONS; j++) {
                    result = binarySearch(products, target);
                }

                binaryTotal += System.nanoTime() - start;
            }

            // SORTING
            long sortingTotal = 0;

            for (int i = 0; i < MEASURED_RUNS; i++) {

                ArrayList<Integer> sortingData =
                        new ArrayList<>(products);

                Collections.shuffle(sortingData, random);

                long start = System.nanoTime();

                Collections.sort(sortingData);

                sortingTotal += System.nanoTime() - start;
            }

            // PRIORITY QUEUE
            long priorityTotal = 0;

            for (int i = 0; i < MEASURED_RUNS; i++) {

                long start = System.nanoTime();

                runPriorityQueue(size, random);

                priorityTotal += System.nanoTime() - start;
            }

            // CALCULATE AVERAGE TIMES
            double linearAverage =
                    linearTotal / (double) MEASURED_RUNS
                    / SEARCH_REPETITIONS / 1_000_000.0;

            double binaryAverage =
                    binaryTotal / (double) MEASURED_RUNS
                    / SEARCH_REPETITIONS / 1_000_000.0;

            double sortingAverage =
                    sortingTotal / (double) MEASURED_RUNS
                    / 1_000_000.0;

            double priorityAverage =
                    priorityTotal / (double) MEASURED_RUNS
                    / 1_000_000.0;

            System.out.printf("%-12d %-18.6f %-18.6f %-18.6f %-18.6f%n",
                    size,
                    linearAverage,
                    binaryAverage,
                    sortingAverage,
                    priorityAverage);
        }

        System.out.println("\nPerformance testing completed.");
    }

    // LINEAR SEARCH: O(n)
    public static int linearSearch(
            ArrayList<Integer> list, int target) {

        for (int i = 0; i < list.size(); i++) {

            if (list.get(i) == target) {
                return i;
            }
        }

        return -1;
    }

    // BINARY SEARCH: O(log n)
    public static int binarySearch(
            ArrayList<Integer> list, int target) {

        int low = 0;
        int high = list.size() - 1;

        while (low <= high) {

            int middle = low + (high - low) / 2;

            if (list.get(middle) == target) {
                return middle;
            }

            if (list.get(middle) < target) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }

        return -1;
    }

    // PRIORITY QUEUE TEST
    // Insertion and removal: O(n log n) overall
    public static void runPriorityQueue(int size, Random random) {

        PriorityQueue<Integer> requests =
                new PriorityQueue<>(Collections.reverseOrder());

        for (int i = 0; i < size; i++) {
            requests.add(random.nextInt(1000) + 1);
        }

        while (!requests.isEmpty()) {
            result = requests.poll();
        }
    }
}
