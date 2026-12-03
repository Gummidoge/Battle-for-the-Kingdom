package model;

/*************************************************************************
 * Battlefield
 * Represents the playable board where units move and initiate battle.
 * Board size and obstacle placement are customizable.
 * 
 * Notable methods:
 *  - Battlefield (constructor)
 *  - getTile
 *  - setTile
 *  - isWithinBounds
 *  - isTraversable
 *  - printBattlefield
 *************************************************************************/

public class Battlefield {

	// Battlefield length and width size constraints
	private final int MIN_ROWS = 5;
	private final int MIN_COLS = 5;
	private final int MAX_ROWS = 12;
	private final int MAX_COLS = 12;

	// Battlefield dimensions and its 2D array representation
	private final int rows;
	private final int cols;
	private final Tile[][] grid;


	// Main constructor - creates an obstacle-less battlefield map
	public Battlefield(int rows, int cols) {
		// Validating board dimension parameters
		if (rows < MIN_ROWS || cols < MIN_COLS) {
			throw new IllegalArgumentException(
				"Battlefield is too small. It must be at least " 
				+ MIN_ROWS + "x" + MIN_COLS + " in size.");
		}
		if (rows > MAX_ROWS || cols > MAX_COLS) {
			throw new IllegalArgumentException(
				"Battlefield is too large. It must be at most "
				+ MAX_ROWS + "x" + MAX_COLS + " in size.");
		}

		// Initializes the battlefield dimensions to parameter values
		this.rows = rows;
		this.cols = cols;
		this.grid = new Tile[rows][cols];

		// Initializes all board locations to floor tiles
		for (int row = 0; row < rows; row++) {
			for (int col = 0; col < cols; col++) {
				grid[row][col] = new FloorTile();
			}
		}
	}


	// Getter - returns the specific tile type at the requested coordinates
	public Tile getTile(Coordinate c) {

		// Null exception check
		if (c == null) {
			throw new IllegalArgumentException(
				"Invalid coordinate. It cannot be a null value. ");
		}
		int row = c.getRow();
		int col = c.getCol();

		// Upper bounds exception check. Note that lower / negative bounds
		// are already validated through the Coordinate class
		if (row >= rows || col >= cols) {
			throw new IndexOutOfBoundsException(
				"Invalid coordinate. It must be located on the battlefield. ");
		}
		// Returns requested coordinate
		return grid[row][col];
	}


	// Getter - battlefield row size
	public int getRows() {
		return rows;
	}


	// Getter - battlefield column size
	public int getCols() {
		return cols;
	}


	// Setter - modifies a tile at the chosen coordinate into a new tile type.
    public void setTile(Coordinate c, Tile tile) {

        // Coordinate exception check
        if (c == null) {
            throw new IllegalArgumentException(
				"Invalid coordinate. It cannot be a null value.");
        }
        int inputRow = c.getRow();
        int inputCol = c.getCol();

        // Other exception checks
        if (inputRow >= rows || inputCol >= cols) {
            throw new IndexOutOfBoundsException(
				"Invalid coordinate. It must be located on the battlefield.");
        }
        if (tile == null) {
            throw new IllegalArgumentException(
				"Tile cannot be a null value.");
        }

        // Converts the old tile into the desired version. 
        grid[inputRow][inputCol] = tile;
    }

	
	// Checker - Confirms that an input coordinate is located in a valid
	// spot inside the battlefield
    public boolean isWithinBounds(Coordinate c) {

        // Null exception check
        if (c == null) {
            throw new IllegalArgumentException(
				"Invalid coordinate. It cannot be a null value.");
        }

        int inputRow = c.getRow();
        int inputCol = c.getCol();

        // Both row and col must be a value less than the battlefield's
		// total rows and total columns respectively, since we must
		// account for the zero coordinate positions. 
        return (inputRow < rows && inputCol < cols);
    }


	// Checker - confirms that given a coordinate, the corresponding
	// tile is traversable
	public boolean isTraversable(Coordinate c) {
		// First, checks if the coordinate even exists as a tile on 
		// the battlefield
		if(!isWithinBounds(c)) {
			return false;
		}
		// If so, returns whether or not the valid tile is traversable
		return grid[c.getRow()][c.getCol()].isTraversable();
	}


	// W.I.P.- [Still needs Character data!]
	// Print - Displays the current battlefield map [and unit placement] 
	// to the console
	public void printBattlefield() {
		for (int row = 0; row < rows; row++) {
			for (int col = 0; col < cols; col++) {
				System.out.print(grid[row][col].getDisplayCharacter() + " ");
			}
			System.out.println();
		}
		System.out.println();
	}
    
} // end class
