import app.ConsoleGame;
import model.Archer;
import model.Battlefield;
import model.Character;
import model.Coordinate;
import model.Mage;
import model.Player;
import model.Warrior;
import service.GameManager;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Drives the REAL console interface through a complete three-character elimination victory. */
public class ConsoleGameFullMatchTest {
    public static void main(String[] args) throws Exception {
        Player p1 = new Player(1), p2 = new Player(2);
        Warrior w1 = new Warrior(p1), w2 = new Warrior(p2);
        Archer a1 = new Archer(p1), a2 = new Archer(p2);
        Mage m1 = new Mage(p1), m2 = new Mage(p2);
        p1.addCharacter(w1); p1.addCharacter(a1); p1.addCharacter(m1);
        p2.addCharacter(w2); p2.addCharacter(a2); p2.addCharacter(m2);
        Battlefield battlefield = new Battlefield(8, 8);
        // Test setup: damaged units are positioned to exercise all three attacks.
        w1.move(new Coordinate(3, 4)); w2.move(new Coordinate(3, 5));
        a1.move(new Coordinate(2, 4)); a2.move(new Coordinate(2, 6));
        m1.move(new Coordinate(0, 4)); m2.move(new Coordinate(1, 4));
        w2.takeDamage(80); a2.takeDamage(50); m2.takeDamage(40);
        GameManager game = new GameManager(p1, p2, battlefield);
        String commands = String.join("\n",
                "select 4", // Cannot select enemy on P1's turn.
                "select 1", "attack 4", "end",
                "select 6", "end",
                "select 2", "attack 5", "end",
                "select 6", "end",
                "select 3", "attack 6", "") ;
        PrintStream old = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            new ConsoleGame(new Scanner(commands), game).run();
        } finally {
            System.setOut(old);
        }
        String transcript = output.toString(StandardCharsets.UTF_8);
        assertContains(transcript, "Cannot select that unit");
        assertContains(transcript, "Player 1 wins!");
        if (!game.isGameOver() || !p2.hasLost() || p1.hasLost()) {
            throw new AssertionError("Complete match did not reach correct victory");
        }
        if (w2.getCurrentHealth() != 0 || a2.getCurrentHealth() != 0 || m2.getCurrentHealth() != 0) {
            throw new AssertionError("All opposing units must be eliminated");
        }
        System.out.println("PASS: Complete two-player console match ends with Player 1 victory");
        System.out.println("PASS: Enemy selection blocked and all three enemy classes eliminated");
    }
    private static void assertContains(String text, String expected) {
        if (!text.contains(expected)) throw new AssertionError("Missing output: " + expected + "\n" + text);
    }
}
