import model.*;
import model.Character;
import service.*;
import app.ConsoleGame;
import exception.*;
import java.util.*;
import java.io.*;

/** Requirements-based verification. FAILs expose gaps; no production code is modified. */
public class RubricGameplayTest {
    private static int passes=0, fails=0;
    private interface Check { void run() throws Exception; }
    private static void test(String label, Check c) {
        try { c.run(); passes++; System.out.println("PASS | " + label); }
        catch (Throwable e) { fails++; System.out.println("FAIL | " + label + " | " + e.getClass().getSimpleName() + ": " + e.getMessage()); }
    }
    private static void require(boolean b, String msg) { if (!b) throw new AssertionError(msg); }
    private static void rejected(Check c) throws Exception {
        try { c.run(); } catch (InvalidMoveException | InvalidActionException | IllegalArgumentException | IllegalStateException e) { return; }
        throw new AssertionError("Invalid operation unexpectedly succeeded");
    }
    private static class Setup {
        Player p1=new Player(1), p2=new Player(2);
        Warrior w1=new Warrior(p1), w2=new Warrior(p2);
        Archer a1=new Archer(p1), a2=new Archer(p2);
        Mage m1=new Mage(p1), m2=new Mage(p2);
        Battlefield board=new Battlefield(8,8);
        GameManager manager;
        Setup() {
            p1.addCharacter(w1); p1.addCharacter(a1); p1.addCharacter(m1);
            p2.addCharacter(w2); p2.addCharacter(a2); p2.addCharacter(m2);
            board.setTile(new Coordinate(2,3),new ObstacleTile());
            board.setTile(new Coordinate(4,4),new ObstacleTile());
            manager=new GameManager(p1,p2,board);
        }
    }
    private static boolean at(Character c,int r,int col) { return c.getPosition().equals(new Coordinate(r,col)); }
    private static String render(Setup s) throws Exception {
        ByteArrayOutputStream buf=new ByteArrayOutputStream(); PrintStream old=System.out;
        try { System.setOut(new PrintStream(buf,true,"UTF-8")); s.board.printBattlefield(s.p1.getCharacters(),s.p2.getCharacters()); }
        finally { System.setOut(old); }
        return buf.toString("UTF-8");
    }
    public static void main(String[] args) throws Exception {
        test("§3 board 8x8",()->{Setup s=new Setup();require(s.board.getRows()==8 && s.board.getCols()==8,"Incorrect dimensions");});
        test("§3 one Warrior Archer Mage per player",()->{Setup s=new Setup(); require(s.p1.getCharacters().size()==3&&s.p2.getCharacters().size()==3,"Incorrect roster");});
        test("§3 exact prescribed start positions",()->{Setup s=new Setup();require(at(s.w1,0,0)&&at(s.a1,0,1)&&at(s.m1,0,2)&&at(s.w2,7,5)&&at(s.a2,7,6)&&at(s.m2,7,7),"Wrong starting position");});
        test("§3 obstacles at (2,3) and (4,4)",()->{Setup s=new Setup();require(!s.board.isTraversable(new Coordinate(2,3))&&!s.board.isTraversable(new Coordinate(4,4)),"Missing obstacle");});
        test("§4 all character stats match rubric",()->{Setup s=new Setup();require(s.w1.getMaximumHealth()==100&&s.w1.getAttackStrength()==25&&s.w1.getMovementRange()==2&&s.w1.getAttackRange()==1,"Warrior stats");require(s.a1.getMaximumHealth()==70&&s.a1.getAttackStrength()==20&&s.a1.getMovementRange()==3&&s.a1.getAttackRange()==3,"Archer stats");require(s.m1.getMaximumHealth()==60&&s.m1.getAttackStrength()==30&&s.m1.getMovementRange()==2&&s.m1.getAttackRange()==1,"Mage stats");});
        test("§8 two potions each: Warrior 1, Archer 1, Mage 0",()->{Setup s=new Setup();for(Player p:new Player[]{s.p1,s.p2}){List<Character> cs=p.getCharacters();require(cs.get(0).getInventory().getItemCount()==1&&cs.get(1).getInventory().getItemCount()==1&&cs.get(2).getInventory().getItemCount()==0,"Wrong starting potions");}});
        test("§8 inventory capacity three",()->{Setup s=new Setup();for(Character c:s.manager.getCharacters())require(c.getInventory().getCapacity()==3,"Inventory cap not 3");});
        test("§3 Player 1 begins",()->{Setup s=new Setup();require(s.manager.getCurrentPlayer()==s.p1,"Incorrect first player");});
        test("§7 players alternate on pass",()->{Setup s=new Setup();s.manager.pass();require(s.manager.getCurrentPlayer()==s.p2,"No switch to P2");s.manager.pass();require(s.manager.getCurrentPlayer()==s.p1,"No switch to P1");});
        test("§7 cannot select enemy character",()->{Setup s=new Setup();require(!s.manager.selectCharacter(s.w2),"Enemy selection allowed");});
        test("§7 only one action allowed per turn",()->{Setup s=new Setup();require(s.manager.selectCharacter(s.w1),"Select failed");s.manager.defend();rejected(()->s.manager.defend());});
        test("§7 rejected attack does not consume action",()->{Setup s=new Setup();s.manager.selectCharacter(s.w1);rejected(()->s.manager.attack(s.w2));s.manager.defend();require(s.w1.isDefending(),"Rejected attack consumed action");});
        test("§5 can't cross obstacles",()->{Setup s=new Setup();s.w1.move(new Coordinate(2,2));s.manager.selectCharacter(s.w1);rejected(()->s.manager.moveActiveCharacter(new Coordinate(2,4)));});
        test("§5 can't end on occupied square",()->{Setup s=new Setup();s.manager.selectCharacter(s.w1);rejected(()->s.manager.moveActiveCharacter(s.a1.getPosition()));});
        test("§5 cannot exceed movement distance",()->{Setup s=new Setup();s.manager.selectCharacter(s.w1);rejected(()->s.manager.moveActiveCharacter(new Coordinate(2,2)));});
        test("§6 Warrior normal attack deals 25",()->{Setup s=new Setup();s.w1.move(new Coordinate(3,3));s.w2.move(new Coordinate(3,4));s.manager.selectCharacter(s.w1);s.manager.attack(s.w2);require(s.w2.getCurrentHealth()==75,"Wrong damage");});
        test("§6 Archer ranged attacks blocked by obstacles",()->{Setup s=new Setup();s.a1.move(new Coordinate(2,1));s.w2.move(new Coordinate(2,4));s.manager.selectCharacter(s.a1);rejected(()->s.manager.attack(s.w2));});
        test("§6 damage never makes HP negative",()->{Setup s=new Setup();s.w2.takeDamage(999);require(s.w2.getCurrentHealth()==0,"Negative HP");});
        test("§6 eliminated units do not block other units' line-of-sight",()->{Setup s=new Setup();s.a1.move(new Coordinate(3,0));s.w1.move(new Coordinate(3,1));s.w1.takeDamage(200);s.w2.move(new Coordinate(3,2));s.manager.selectCharacter(s.a1);s.manager.attack(s.w2);require(s.w2.getCurrentHealth()==80,"Dead character blocked attack");});
        test("§6 eliminated units REMOVED from console board",()->{Setup s=new Setup();s.w1.takeDamage(999);ByteArrayOutputStream output=new ByteArrayOutputStream();PrintStream previous=System.out;try{System.setOut(new PrintStream(output,true,"UTF-8"));new ConsoleGame(new Scanner("board\nquit\n"),s.manager).run();}finally{System.setOut(previous);}String text=output.toString("UTF-8");require(text.contains("0  . A M"),"Eliminated Warrior still on console board or board layout changed");});
        test("§7 Defend reduces damage 25% (round down)",()->{Setup s=new Setup();s.w1.defend();s.w1.takeDamage(20);require(s.w1.getCurrentHealth()==85,"Expected 15 damage from 20");});
        test("§4 Warrior Shield reduces damage by 50%",()->{Setup s=new Setup();s.w1.useSpecialAbility(null);s.w1.takeDamage(20);require(s.w1.getCurrentHealth()==90,"Expected 10 damage");});
        test("§4 Shield expires on damage",()->{Setup s=new Setup();s.w1.useSpecialAbility(null);s.w1.takeDamage(10);require(!s.w1.isShielded(),"Shield persisted");});
        test("§4 Archer Power Shot deals 35",()->{Setup s=new Setup();s.a1.move(new Coordinate(3,0));s.w2.move(new Coordinate(3,2));s.manager.selectCharacter(s.a1);s.manager.useSpecialAbility(s.w2);require(s.w2.getCurrentHealth()==65,"Wrong Power Shot damage");});
        test("§4 Mage Heal restores 20 and decreases charges",()->{Setup s=new Setup();s.w1.takeDamage(30);s.m1.move(new Coordinate(1,0));s.manager.selectCharacter(s.m1);s.manager.useSpecialAbility(s.w1);require(s.w1.getCurrentHealth()==90&&s.m1.getHealCharge()==1,"Heal/charge wrong");});
        test("§4 Mage Heal max twice",()->{Setup s=new Setup();s.w1.takeDamage(80);s.m1.move(new Coordinate(1,0));s.manager.selectCharacter(s.m1);s.manager.useSpecialAbility(s.w1);s.manager.pass();s.manager.pass();s.manager.selectCharacter(s.m1);s.manager.useSpecialAbility(s.w1);s.manager.pass();s.manager.pass();s.manager.selectCharacter(s.m1);rejected(()->s.manager.useSpecialAbility(s.w1));require(s.m1.getHealCharge()==0,"Third heal used");});
        test("§8 potion heals by 30 and is consumed",()->{Setup s=new Setup();s.w1.takeDamage(40);s.manager.selectCharacter(s.w1);Item item=s.w1.getInventory().getItems().get(0);s.manager.useItem(item);require(s.w1.getCurrentHealth()==90&&s.w1.getInventory().getItemCount()==0,"Potion incorrect");});
        test("§8 potion rejected at max health",()->{Setup s=new Setup();s.manager.selectCharacter(s.w1);rejected(()->s.manager.useItem(s.w1.getInventory().getItems().get(0)));});
        test("§8 adjacent friendly item transfer",()->{Setup s=new Setup();s.w1.move(new Coordinate(2,0));s.m1.move(new Coordinate(2,1));s.manager.selectCharacter(s.w1);s.manager.transferItem(s.m1,s.w1.getInventory().getItems().get(0));require(s.w1.getInventory().getItemCount()==0&&s.m1.getInventory().getItemCount()==1,"Transfer failed");});
        test("§8 enemy transfer rejected",()->{Setup s=new Setup();s.w1.move(new Coordinate(3,0));s.w2.move(new Coordinate(3,1));s.manager.selectCharacter(s.w1);rejected(()->s.manager.transferItem(s.w2,s.w1.getInventory().getItems().get(0)));});
        test("§6 victory when no enemy units survive",()->{Setup s=new Setup();s.w2.takeDamage(999);s.a2.takeDamage(999);s.m2.takeDamage(999);s.manager.checkVictory();require(s.manager.isGameOver(),"Victory not recognized");});
        System.out.println("\nRUBRIC GAMEPLAY: " + passes + " passed, " + fails + " failed");
        if(fails>0)System.exit(1);
    }
}
