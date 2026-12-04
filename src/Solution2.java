public class Solution2 extends Solution {
    public Solution2() {
        super(2);
    }

    public static void main(String[] args) {
        Solution2 solution = new Solution2();
        solution.testPartTwo();
    }


    @Override
    String solvePartOne(String inputData) {
        String colors = "roygbv";
        int curr = 0;
        long ans = 0;

        for (char c : inputData.trim().toCharArray()) {
            int next = colors.indexOf(c);
            int dist = (next - curr + 5) % 6 + 1;
            ans += dist;

            curr = next;
        }

        return String.valueOf(ans);
    }

    @Override
    String solvePartTwo(String inputData) {
        String colors = "roygbv";
        int[] freq = new int[6];

        inputData = inputData.trim();

        for (char c : inputData.toCharArray())
            freq[colors.indexOf(c)]++;

        int curr = 0;
        long ans = 0;
        for (int i = 0; i < inputData.length(); i++) {
            for (int dist = 6; dist >= 1; dist--) {
                int next = (curr + dist) % 6;

                if (freq[next] > 0) {
                    freq[next]--;
                    ans += dist;
                    curr = next;
                    break;
                }
            }
        }

        return String.valueOf(ans);
    }
}
