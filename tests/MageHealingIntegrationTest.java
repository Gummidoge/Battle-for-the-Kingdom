import exception.InvalidActionException;
import model.*;
import model.Character;
import service.CombatController;
import service.GameManager;
import java.util.List;

/** Tests Mage healing and GameManager action consumption against real model classes. */
public final class MageHealingIntegrationTest {
    private static int passed;
    private interface Action { void run() throws Exception; }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        ++passed;
        System.out.println("PASS: " + message);
    }
    private static void invalid(Action action, String message) throws Exception {
        try { action.run(); }
        catch (InvalidActionException expected) { check(true, message); return; }
        throw new AssertionError("Expected InvalidActionException: " + message);
    }
    private static class Fixture {
        Player p1 = new Player(1), p2 = new Player(2);
        Mage m1 = new Mage(p1), m2 = new Mage(p2);
        Warrior w1 = new Warrior(p1), w2 = new Warrior(p2);
        Archer a1 = new Archer(p1), a2 = new Archer(p2);
        Battlefield board = new Battlefield(8, 8);
        GameManager game;
        List<Character> units;
        Fixture() {
            p1.addCharacter(w1); p1.addCharacter(a1); p1.addCharacter(m1);
            p2.addCharacter(w2); p2.addCharacter(a2); p2.addCharacter(m2);
            units = List.of(w1, a1, m1, w2, a2, m2);
            game = new GameManager(p1, p2, board);
            m1.move(new Coordinate(3, 3));
            w1.move(new Coordinate(3, 4));
            a1.move(new Coordinate(3, 5));
            m2.move(new Coordinate(5, 3));
            w2.move(new Coordinate(5, 4));
        }
    }
    public static void main(String[] args) throws Exception {
        CombatController combat = new CombatController();
        Fixture f = new Fixture();
        f.w1.takeDamage(35);
        check(f.game.getCharacters().contains(f.m1), "GameManager includes Mage in unit roster");
        check(f.game.selectCharacter(f.m1), "Player one selects Mage");
        f.game.useSpecialAbility(f.w1);
        check(f.w1.getCurrentHealth() == 85, "GameManager heals adjacent ally by 20");
        check(f.m1.getHealCharge() == 1, "Successful heal consumes exactly one charge");
        invalid(() -> f.game.useSpecialAbility(f.a1), "Second action in same turn rejected");
        f.game.endTurn();
        f.game.pass();
        check(f.game.selectCharacter(f.m1), "Mage selected on later turn");
        f.a1.takeDamage(30);
        f.game.useSpecialAbility(f.a1);
        check(f.a1.getCurrentHealth() == 60, "Two-tile straight-line ally heal works");
        check(f.m1.getHealCharge() == 0, "Second heal uses final charge");
        f.game.endTurn();
        f.game.pass();
        check(f.game.selectCharacter(f.m1), "Mage can be selected when out of charges");
        invalid(() -> f.game.useSpecialAbility(f.w1), "Third heal rejected after charges exhausted");
        check(f.m1.getHealCharge() == 0, "Rejected heal does not change charges");
        f.game.defend();
        check(f.m1.isDefending(), "Failed healing does not consume action");

        Fixture enemy = new Fixture();
        enemy.w2.move(new Coordinate(3, 4));
        invalid(() -> combat.heal(enemy.m1, enemy.w2, enemy.board, enemy.units), "Enemy healing rejected");
        check(enemy.m1.getHealCharge() == 2, "Invalid enemy heal preserves charges");
        enemy.w1.move(new Coordinate(3, 6));
        invalid(() -> combat.heal(enemy.m1, enemy.w1, enemy.board, enemy.units), "Beyond two-tile range rejected");
        enemy.w1.move(new Coordinate(4, 4));
        invalid(() -> combat.heal(enemy.m1, enemy.w1, enemy.board, enemy.units), "Diagonal heal rejected");
        enemy.w1.move(new Coordinate(3, 4));
        enemy.w1.takeDamage(100);
        invalid(() -> combat.heal(enemy.m1, enemy.w1, enemy.board, enemy.units), "Eliminated ally cannot be healed");
        invalid(() -> combat.heal(enemy.m1, null, enemy.board, enemy.units), "Null healing target rejected");
        enemy.m1.takeDamage(15);
        combat.heal(enemy.m1, enemy.m1, enemy.board, enemy.units);
        check(enemy.m1.getCurrentHealth() == 60, "Self-healing is allowed and capped at maximum HP");
        check(enemy.m1.getHealCharge() == 1, "Self-healing consumes a charge");

        Fixture cap = new Fixture();
        cap.w1.takeDamage(5);
        combat.heal(cap.m1, cap.w1, cap.board, cap.units);
        check(cap.w1.getCurrentHealth() == cap.w1.getMaximumHealth(), "Healing cannot exceed maximum HP");

        Fixture unaffiliated = new Fixture();
        Warrior outsider = new Warrior(unaffiliated.p1);
        outsider.move(new Coordinate(3, 4));
        invalid(() -> combat.heal(unaffiliated.m1, outsider, unaffiliated.board, unaffiliated.units), "Unit outside battlefield roster rejected");
        check(unaffiliated.m1.getHealCharge() == 2, "Invalid roster target preserves charges");
        System.out.println("ALL MAGE INTEGRATION TESTS PASSED: " + passed);
    }
}
