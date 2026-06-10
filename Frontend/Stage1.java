import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

class Notification {

    String id;
    String type;
    String message;
    String timestamp;

    public Notification(String id, String type, String message, String timestamp) {
        this.id = id;
        this.type = type;
        this.message = message;
        this.timestamp = timestamp;
    }

    public int getWeight() {
        switch (type.toLowerCase()) {
            case "placement":
                return 3;
            case "result":
                return 2;
            case "event":
                return 1;
            default:
                return 0;
        }
    }

    public long getTimeValue() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        LocalDateTime dateTime =
                LocalDateTime.parse(timestamp, formatter);

        return dateTime.atZone(TimeZone.getDefault().toZoneId())
                .toEpochSecond();
    }

    public long getPriorityScore() {

        /*
           Weight dominates recency.
           Placement > Result > Event.
           Recency used as tie breaker.
        */

        return (long) getWeight() * 1_000_000_000L + getTimeValue();
    }

    @Override
    public String toString() {
        return String.format(
                "[%s] %s | %s | %s",
                type,
                message,
                timestamp,
                id
        );
    }
}

class Stage1 {

    public static List<Notification> getTop10Notifications(
            List<Notification> notifications) {

        PriorityQueue<Notification> minHeap =
                new PriorityQueue<>(
                        Comparator.comparingLong(Notification::getPriorityScore)
                );

        for (Notification notification : notifications) {

            if (minHeap.size() < 10) {
                minHeap.offer(notification);
            } else if (notification.getPriorityScore()
                    > minHeap.peek().getPriorityScore()) {

                minHeap.poll();
                minHeap.offer(notification);
            }
        }

        List<Notification> result =
                new ArrayList<>(minHeap);

        result.sort(
                (a, b) ->
                        Long.compare(
                                b.getPriorityScore(),
                                a.getPriorityScore()
                        )
        );

        return result;
    }

    public static void main(String[] args) {

        List<Notification> notifications = Arrays.asList(

                new Notification(
                        "d146095a",
                        "Result",
                        "mid-sem",
                        "2026-04-22 17:51:30"),

                new Notification(
                        "b283218f",
                        "Placement",
                        "CSX Corporation hiring",
                        "2026-04-22 17:51:18"),

                new Notification(
                        "81589ada",
                        "Event",
                        "farewell",
                        "2026-04-22 17:51:06"),

                new Notification(
                        "0005513a",
                        "Result",
                        "mid-sem",
                        "2026-04-22 17:50:54"),

                new Notification(
                        "ea836726",
                        "Result",
                        "project-review",
                        "2026-04-22 17:50:42"),

                new Notification(
                        "003cb427",
                        "Result",
                        "external",
                        "2026-04-22 17:50:30"),

                new Notification(
                        "e5c4ff20",
                        "Result",
                        "project-review",
                        "2026-04-22 17:50:18"),

                new Notification(
                        "1cfce5ee",
                        "Event",
                        "tech-fest",
                        "2026-04-22 17:50:06"),

                new Notification(
                        "cf2885a6",
                        "Result",
                        "project-review",
                        "2026-04-22 17:49:54"),

                new Notification(
                        "8a7412bd",
                        "Placement",
                        "AMD hiring",
                        "2026-04-22 17:49:42")
        );

        List<Notification> top10 =
                getTop10Notifications(notifications);

        System.out.println("TOP 10 PRIORITY NOTIFICATIONS\n");

        for (Notification n : top10) {
            System.out.println(n);
        }
    }
}