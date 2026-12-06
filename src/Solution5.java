import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;

public class Solution5 extends Solution {
    public Solution5() {
        super(5);
    }

    public static void main(String[] args) {
        Solution5 solution = new Solution5();
        solution.testPartTwo();
    }

    long apply(long n, String op) {
        if (op.equals("oct")) return Long.parseLong(Long.toOctalString(n));

        if (op.equals("bksp")) return n / 10;

        if (op.startsWith("*")) return n * Long.parseLong(op.substring(1));

        if (op.startsWith("/")) return n / Long.parseLong(op.substring(1));

        if (op.contains("->")) {
            String[] parts = op.split("->");

            return Long.parseLong(String.valueOf(n).replace(parts[0], parts[1]));
        }

        return Long.parseLong(String.valueOf(n) + op);
    }

    @Override
    String solvePartOne(String inputData) {
        String[] buttons = inputData.trim().replace("[", "").replace("]", "").split("\\s+");

        HashSet<Long> visited = new HashSet<>();
        Queue<Long> q = new ArrayDeque<>();

        q.add(0L);
        visited.add(0L);

        for (int depth = 0; depth < 3; depth++) {
            int size = q.size();

            while (size-- > 0) {
                long curr = q.poll();

                for (String button : buttons) {
                    long next = apply(curr, button);

                    if (visited.add(next)) q.add(next);
                }
            }
        }

        long sum = 0;
        for (long num : visited)
            sum += num;

        return String.valueOf(sum);
    }

    @Override
    String solvePartTwo(String inputData) {
        String[] buttons = inputData.trim().replace("[", "").replace("]", "").split("\\s+");

        HashSet<Long> visited = new HashSet<>();
        Queue<Long> q = new ArrayDeque<>();

        q.add(0L);
        visited.add(0L);

        while (!q.isEmpty()) {
            long curr = q.poll();

            for (String button : buttons) {
                long next = apply(curr, button);
                if (next > 9999) continue;

                if (visited.add(next)) q.add(next);
            }
        }

        long sum = 0;
        for (long num : visited)
            sum += num;

        return String.valueOf(sum);
    }
}