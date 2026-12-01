import exception.InvalidMoveException;
import exception.InvalidActionException;

public class ExceptionTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(boolean condition, String name) {
        if (condition) {
            System.out.println("PASS: " + name);
            passed++;
        } else {
            System.out.println("FAIL: " + name);
            failed++;
        }
    }

    public static void main(String[] args) {

        // Test 1: Invalid movement exception
        try {
            throw new InvalidMoveException("Movement blocked");
        } catch (InvalidMoveException e) {
            check("Movement blocked".equals(e.getMessage()),
                  "InvalidMoveException message");
        }

        // Test 2: Invalid action exception
        try {
            throw new InvalidActionException("Invalid attack");
        } catch (InvalidActionException e) {
            check("Invalid attack".equals(e.getMessage()),
                  "InvalidActionException message");
        }

        // Test 3: Movement exception preserves cause
        Throwable cause = new IllegalArgumentException("Invalid position");

        InvalidMoveException moveException =
            new InvalidMoveException("Movement failed", cause);

        check(moveException.getCause() == cause,
              "InvalidMoveException preserves cause");

        // Test 4: Action exception preserves cause
        InvalidActionException actionException =
            new InvalidActionException("Action failed", cause);

        check(actionException.getCause() == cause,
              "InvalidActionException preserves cause");

        System.out.println("\nTests passed: " + passed);
        System.out.println("Tests failed: " + failed);

        if (failed > 0) {
            System.exit(1);
        }

        System.out.println("All exception tests passed!");
    }
}
