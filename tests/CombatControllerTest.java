import exception.InvalidActionException;
import model.*;
import model.Character;
import service.CombatController;
import java.util.List;

public class CombatControllerTest {
    private static int passed = 0;
    private static final CombatController combat = new CombatController();

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
        passed++;
        System.out.println("PASS: " + description);
    }

    private static void invalid(String description, RunnableWithException action) throws Exception {
        try {
            action.run();
            throw new AssertionError("Expected InvalidActionException: " + description);
        } catch (InvalidActionException expected) {
            check(true, description);
        }
    }
    private interface RunnableWithException { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        Player p1 = new Player(1);
        Player p2 = new Player(2);
        Battlefield board = new Battlefield(8, 8);
        Warrior w1 = new Warrior(p1);
        Warrior w2 = new Warrior(p2);
        Archer archer = new Archer(p1);
        List<Character> units = List.of(w1, w2, archer);

        w1.move(new Coordinate(0,0));
        w2.move(new Coordinate(0,1));
        combat.attack(w1,w2,board,units);
        check(w2.getCurrentHealth()==75,"Normal Warrior attack deals 25 damage");
        invalid("Friendly fire rejected", () -> combat.attack(w1,archer,board,units));
        w2.move(new Coordinate(1,1));
        invalid("Diagonal attack rejected", () -> combat.attack(w1,w2,board,units));
        w2.move(new Coordinate(0,3));
        invalid("Out-of-range melee rejected", () -> combat.attack(w1,w2,board,units));

        archer.move(new Coordinate(2,0));
        w2.move(new Coordinate(2,3));
        combat.attack(archer,w2,board,units);
        check(w2.getCurrentHealth()==55,"Archer normal attack deals 20 at range three");
        board.setTile(new Coordinate(2,1),new ObstacleTile());
        invalid("Obstacle blocks ranged attack",() -> combat.attack(archer,w2,board,units));
        board.setTile(new Coordinate(2,1),new FloorTile());
        w1.move(new Coordinate(2,2));
        invalid("Living character blocks ranged attack",() -> combat.attack(archer,w2,board,units));
        w1.move(new Coordinate(0,0));
        combat.powerShot(archer,w2,board,units);
        check(w2.getCurrentHealth()==20,"Power Shot deals 35 damage");
        invalid("Power Shot cooldown enforced",() -> combat.powerShot(archer,w2,board,units));
        w2.move(new Coordinate(6,6));
        invalid("Out-of-range Power Shot rejected",() -> combat.powerShot(archer,w2,board,units));
        combat.defend(w1);
        check(w1.isDefending(),"Defend state activates");
        invalid("Duplicate Defend rejected",() -> combat.defend(w1));
        invalid("Shield cannot combine with Defend",() -> combat.shield(w1));
        w1.resetDefense();
        combat.shield(w1);
        check(w1.isShielded(),"Warrior Shield activates");
        invalid("Defend cannot combine with Shield",() -> combat.defend(w1));
        System.out.println("ALL COMBAT TESTS PASSED: " + passed);
    }
}
