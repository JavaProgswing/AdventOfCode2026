public class Solution8 extends Solution {
    public Solution8() {
        super(8);
    }

    public static void main(String[] args) {
        Solution8 solution = new Solution8();
        solution.testPartTwo();
    }

    long getLength(long seedLength, long k) {
        return seedLength + k * (k + 1) / 2;
    }

    char getChar(String seed, long pos) {
        long s = seed.length();

        while (pos >= s) {
            long k = (long) Math.ceil(
                    (Math.sqrt(1 + 8.0 * (pos + 1 - s)) - 1) / 2
            );

            while (getLength(s, k - 1) > pos)
                k--;

            while (getLength(s, k) <= pos)
                k++;

            long prevLength = getLength(s, k - 1);
            long offset = pos - prevLength;

            pos = 2 * k - 2 - offset;
        }

        return seed.charAt((int) pos);
    }

    String solve(String inputData, long extra) {
        String[] lines = inputData.trim().split("\\R");

        String seed = lines[0].split(":")[1].trim();
        long start = Long.parseLong(lines[1].split(":")[1].trim());
        int length = Integer.parseInt(lines[2].split(":")[1].trim());

        start += extra;

        StringBuilder ans = new StringBuilder();

        for (int i = 0; i < length; i++) {
            ans.append(getChar(seed, start - 1 + i));
        }

        return ans.toString();
    }

    @Override
    String solvePartOne(String inputData) {
        return solve(inputData, 0);
    }

    @Override
    String solvePartTwo(String inputData) {
        return solve(inputData, 100000000000000L);
    }
}