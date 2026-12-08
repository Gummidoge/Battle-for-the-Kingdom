import model.*;
import model.Character;
import service.MovementController;
import exception.InvalidMoveException;
import java.util.List;

public class RealMovementIntegrationTest {

    public static void main(String[] args) throws Exception {
        Battlefield board = new Battlefield(8, 8);
        Player p1 = new Player(1);
        Player p2 = new Player(2);

        Warrior warrior = new Warrior(p1);
        Warrior enemy = new Warrior(p2);
        MovementController controller = new MovementController();

        List<Character> characters = List.of(warrior, enemy);

        controller.moveCharacter(
            warrior, new Coordinate(0, 2), board, characters);

        if (!warrior.getPosition().equals(new Coordinate(0, 2))) {
            throw new AssertionError("Edge movement failed");
        }
        System.out.println("PASS: Edge movement");

        board.setTile(new Coordinate(2, 3), new ObstacleTile());
        warrior.move(new Coordinate(2, 2));

        try {
            controller.moveCharacter(
                warrior, new Coordinate(2, 3), board, characters);
            throw new AssertionError("Obstacle movement allowed");
        } catch (InvalidMoveException expected) {
            if (!warrior.getPosition().equals(new Coordinate(2, 2))) {
                throw new AssertionError("Position changed after invalid move");
            }
            System.out.println("PASS: Obstacle rejected");
        }

        warrior.move(new Coordinate(0, 0));
        enemy.move(new Coordinate(0, 1));

        try {
            controller.moveCharacter(
                warrior, new Coordinate(0, 1), board, characters);
            throw new AssertionError("Occupied destination allowed");
        } catch (InvalidMoveException expected) {
            if (!warrior.getPosition().equals(new Coordinate(0, 0))) {
                throw new AssertionError("Position changed after invalid move");
            }
            System.out.println("PASS: Occupied destination rejected");
        }

        System.out.println("ALL REAL MOVEMENT TESTS PASSED");
    }
}
