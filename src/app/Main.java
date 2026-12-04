package app;

import model.Battlefield;
import model.Coordinate;
import model.ObstacleTile;

import model.Player;
import model.Character;
import model.Warrior;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);


        // *** Player and Character testing code ***

        // Create player 1 and player 2, give them both a warrior unit
        Player player1 = new Player(1);
        Player player2 = new Player(2);

        Warrior warrior1 = new Warrior(player1);
        Warrior warrior2 = new Warrior(player2);

        player1.addCharacter(warrior1);
        player2.addCharacter(warrior2);

        // Print initial information for both warriors
        printFullCharacterInfo(warrior1);
        System.out.println();
        printFullCharacterInfo(warrior2);
        System.out.println();

        // Test dealing 25 damage to warrior 1
        warrior1.takeDamage(25);
        printBasicCharacterInfo(warrior1);
        System.out.println();

        // Test healing 5 hp to warrior 1
        warrior1.heal(5);
        printBasicCharacterInfo(warrior1);
        System.out.println();

        // Test healing 30 hp to warrior 1
        warrior1.heal(30);  // Exceeds warrior1's maximum health
        printBasicCharacterInfo(warrior1);
        System.out.println();

        // Try dealing 25 damage to warrior 1 while defending
        warrior1.defend();
        System.out.println("Defending: " + warrior1.isDefending());

        warrior1.takeDamage(25);
        printBasicCharacterInfo(warrior1);

        System.out.println("Defending: " + warrior1.isDefending());
        System.out.println();

        // Try dealing 25 damage to warrior 1 while shielded
        warrior1.useSpecialAbility(null);
        System.out.println("Shield active: " + warrior1.isShielded());

        warrior1.takeDamage(25);
        printBasicCharacterInfo(warrior1);

        System.out.println("Shield active: " + warrior1.isShielded());
        System.out.println();

        // Try eliminating a character
        warrior1.takeDamage(100);   // Exceeds warrior1's current health
        printFullCharacterInfo(warrior1);

        System.out.println("Eliminated: " + warrior1.isEliminated());
        System.out.println();

        // Check player status
        System.out.println("Player 1 has lost: " + player1.hasLost());
        System.out.println("Player 2 has lost: " + player2.hasLost());

        System.out.println("Player 1 alive characters: "
                           + player1.getAliveCharacters().size());

        System.out.println("Player 2 alive characters: "
                           + player2.getAliveCharacters().size());
        System.out.println();

        // *** End of Player and Character testing code ***



        /*  *  *  *             Jason's Testing Grounds                 *  *  *  */

        // [Battlefield, Tile, and Coordinate tests. Feel free to erase.]

        // Initializing the battlefield and obstacle locations
        Battlefield board = new Battlefield(8, 8);
        board.setTile(new Coordinate(2, 3), new ObstacleTile());
        board.setTile(new Coordinate(4, 4), new ObstacleTile());
        board.printBattlefield(player1.getCharacters(), player2.getCharacters());

        // Coordinates bounds check
        System.out.println(board.isWithinBounds(new Coordinate(5, 5)));
        System.out.println(board.isWithinBounds(new Coordinate(20, 5)));

        // Coordinates traversal check
        System.out.println(board.isTraversable(new Coordinate(7,8)));
        System.out.println(board.isTraversable(new Coordinate(3,3)));

        // GetTile check
        System.out.println(board.getTile(new Coordinate(3,3)).getDisplayCharacter());
        System.out.println(board.getTile(new Coordinate(4,7)).getDisplayCharacter());
    
        // isAdjacent check
        System.out.println(new Coordinate(0,0).isAdjacent(new Coordinate(1, 0)));
        System.out.println(new Coordinate(2,3).isAdjacent(new Coordinate(2, 5)));
  
        // isEqual check
        System.out.println(new Coordinate(6, 8).equals(new Coordinate(6, 8)));
        System.out.println(new Coordinate(6, 8).equals(new Coordinate(9, 9)));

        // End testing -----------------------------------------------------------

    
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
    /*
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
    */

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
        // printCharacterInventory(character);

        // If the character is a Warrior, print if they are shielded
        if (character instanceof Warrior) {
            Warrior warrior = (Warrior) character;
            System.out.println("Shield active: " + warrior.isShielded());
        }
    }
}
