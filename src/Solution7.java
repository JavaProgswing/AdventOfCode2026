import java.util.*;

public class Solution7 extends Solution {
    public Solution7() {
        super(7);
    }

    public static void main(String[] args) {
        Solution7 solution = new Solution7();
        solution.testPartTwo();
    }

    static final double EPS = 1e-9;

    class Equation {
        TreeMap<Integer, Double> coeff = new TreeMap<>();
        double x, y;

        void add(int id, double val) {
            double v = coeff.getOrDefault(id, 0.0) + val;

            if (Math.abs(v) < EPS)
                coeff.remove(id);
            else
                coeff.put(id, v);
        }

        void subtract(Equation other, double factor) {
            for (Map.Entry<Integer, Double> e : other.coeff.entrySet()) {
                add(e.getKey(), -factor * e.getValue());
            }

            x -= factor * other.x;
            y -= factor * other.y;
        }

        void normalize(double factor) {
            coeff.replaceAll((k, v) -> v / factor);
            x /= factor;
            y /= factor;
        }
    }

    String solve(String inputData, String target) {
        String[] lines = inputData.trim().split("\\R");

        HashMap<String, Integer> ids = new HashMap<>();

        for (String line : lines) {
            for (String token : line.trim().split("\\s+")) {
                if (token.matches("[A-Z]+") && !token.equals(target)) {
                    if (!ids.containsKey(token))
                        ids.put(token, ids.size());
                }
            }
        }

        int targetId = ids.size();
        ids.put(target, targetId);

        HashMap<Integer, Equation> pivots = new HashMap<>();

        for (String line : lines) {
            String[] parts = line.trim().split("\\s+");

            if (parts.length < 4)
                continue;

            Equation eq = new Equation();
            int id = ids.get(parts[0]);

            if (parts[2].equals("at")) {
                String[] pos = parts[3].split(",");

                eq.add(id, 1);
                eq.x = Double.parseDouble(pos[0]);
                eq.y = Double.parseDouble(pos[1]);

            } else if (parts[2].equals("between")) {
                eq.add(id, 2);
                eq.add(ids.get(parts[3]), -1);
                eq.add(ids.get(parts[5]), -1);

            } else {
                String[] offset = parts[2].split(",");

                eq.add(id, 1);
                eq.add(ids.get(parts[4]), -1);

                eq.x = Double.parseDouble(offset[0]);
                eq.y = Double.parseDouble(offset[1]);
            }

            while (!eq.coeff.isEmpty()) {
                int pivot = eq.coeff.firstKey();
                double factor = eq.coeff.get(pivot);

                if (pivots.containsKey(pivot)) {
                    eq.subtract(pivots.get(pivot), factor);
                } else {
                    eq.normalize(factor);
                    pivots.put(pivot, eq);
                    break;
                }
            }
        }

        Equation ans = pivots.get(targetId);

        if (ans == null)
            throw new IllegalArgumentException(
                    "Cannot uniquely determine " + target
            );

        return Math.round(ans.x) + "," + Math.round(ans.y);
    }

    @Override
    String solvePartOne(String inputData) {
        return solve(inputData, "SHOVEL");
    }

    @Override
    String solvePartTwo(String inputData) {
        return solve(inputData, "X");
    }
}