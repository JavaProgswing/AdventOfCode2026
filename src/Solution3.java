public class Solution3 extends Solution {
    public Solution3() {
        super(3);
    }

    public static void main(String[] args) {
        Solution3 solution = new Solution3();
        solution.testPartTwo();
    }

    @Override
    String solvePartOne(String inputData) {
        String[] grid = inputData.split("\n");

        int n = grid.length;
        int m = grid[0].length();
        long ans = 0;

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (grid[i].charAt(j) != '#')
                    continue;

                for (int k = 1; i + k < n && j + k < m; k++) {
                    if (grid[i].charAt(j + k) == '#' &&
                            grid[i + k].charAt(j) == '#' &&
                            grid[i + k].charAt(j + k) == '#') {
                        ans++;
                    }
                }
            }
        }

        return String.valueOf(ans);
    }

    @Override
    String solvePartTwo(String inputData) {
        String[] grid = inputData.split("\n");

        int n = grid.length;
        int m = grid[0].length();
        long ans = 0;

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (grid[i].charAt(j) != '#')
                    continue;

                for (int dr = 0; dr <= j; dr++) {
                    for (int dc = 1;
                         j + dc < m && i + dr + dc < n;
                         dc++) {

                        if (grid[i + dr].charAt(j + dc) == '#' &&
                                grid[i + dc].charAt(j - dr) == '#' &&
                                grid[i + dr + dc].charAt(j + dc - dr) == '#') {
                            ans++;
                        }
                    }
                }
            }
        }

        return String.valueOf(ans);
    }
}