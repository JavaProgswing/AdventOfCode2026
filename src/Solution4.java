public class Solution4 extends Solution {
    public Solution4() {
        super(4);
    }

    public static void main(String[] args) {
        Solution4 solution = new Solution4();
        solution.testPartTwo();
    }

    int solve(String line) {
        int n = line.length();

        int[] positions = new int[n];
        char[] colors = new char[n];
        int count = 0;

        for (int i = 0; i < n; i++) {
            if (line.charAt(i) != '?') {
                positions[count] = i;
                colors[count] = line.charAt(i);
                count++;
            }
        }

        for (int k = 1; k <= n; k++) {
            char[] pattern = new char[k];
            boolean valid = true;

            for (int i = 0; i < count; i++) {
                int idx = positions[i] % k;

                if (pattern[idx] == '\0') {
                    pattern[idx] = colors[i];
                } else if (pattern[idx] != colors[i]) {
                    valid = false;
                    break;
                }
            }

            if (valid)
                return k;
        }

        return n;
    }

    @Override
    String solvePartOne(String inputData) {
        long ans = 0;

        for (String line : inputData.split("\n")) {
            ans += solve(line.trim());
        }

        return String.valueOf(ans);
    }

    @Override
    String solvePartTwo(String inputData) {
        String line = inputData.replaceAll("\\s+", "");

        return String.valueOf(solve(line));
    }
}