import model.*;
import model.Character;
import service.TurnMovementCoordinator;
import exception.InvalidMoveException;
import java.util.List;

public class TurnMovementTest {

    public static void main(String[] args) throws Exception {
        Player p1 = new Player(1);
        Player p2 = new Player(2);

        Warrior w1 = new Warrior(p1);
        Warrior w2 = new Warrior(p2);

        p1.addCharacter(w1);
        p2.addCharacter(w2);

        Battlefield board = new Battlefield(8, 8);
        List<Character> units = List.of(w1, w2);

        TurnMovementCoordinator turns =
            new TurnMovementCoordinator();

        turns.beginTurn(p1);

        try {
            turns.moveCharacter(
                w2, new Coordinate(7, 4), board, units);
            throw new AssertionError("Wrong player allowed");
        } catch (InvalidMoveException expected) {
            System.out.println("PASS: Wrong player rejected");
        }

        try {
            turns.moveCharacter(
                w1, new Coordinate(0, 3), board, units);
            throw new AssertionError("Invalid move allowed");
        } catch (InvalidMoveException expected) {
            if (turns.hasMoved()) {
                throw new AssertionError("Invalid move consumed movement");
            }
            System.out.println("PASS: Invalid move does not consume movement");
        }

        turns.moveCharacter(
            w1, new Coordinate(0, 1), board, units);

        if (!turns.hasMoved()) {
            throw new AssertionError("Successful movement not recorded");
        }
        System.out.println("PASS: Valid movement recorded");

        try {
            turns.moveCharacter(
                w1, new Coordinate(0, 2), board, units);
            throw new AssertionError("Second movement allowed");
        } catch (InvalidMoveException expected) {
            System.out.println("PASS: Second movement rejected");
        }

        turns.beginTurn(p2);
        turns.moveCharacter(
            w2, new Coordinate(7, 4), board, units);
        System.out.println("PASS: New player's movement enabled");

        System.out.println("ALL TURN MOVEMENT TESTS PASSED");
    }
}
