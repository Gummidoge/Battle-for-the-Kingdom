package app;

import model.Battlefield;
import model.Coordinate;
import model.ObstacleTile;
import model.Player;
import model.Character;
import model.Warrior;
import model.Archer;
import model.Mage;
import model.Inventory;
import model.Item;

import service.GameManager;

import exception.InvalidMoveException;
import exception.InvalidActionException;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);


        // Create player 1 and player 2
        Player player1 = new Player(1);
        Player player2 = new Player(2);

        // Initalize their characters
        Warrior warrior1 = new Warrior(player1);
        Warrior warrior2 = new Warrior(player2);
        Archer archer1 = new Archer(player1);
        Archer archer2 = new Archer(player2);
        Mage mage1 = new Mage(player1);
        Mage mage2 = new Mage(player2);

        // Give each player their characters
        player1.addCharacter(warrior1);
        player2.addCharacter(warrior2);
        player1.addCharacter(archer1);
        player2.addCharacter(archer2);
        player1.addCharacter(mage1);
        player2.addCharacter(mage2);

        // Initialize the battlefield and obstacle locations
        Battlefield battlefield = new Battlefield(8, 8);
        battlefield.setTile(new Coordinate(2, 3), new ObstacleTile());
        battlefield.setTile(new Coordinate(4, 4), new ObstacleTile());

        // Initialize the game management system
        GameManager gameManager = new GameManager(player1, player2, battlefield);

        // Run the playable two-player text interface.
        new ConsoleGame(input, gameManager).run();



        
    
    } // end main


    
    // MAIN HELPER METHODS

    // readInt - verifies and returns an int input. Also allows a custom prompt, min range, and max range
    private static int readInt(
    Scanner input, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);

            if (!input.hasNextInt()) 
                {
                    System.out.println("Please enter a valid integer value.");
                    input.next(); 
                    continue;
                }

            int value = input.nextInt();

            if (value >= min && value <= max) 
                {
                    input.nextLine(); 
                    return value;
                }

            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    
    // printBasicCharacterInfo - Print a character's basic information (name and health)
    public static void printBasicCharacterInfo(Character character) {
        System.out.println(character.getName() + 
                           " (HP: " + character.getCurrentHealth() 
                           + "/" + character.getMaximumHealth() + ")");
    }

    // printCharacterInventory - Print a character's inventory
    public static void printCharacterInventory(Character character) {
        Inventory inventory = character.getInventory();

        System.out.println("Items (" + inventory.getItemCount()
                           + "/" + inventory.getCapacity() + "):");

        // If the inventory doesnt have any items, print empty
        if (inventory.getItemCount() == 0) {
            System.out.println("   (Empty)");
        }
        // Otherwise, print the name of each item
        else {
            for (Item i : inventory.getItems()) {
                System.out.println("   - " + i.getName());
            }
        }
    }

    // printFullCharacterInfo - Print a character's full information
    public static void printFullCharacterInfo(Character character) {
        System.out.println("Player " + character.getOwnerNumber() + "'s " + character.getName());
        System.out.println("HP: " + character.getCurrentHealth() + "/" + character.getMaximumHealth());
        System.out.println("Movement Range: " + character.getMovementRange());
        System.out.println("Attack Range: " + character.getAttackRange());
        System.out.println("Attack Strength: " + character.getAttackStrength());
        Coordinate currPos = character.getPosition();
        System.out.println("Position: " + currPos.getRow() + "," + currPos.getCol());
        System.out.println("Currently defending: " + character.isDefending());
        printCharacterInventory(character);

        // If the character is a Warrior, print if they are shielded
        if (character instanceof Warrior) {
            Warrior warrior = (Warrior) character;
            System.out.println("Shield active: " + warrior.isShielded());
        }

        // If the character is an archer, print if power shot is cooling down
        if (character instanceof Archer) {
            Archer archer = (Archer) character;
            System.out.print("Power shot status: ");

            // If the cooldown is 0, power shot available
            if (archer.canUsePowerShot()) {
                System.out.println("Available");
            }
            else {  // Otherwise, print cooldown amount
                System.out.println(archer.getPowerShotCooldown() + " turns remaining");
            }
        }
    }
}
