package app;

import model.Battlefield;
import model.Coordinate;
import model.ObstacleTile;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);


    /*  *  *  *             Jason's Testing Grounds                 *  *  *  */

    // [Battlefield, Tile, and Coordinate tests. Feel free to erase.]

    // Initializing the battlefield and obstacle locations
    Battlefield board = new Battlefield(8, 12);
    board.setTile(new Coordinate(3, 3), new ObstacleTile());
    board.setTile(new Coordinate(5, 5), new ObstacleTile());
    board.printBattlefield();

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
}
