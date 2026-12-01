package service;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.function.BiPredicate;

/**
 * Finds valid movement paths using Breadth-First Search.
 *
 * Movement is restricted to four cardinal directions.
 * Blocked and occupied cells cannot be traversed.
 */
public final class Pathfinder {

    private static final int[][] DIRECTIONS = {
        {-1, 0},
        {1, 0},
        {0, -1},
        {0, 1}
    };

    private Pathfinder() {
    }

    private record Position(int row, int col) {
    }

    private record Node(Position position, int distance) {
    }

    public static boolean hasPath(
            int startRow,
            int startCol,
            int targetRow,
            int targetCol,
            int maxSteps,
            BiPredicate<Integer, Integer> canEnter) {

        if (maxSteps < 0 || canEnter == null) {
            return false;
        }

        Position start = new Position(startRow, startCol);
        Position target = new Position(targetRow, targetCol);

        if (start.equals(target)) {
            return true;
        }

        if (!canEnter.test(targetRow, targetCol)) {
            return false;
        }

        Queue<Node> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();

        queue.add(new Node(start, 0));
        visited.add(start);

        while (!queue.isEmpty()) {

            Node current = queue.remove();

            if (current.position().equals(target)) {
                return true;
            }

            if (current.distance() >= maxSteps) {
                continue;
            }

            for (int[] direction : DIRECTIONS) {

                int nextRow =
                    current.position().row() + direction[0];

                int nextCol =
                    current.position().col() + direction[1];

                Position next = new Position(nextRow, nextCol);

                if (visited.contains(next)) {
                    continue;
                }

                if (!canEnter.test(nextRow, nextCol)) {
                    continue;
                }

                visited.add(next);

                queue.add(
                    new Node(next, current.distance() + 1)
                );
            }
        }

        return false;
    }
}
