
import java.util.Comparator;
import java.util.PriorityQueue;

public class PriorityTest {

    public static void main(String[] args) {

        Store store = new Store("Test Supermarket");

        PriorityQueue<ReplenishmentRequest> queue =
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

        queue.add(new ReplenishmentRequest(
                "R003", store, "P001", 10, 20, 50, 3));

        queue.add(new ReplenishmentRequest(
                "R001", store, "P001", 10, 20, 50, 2));

        queue.add(new ReplenishmentRequest(
                "R002", store, "P001", 10, 20, 50, 2));

        System.out.println("PRIORITY ORDER TEST");
        System.out.println("-------------------");

        while (!queue.isEmpty()) {
            ReplenishmentRequest request = queue.poll();

            System.out.println(
                    request.requestId
                    + " | Urgency: " + request.calculateUrgencyScore()
                    + " | Deadline: " + request.daysUntilDeadline
            );
        }
    }
}
