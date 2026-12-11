
import java.io.*;
import java.util.*;

public class Main {

    static class Flight {
        String id, type;
        int arrival, remaining, priority;
        int finish;
        long order;

        boolean cancelled = false;
        boolean completed = false;

        Flight(String id, String type, int arrival,
                int duration, int priority, long order) {

            this.id = id;
            this.type = type;
            this.arrival = arrival;
            this.remaining = duration;
            this.priority = priority;
            this.order = order;
        }
    }

    static class Event {
        String type, id;
        int time, duration, index;

        Event(String type, int time, String id,
                int duration, int index) {

            this.type = type;
            this.time = time;
            this.id = id;
            this.duration = duration;
            this.index = index;
        }
    }

    static PriorityQueue<Flight> pq = new PriorityQueue<>((a, b) -> {

        if (a.priority != b.priority)
            return Integer.compare(a.priority, b.priority);

        if (a.arrival != b.arrival)
            return Integer.compare(a.arrival, b.arrival);

        return Long.compare(a.order, b.order);
    });

    static HashMap<String, Flight> map = new HashMap<>();

    static Flight current = null;

    static boolean blocked = false;

    static int blockEnd = -1;
    static int now = 0;

    static long inspectionCount = 1000000;

    static int getPriority(String type) {

        switch (type) {
            case "EMERGENCY":
                return 1;
            case "INSPECTION":
                return 2;
            case "LAND":
                return 3;
            case "TAKEOFF":
                return 4;
            default:
                return 5;
        }
    }

    static int getRank(String type) {

        switch (type) {
            case "CANCEL":
                return 0;
            case "BLOCK":
                return 1;
            case "EMERGENCY":
                return 2;
            case "LAND":
                return 3;
            case "TAKEOFF":
                return 4;
            case "RESERVE":
                return 5;
            default:
                return 6;
        }
    }

    // Start the highest-priority waiting operation.

    static void startNext() {

        if (blocked || current != null)
            return;

        while (!pq.isEmpty()) {

            Flight f = pq.poll();

            if (f.cancelled || f.completed)
                continue;

            current = f;
            current.finish = now + current.remaining;

            return;
        }
    }

    // Pause the current operation and save its remaining time.

    static void pauseCurrent() {

        if (current == null)
            return;

        current.remaining = current.finish - now;

        pq.add(current);

        current = null;
    }

    // Complete an operation and generate inspection if required.

    static void completeCurrent() {

        Flight f = current;

        current = null;
        f.completed = true;

        if (f.type.equals("LAND") ||
                f.type.equals("EMERGENCY")) {

            Flight inspection = new Flight(
                    null,
                    "INSPECTION",
                    now,
                    2,
                    2,
                    inspectionCount++);

            pq.add(inspection);
        }
    }

    // Process all completions and block endings up to target time.

    static void advanceTime(int target) {

        while (true) {

            if (blocked) {

                if (blockEnd <= target) {

                    now = blockEnd;

                    blocked = false;
                    blockEnd = -1;

                    startNext();

                    continue;
                }

                break;
            }

            if (current != null &&
                    current.finish <= target) {

                now = current.finish;

                completeCurrent();

                startNext();

                continue;
            }

            break;
        }

        now = target;

        startNext();
    }

    static void addFlight(Event e) {

        Flight f = new Flight(
                e.id,
                e.type,
                e.time,
                e.duration,
                getPriority(e.type),
                e.index);

        map.put(e.id, f);

        pq.add(f);
    }

    // Cancel a waiting, paused or running operation.

    static void cancelFlight(String id) {

        Flight f = map.get(id);

        if (f == null)
            return;

        if (f.cancelled || f.completed)
            return;

        f.cancelled = true;

        if (current == f) {
            current = null;
        }
    }

    static void processEvent(Event e) {

        switch (e.type) {

            case "CANCEL":

                cancelFlight(e.id);
                break;

            case "BLOCK":

                if (!blocked) {

                    pauseCurrent();

                    blocked = true;

                    blockEnd = now + e.duration;

                } else {

                    blockEnd = Math.max(
                            blockEnd,
                            now + e.duration);
                }

                break;

            case "EMERGENCY":

                if (current != null &&
                        !current.type.equals("EMERGENCY")) {

                    pauseCurrent();
                }

                addFlight(e);
                break;

            case "LAND":
            case "TAKEOFF":
            case "RESERVE":

                addFlight(e);
                break;
        }
    }

    // Return the required output for the current runway state.

    static int getAnswer() {

        if (blocked)
            return 3;

        if (current == null)
            return 2;

        if (current.type.equals("EMERGENCY") ||
                current.type.equals("INSPECTION")) {

            return 3;
        }

        return 2;
    }

    public static void main(String[] args) throws Exception {

        BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in));

        int n = Integer.parseInt(br.readLine().trim());

        ArrayList<Event> events = new ArrayList<>();

        for (int i = 0; i < n; i++) {

            String[] s = br.readLine().trim().split("\\s+");

            String type = s[0];

            if (type.equals("T")) {

                int time = Integer.parseInt(s[1]);

                events.add(new Event(
                        type, time, null, 0, i));
            }

            else if (type.equals("BLOCK")) {

                int time = Integer.parseInt(s[1]);
                int duration = Integer.parseInt(s[2]);

                events.add(new Event(
                        type, time, null, duration, i));
            }

            else if (type.equals("CANCEL")) {

                int time = Integer.parseInt(s[1]);
                String id = s[2];

                events.add(new Event(
                        type, time, id, 0, i));
            }

            else {

                int time = Integer.parseInt(s[1]);
                String id = s[2];
                int duration = Integer.parseInt(s[3]);

                events.add(new Event(
                        type, time, id, duration, i));
            }
        }

        // Sort by timestamp, command priority and input order.

        events.sort((a, b) -> {

            if (a.time != b.time)
                return Integer.compare(a.time, b.time);

            int x = getRank(a.type);
            int y = getRank(b.type);

            if (x != y)
                return Integer.compare(x, y);

            return Integer.compare(a.index, b.index);
        });

        StringBuilder result = new StringBuilder();

        int i = 0;

        while (i < events.size()) {

            int time = events.get(i).time;

            // First process completions and block endings.

            advanceTime(time);

            int j = i;

            // Process commands at this timestamp.

            while (j < events.size() &&
                    events.get(j).time == time) {

                Event e = events.get(j);

                if (!e.type.equals("T")) {
                    processEvent(e);
                }

                j++;
            }

            // Start the next operation if runway is available.

            startNext();

            // Answer all queries at this timestamp.

            for (int k = i; k < j; k++) {

                if (events.get(k).type.equals("T")) {

                    result.append(getAnswer()).append('\n');
                }
            }

            i = j;
        }

        System.out.print(result);

        br.close();
    }
}
