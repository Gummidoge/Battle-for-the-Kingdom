import exception.InvalidActionException;
import model.*;
import model.Character;
import service.GameManager;

/** Regression checks for movement/action ownership, combat, defenses and cooldowns. */
public class GameManagerIntegrationTest {
    private static int passed = 0;
    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
        System.out.println("PASS: " + description);
        passed++;
    }
    private interface Action { void run() throws Exception; }
    private static void invalid(Action action, String description) throws Exception {
        try { action.run(); }
        catch (InvalidActionException expected) { check(true, description); return; }
        throw new AssertionError("Expected InvalidActionException: " + description);
    }
    private static class Fixture {
        Player p1 = new Player(1), p2 = new Player(2);
        Warrior w1 = new Warrior(p1), w2 = new Warrior(p2);
        Archer a1 = new Archer(p1), a2 = new Archer(p2);
        Battlefield board = new Battlefield(8,8);
        GameManager game;
        Fixture() {
            p1.addCharacter(w1); p1.addCharacter(a1);
            p2.addCharacter(w2); p2.addCharacter(a2);
            game = new GameManager(p1,p2,board);
        }
    }
    public static void main(String[] args) throws Exception {
        Fixture f = new Fixture();
        check(!f.game.selectCharacter(f.w2), "Enemy unit cannot be selected");
        check(f.game.selectCharacter(f.w1), "Own unit can be selected");
        f.w1.move(new Coordinate(3,3));
        f.w2.move(new Coordinate(3,4));
        f.game.attack(f.w2);
        check(f.w2.getCurrentHealth()==75, "GameManager routes normal attacks");
        invalid(() -> f.game.attack(f.w2), "Second action rejected");
        f.game.endTurn();
        check(f.game.getCurrentPlayer()==f.p2, "Turn changes to player two");
        check(f.game.selectCharacter(f.w2), "Player two selects its own unit");
        f.game.defend();
        check(f.w2.isDefending(), "Defend routed successfully");
        f.game.endTurn();

        Fixture shield = new Fixture();
        check(shield.game.selectCharacter(shield.w1), "Warrior selected for Shield");
        shield.game.useSpecialAbility(null);
        check(shield.w1.isShielded(), "Shield routed via combat controller");
        invalid(() -> shield.game.defend(), "Second action after Shield rejected");
        shield.game.endTurn();
        check(shield.game.selectCharacter(shield.w2), "Opponent selected");
        shield.game.endTurn();
        check(shield.game.selectCharacter(shield.w1), "Warrior reselected");
        shield.game.defend();
        check(shield.w1.isDefending() && !shield.w1.isShielded(), "Defense resets before next turn");
        shield.game.endTurn();

        Fixture archer = new Fixture();
        archer.a1.move(new Coordinate(4,1));
        archer.w2.move(new Coordinate(4,3));
        check(archer.game.selectCharacter(archer.a1), "Archer selected for Power Shot");
        archer.game.useSpecialAbility(archer.w2);
        check(archer.w2.getCurrentHealth()==65, "GameManager routes Power Shot damage");
        check(archer.a1.getPowerShotCooldown()==3, "Power Shot starts at cooldown three");
        archer.game.endTurn();
        check(archer.a1.getPowerShotCooldown()==3, "No immediate cooldown decrement after firing");
        archer.game.pass();
        check(archer.a1.getPowerShotCooldown()==2, "Cooldown ticks on owner's next turn");
        check(archer.game.selectCharacter(archer.a1), "Archer selected next turn");
        invalid(() -> archer.game.useSpecialAbility(archer.w2), "Power Shot blocked during cooldown");
        archer.game.pass();
        archer.game.pass();
        check(archer.a1.getPowerShotCooldown()==1, "Cooldown ticks even without selecting archer");
        archer.game.pass();
        archer.game.pass();
        check(archer.a1.getPowerShotCooldown()==0, "Power Shot ready on third later turn");

        Fixture victory = new Fixture();
        victory.w2.takeDamage(100);
        victory.a2.takeDamage(100);
        victory.game.checkVictory();
        check(victory.game.isGameOver(), "All opposing units eliminated ends game");
        check(!victory.game.selectCharacter(victory.w1), "No selection after game over");
        System.out.println("ALL GAME MANAGER INTEGRATION TESTS PASSED: " + passed);
    }
}
