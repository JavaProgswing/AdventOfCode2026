import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Solution10 extends Solution {
    // Directions are up, left, down, right.
    private static final int[] ROW_STEP = {-1, 0, 1, 0};
    private static final int[] COL_STEP = {0, -1, 0, 1};
    private static final int UNREACHABLE = Integer.MAX_VALUE;
    private static final int FOUND = -1;
    private static final int CACHE_LIMIT = 100_000;

    public Solution10() {
        super(10);
    }

    public static void main(String[] args) {
        Solution10 solution = new Solution10();
        solution.testPartTwo();
    }

    @Override
    String solvePartOne(String inputData) {
        return solveRegions(inputData, false);
    }

    @Override
    String solvePartTwo(String inputData) {
        return solveRegions(inputData, true);
    }

    private static String solveRegions(String inputData, boolean broadcastMode) {
        BigInteger product = BigInteger.ONE;
        String[] regions = inputData.trim().split("\\R(?:[ \\t]*\\R)+");

        for (String region : regions) {
            Board board = new Board(region.split("\\R"));
            long instructions = broadcastMode
                    ? minimumBroadcastInstructions(board)
                    : minimumIndividualInstructions(board);
            product = product.multiply(BigInteger.valueOf(instructions));
        }

        return product.toString();
    }

    private static long minimumIndividualInstructions(Board board) {
        int cells = board.shelter.length;
        int source = cells;
        int sink = source + 1;
        int robotCount = board.start.length;

        List<List<Edge>> graph = new ArrayList<>();
        for (int node = 0; node <= sink; node++) {
            graph.add(new ArrayList<>());
        }

        for (int cell : board.start) {
            addEdge(graph, source, cell, 1, 0);
        }

        for (int cell = 0; cell < cells; cell++) {
            if (board.shelter[cell]) {
                addEdge(graph, cell, sink, 1, 0);
            }

            for (int direction = 0; direction < 4; direction++) {
                int next = board.destination[direction][cell];
                if (next != cell) {
                    addEdge(graph, cell, next, robotCount, 1);
                }
            }
        }

        int[] distance = new int[graph.size()];
        int[] previousNode = new int[graph.size()];
        Edge[] previousEdge = new Edge[graph.size()];
        boolean[] inQueue = new boolean[graph.size()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        long total = 0;

        for (int sent = 0; sent < robotCount; sent++) {
            Arrays.fill(distance, UNREACHABLE);
            Arrays.fill(previousEdge, null);
            distance[source] = 0;
            queue.addLast(source);
            inQueue[source] = true;

            // Reverse residual edges can have negative costs.
            while (!queue.isEmpty()) {
                int from = queue.removeFirst();
                inQueue[from] = false;

                for (Edge edge : graph.get(from)) {
                    if (edge.capacity == 0) {
                        continue;
                    }

                    int candidate = distance[from] + edge.cost;
                    if (candidate < distance[edge.to]) {
                        distance[edge.to] = candidate;
                        previousNode[edge.to] = from;
                        previousEdge[edge.to] = edge;

                        if (!inQueue[edge.to]) {
                            queue.addLast(edge.to);
                            inQueue[edge.to] = true;
                        }
                    }
                }
            }

            if (previousEdge[sink] == null) {
                throw new IllegalArgumentException(
                        "The region cannot shelter every robot");
            }

            for (int node = sink; node != source; node = previousNode[node]) {
                Edge edge = previousEdge[node];
                edge.capacity--;
                graph.get(node).get(edge.reverseIndex).capacity++;
            }

            total += distance[sink];
        }

        return total;
    }

    private static void addEdge(
            List<List<Edge>> graph, int from, int to, int capacity, int cost) {
        List<Edge> outgoing = graph.get(from);
        List<Edge> incoming = graph.get(to);

        Edge forward = new Edge(to, incoming.size(), capacity, cost);
        Edge reverse = new Edge(from, outgoing.size(), 0, -cost);

        outgoing.add(forward);
        incoming.add(reverse);
    }

    private static int minimumBroadcastInstructions(Board board) {
        int[] distance = shelterDistances(board);
        boolean[] occupied = new boolean[board.shelter.length];
        RobotPositions initial = new RobotPositions(board.start);

        Set<RobotPositions> onPath = new HashSet<>();
        Map<RobotPositions, Integer> bestDepth = new HashMap<>();
        int limit = lowerBound(board.start, distance);

        while (limit != UNREACHABLE) {
            bestDepth.clear();

            int result = searchBroadcast(
                    initial, 0, limit, board.destination, distance,
                    occupied, onPath, bestDepth);

            if (result == FOUND) {
                return limit;
            }

            limit = result;
        }

        throw new IllegalArgumentException(
                "The region cannot shelter every robot in broadcast mode");
    }

    private static int searchBroadcast(
            RobotPositions state, int depth, int limit, int[][] destination,
            int[] distance, boolean[] occupied, Set<RobotPositions> onPath,
            Map<RobotPositions, Integer> bestDepth) {
        int remaining = lowerBound(state.cells, distance);
        if (remaining == UNREACHABLE) {
            return UNREACHABLE;
        }

        int estimate = depth + remaining;
        if (estimate > limit) {
            return estimate;
        }
        if (remaining == 0) {
            return FOUND;
        }
        if (!onPath.add(state)) {
            return UNREACHABLE;
        }

        Integer previousDepth = bestDepth.get(state);
        if (previousDepth != null && previousDepth <= depth) {
            onPath.remove(state);
            return UNREACHABLE;
        }
        if (previousDepth != null || bestDepth.size() < CACHE_LIMIT) {
            bestDepth.put(state, depth);
        }

        int nextLimit = UNREACHABLE;
        for (int direction = 0; direction < 4; direction++) {
            int[] next = broadcast(
                    state.cells, destination[direction], direction >= 2, occupied);

            if (Arrays.equals(next, state.cells)) {
                continue;
            }

            int result = searchBroadcast(
                    new RobotPositions(next), depth + 1, limit,
                    destination, distance, occupied, onPath, bestDepth);

            if (result == FOUND) {
                onPath.remove(state);
                return FOUND;
            }

            nextLimit = Math.min(nextLimit, result);
        }

        onPath.remove(state);
        return nextLimit;
    }

    private static int[] broadcast(
            int[] positions, int[] destination, boolean reverse,
            boolean[] occupied) {
        int[] next = positions.clone();
        for (int cell : positions) {
            occupied[cell] = true;
        }

        // Process leading robots first so others can enter vacated tiles.
        for (int step = 0; step < positions.length; step++) {
            int index = reverse ? positions.length - 1 - step : step;
            int from = positions[index];
            int to = destination[from];

            if (!occupied[to]) {
                occupied[from] = false;
                occupied[to] = true;
                next[index] = to;
            }
        }

        for (int cell : next) {
            occupied[cell] = false;
        }

        Arrays.sort(next);
        return next;
    }

    private static int lowerBound(int[] positions, int[] distance) {
        int longest = 0;
        for (int cell : positions) {
            longest = Math.max(longest, distance[cell]);
        }
        return longest;
    }

    private static int[] shelterDistances(Board board) {
        int[] distance = new int[board.shelter.length];
        Arrays.fill(distance, UNREACHABLE);
        ArrayDeque<Integer> queue = new ArrayDeque<>();

        for (int cell = 0; cell < board.shelter.length; cell++) {
            if (board.shelter[cell]) {
                distance[cell] = 0;
                queue.addLast(cell);
            }
        }

        while (!queue.isEmpty()) {
            int cell = queue.removeFirst();

            for (int direction = 0; direction < 4; direction++) {
                int next = board.destination[direction][cell];
                if (distance[next] == UNREACHABLE) {
                    distance[next] = distance[cell] + 1;
                    queue.addLast(next);
                }
            }
        }

        return distance;
    }

    private static final class Board {
        final int[][] destination;
        final boolean[] shelter;
        final int[] start;

        Board(String[] grid) {
            int height = grid.length;
            int width = grid[0].length();
            int cells = height * width;
            destination = new int[4][cells];
            shelter = new boolean[cells];
            List<Integer> robots = new ArrayList<>();

            for (int row = 0; row < height; row++) {
                for (int col = 0; col < width; col++) {
                    int cell = row * width + col;
                    char tile = grid[row].charAt(col);

                    if (tile == '@') {
                        robots.add(cell);
                    }
                    shelter[cell] = tile == 'S';

                    for (int direction = 0; direction < 4; direction++) {
                        destination[direction][cell] = cell;
                        int nextRow = row + ROW_STEP[direction];
                        int nextCol = col + COL_STEP[direction];

                        if (tile != '#' && nextRow >= 0 && nextRow < height
                                && nextCol >= 0 && nextCol < width
                                && grid[nextRow].charAt(nextCol) != '#') {
                            destination[direction][cell] = nextRow * width + nextCol;
                        }
                    }
                }
            }

            start = new int[robots.size()];
            for (int index = 0; index < start.length; index++) {
                start[index] = robots.get(index);
            }
        }
    }

    private static final class Edge {
        final int to;
        final int reverseIndex;
        final int cost;
        int capacity;

        Edge(int to, int reverseIndex, int capacity, int cost) {
            this.to = to;
            this.reverseIndex = reverseIndex;
            this.capacity = capacity;
            this.cost = cost;
        }
    }

    private static final class RobotPositions {
        final int[] cells;
        private final int hash;

        RobotPositions(int[] cells) {
            this.cells = cells;
            hash = Arrays.hashCode(cells);
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof RobotPositions)) {
                return false;
            }
            RobotPositions positions = (RobotPositions) other;
            return Arrays.equals(cells, positions.cells);
        }
    }
}