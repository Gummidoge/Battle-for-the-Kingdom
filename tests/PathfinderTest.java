import service.Pathfinder;
import java.util.function.BiPredicate;

public class PathfinderTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final boolean[][] blocked =
        new boolean[8][8];

    private static final BiPredicate<Integer, Integer>
        CAN_ENTER = (row, col) ->
            row >= 0 && row < 8 &&
            col >= 0 && col < 8 &&
            !blocked[row][col];

    private static void check(
            boolean condition, String name) {

        if (condition) {
            System.out.println("PASS: " + name);
            passed++;
        } else {
            System.out.println("FAIL: " + name);
            failed++;
        }
    }

    public static void main(String[] args) {

        blocked[2][3] = true;
        blocked[4][4] = true;

        check(Pathfinder.hasPath(0, 0, 0, 2, 2, CAN_ENTER),
              "Valid horizontal movement");

        check(Pathfinder.hasPath(0, 0, 2, 0, 2, CAN_ENTER),
              "Valid vertical movement");

        check(!Pathfinder.hasPath(0, 0, 1, 1, 1, CAN_ENTER),
              "Diagonal movement cannot count as one step");

        check(Pathfinder.hasPath(0, 0, 1, 1, 2, CAN_ENTER),
              "Two cardinal steps reach diagonal destination");

        check(!Pathfinder.hasPath(0, 0, 0, 3, 2, CAN_ENTER),
              "Movement range enforced");

        check(!Pathfinder.hasPath(0, 0, -1, 0, 2, CAN_ENTER),
              "Negative boundary rejected");

        check(!Pathfinder.hasPath(7, 7, 8, 7, 2, CAN_ENTER),
              "Upper boundary rejected");

        check(!Pathfinder.hasPath(2, 2, 2, 3, 3, CAN_ENTER),
              "Obstacle destination rejected");

        check(Pathfinder.hasPath(2, 2, 3, 4, 3, CAN_ENTER),
              "Valid three-step path around obstacle");

        check(!Pathfinder.hasPath(2, 2, 2, 4, 3, CAN_ENTER),
              "Obstacle detour exceeds movement range");

        check(Pathfinder.hasPath(2, 2, 2, 4, 4, CAN_ENTER),
              "Obstacle detour succeeds with sufficient range");

        check(Pathfinder.hasPath(0, 0, 0, 0, 0, CAN_ENTER),
              "Zero-distance movement allowed");

        check(!Pathfinder.hasPath(0, 0, 0, 1, 0, CAN_ENTER),
              "Zero movement range enforced");

        // Simulate an occupied square.
        blocked[0][1] = true;

        check(!Pathfinder.hasPath(0, 0, 0, 1, 3, CAN_ENTER),
              "Occupied destination rejected");

        check(!Pathfinder.hasPath(0, 0, 0, 2, 2, CAN_ENTER),
              "Cannot pass through occupied square");

        // Completely surround the starting character.
        blocked[1][0] = true;

        check(!Pathfinder.hasPath(0, 0, 3, 3, 20, CAN_ENTER),
              "Unreachable destination rejected");

        check(!Pathfinder.hasPath(0, 0, 0, 0, -1, CAN_ENTER),
              "Negative movement range rejected");

        System.out.println("\nTests passed: " + passed);
        System.out.println("Tests failed: " + failed);

        if (failed > 0) {
            System.exit(1);
        }

        System.out.println("All pathfinding tests passed!");
    }
}
