import java.util.Comparator;
import java.util.HashMap;
import java.util.PriorityQueue;

public class Solution1 extends Solution {
    public Solution1() {
        super(1);
    }

    public static void main(String[] args) {
        Solution1 solution = new Solution1();
        solution.testPartTwo();
    }

    @Override
    String solvePartOne(String inputData) {
        HashMap<Integer, Integer> map = new HashMap<>();

        for (String line : inputData.split("\n")) {
            if (line.trim().isEmpty()) continue;

            int id = Integer.parseInt(line.trim());
            map.put(id, map.getOrDefault(id, 0) + 1);
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>(
                Comparator.comparingInt(map::get)
        );

        for (int id : map.keySet()) {
            pq.add(id);

            if (pq.size() > 3)
                pq.poll();
        }

        long ans = 1;

        while (!pq.isEmpty())
            ans *= pq.poll();

        return String.valueOf(ans);
    }

    @Override
    String solvePartTwo(String inputData) {
        HashMap<Integer, Integer> map = new HashMap<>();

        for (String line : inputData.trim().split("\\s+")) {
            int id = Integer.parseInt(line);
            map.put(id, map.getOrDefault(id, 0) + 1);
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>(
                (a, b) -> Integer.compare(map.get(b), map.get(a))
        );

        for (int id : map.keySet()) {
            pq.add(id);

            if (pq.size() > 3)
                pq.poll();
        }

        long ans = 1;

        while (!pq.isEmpty())
            ans *= pq.poll();

        return String.valueOf(ans);
    }
}
