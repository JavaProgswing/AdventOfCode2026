public class Solution9 extends Solution {
    private static final int[] ROW_STEP = {-1, 0, 1, 0};
    private static final int[] COL_STEP = {0, 1, 0, -1};

    private static final char[] SHAPE_BY_MASK = {
            '.', '.', '.', 'L', '.', '|', 'F', '.',
            '.', 'J', '-', '.', '7', '.', '.', '.'
    };

    public Solution9() {
        super(9);
    }

    public static void main(String[] args) {
        Solution9 solution = new Solution9();
        solution.testPartTwo();
    }

    private static int[] repairCircuit(
            int[] domains, int height, int width, int traceCount) {
        if (!propagateShapes(domains, height, width)
                || hasPrematureLoop(domains, height, width, traceCount)) {
            return null;
        }

        int branchCell = -1;
        int fewestChoices = Integer.MAX_VALUE;

        for (int cell = 0; cell < domains.length; cell++) {
            int choices = Integer.bitCount(domains[cell]);
            if (choices > 1 && choices < fewestChoices) {
                branchCell = cell;
                fewestChoices = choices;
            }
        }

        if (branchCell == -1) {
            return domains;
        }

        int choices = domains[branchCell];
        while (choices != 0) {
            int choice = Integer.lowestOneBit(choices);
            choices ^= choice;

            int[] trial = domains.clone();
            trial[branchCell] = choice;

            int[] repaired = repairCircuit(trial, height, width, traceCount);
            if (repaired != null) {
                return repaired;
            }
        }
        return null;
    }

    private static boolean propagateShapes(int[] domains, int height, int width) {
        // For each direction, mark the shapes that connect in that direction.
        int[] connects = new int[4];
        for (int shape = 0; shape < SHAPE_BY_MASK.length; shape++) {
            for (int direction = 0; direction < 4; direction++) {
                if ((shape & (1 << direction)) != 0) {
                    connects[direction] |= 1 << shape;
                }
            }
        }

        boolean changed;
        do {
            changed = false;

            for (int cell = 0; cell < domains.length; cell++) {
                if (domains[cell] == 0) {
                    continue;
                }

                int allowed = domains[cell];
                for (int direction = 0; direction < 4; direction++) {
                    int next = neighbor(cell, direction, height, width);
                    int other = next == -1 ? 0 : domains[next];
                    int opposite = connects[(direction + 2) % 4];

                    if ((other & opposite) == 0) {
                        allowed &= ~connects[direction];
                    }
                    if (other != 0 && (other & ~opposite) == 0) {
                        allowed &= connects[direction];
                    }

                    if (allowed == 0) {
                        return false;
                    }
                }

                if (allowed != domains[cell]) {
                    domains[cell] = allowed;
                    changed = true;
                }
            }
        } while (changed);

        return true;
    }

    private static boolean hasPrematureLoop(
            int[] domains, int height, int width, int traceCount) {
        boolean[] visited = new boolean[domains.length];
        int[] stack = new int[traceCount];

        for (int start = 0; start < domains.length; start++) {
            if (visited[start] || Integer.bitCount(domains[start]) != 1) {
                continue;
            }

            int size = 0;
            int componentSize = 0;
            boolean closed = true;
            stack[size++] = start;
            visited[start] = true;

            while (size > 0) {
                int cell = stack[--size];
                componentSize++;
                int shape = Integer.numberOfTrailingZeros(domains[cell]);

                for (int direction = 0; direction < 4; direction++) {
                    if ((shape & (1 << direction)) == 0) {
                        continue;
                    }

                    int next = neighbor(cell, direction, height, width);
                    if (next == -1 || Integer.bitCount(domains[next]) != 1) {
                        closed = false;
                    } else if (!visited[next]) {
                        visited[next] = true;
                        stack[size++] = next;
                    }
                }
            }

            if (closed && componentSize < traceCount) {
                return true;
            }
        }
        return false;
    }

    private static int neighbor(int cell, int direction, int height, int width) {
        int row = cell / width + ROW_STEP[direction];
        int col = cell % width + COL_STEP[direction];

        if (row < 0 || row >= height || col < 0 || col >= width) {
            return -1;
        }
        return row * width + col;
    }

    private static int connectionMask(char tile) {
        switch (tile) {
            case '|':
                return 0b0101;
            case '-':
                return 0b1010;
            case 'F':
                return 0b0110;
            case '7':
                return 0b1100;
            case 'L':
                return 0b0011;
            case 'J':
                return 0b1001;
            default:
                return 0;
        }
    }

    private static int baseTime(char tile) {
        switch (tile) {
            case '|':
                return 2;
            case '-':
                return 3;
            case 'F':
                return 5;
            case '7':
                return 7;
            case 'L':
                return 11;
            case 'J':
                return 13;
            default:
                return 0;
        }
    }

    @Override
    String solvePartOne(String inputData) {
        String[] lines = inputData.trim().split("\\R");
        char[][] board = new char[lines.length][];

        for (int row = 0; row < lines.length; row++) {
            board[row] = lines[row].toCharArray();
        }

        int height = board.length;
        int width = board[0].length;
        boolean changed;

        do {
            changed = false;

            for (int row = 0; row < height; row++) {
                for (int col = 0; col < width; col++) {
                    if (board[row][col] != '.') {
                        continue;
                    }

                    int required = 0;
                    int possible = 0;

                    for (int direction = 0; direction < 4; direction++) {
                        int nextRow = row + ROW_STEP[direction];
                        int nextCol = col + COL_STEP[direction];

                        if (nextRow < 0 || nextRow >= height
                                || nextCol < 0 || nextCol >= width) {
                            continue;
                        }

                        int bit = 1 << direction;
                        char neighbor = board[nextRow][nextCol];

                        if (neighbor == '.') {
                            possible |= bit;
                        } else {
                            int oppositeBit = 1 << ((direction + 2) % 4);
                            if ((connectionMask(neighbor) & oppositeBit) != 0) {
                                required |= bit;
                                possible |= bit;
                            }
                        }
                    }

                    if (Integer.bitCount(required) == 2) {
                        board[row][col] = SHAPE_BY_MASK[required];
                        changed = true;
                    } else if (Integer.bitCount(possible) == 2) {
                        board[row][col] = SHAPE_BY_MASK[possible];
                        changed = true;
                    }
                }
            }
        } while (changed);

        long total = 0;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                total += baseTime(board[row][col]) * (1L + row + 1000L * col);
            }
        }

        return Long.toString(total);
    }

    @Override
    String solvePartTwo(String inputData) {
        String[] lines = inputData.trim().split("\\R");
        int height = lines.length;
        int width = lines[0].length();
        int[] domains = new int[height * width];
        int allShapes = 0;
        int traceCount = 0;

        for (int shape = 0; shape < SHAPE_BY_MASK.length; shape++) {
            if (SHAPE_BY_MASK[shape] != '.') {
                allShapes |= 1 << shape;
            }
        }

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                char tile = lines[row].charAt(col);
                if (tile != '#') {
                    domains[row * width + col] =
                            tile == '.' ? allShapes : 1 << connectionMask(tile);
                    traceCount++;
                }
            }
        }

        int[] repaired = repairCircuit(domains, height, width, traceCount);
        if (repaired == null) {
            throw new IllegalArgumentException("No single circuit fits the board");
        }

        long total = 0;
        for (int cell = 0; cell < repaired.length; cell++) {
            if (repaired[cell] != 0) {
                int shape = Integer.numberOfTrailingZeros(repaired[cell]);
                long factor = 1L + cell / width + 1000L * (cell % width);
                total += baseTime(SHAPE_BY_MASK[shape]) * factor;
            }
        }
        return Long.toString(total);
    }
}