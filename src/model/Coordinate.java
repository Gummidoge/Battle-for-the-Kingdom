package model;

/*************************************************************************
 * Coordinate
 * Allows an easy way to input, search, and compare locations throughout 
 * the battlefield board by using matrix-style coordinate notation. Can 
 * also check whether two tile locations are adjacent to one another.
 * 
 * Notable methods:
 *  - Coordinate (constructor)
 *  - equals
 *  - isAdjacent
 *************************************************************************/

public class Coordinate {
	
	private final int row;
	private final int col;

	// Main constructor
	public Coordinate(int row, int col) {

		// Parameter validation check for negative values
		if (row < 0) {
			throw new IllegalArgumentException("Invalid row number.");
		}
		if (col < 0) {
			throw new IllegalArgumentException("Invalid column number.");
		}

		// Initializes rows and columns to the input parameters
		this.row = row;
		this.col = col;
	}

	// Getters
	public int getRow() {
		return row;
	}

	public int getCol() {
		return col;
	}

	// Compare two Coordinate objects by their row and column values
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof Coordinate)) {
			return false;
		}
		Coordinate other = (Coordinate) obj;

		return (row == other.row && col == other.col);
	}

	// Checks whether two Coordinate locations are adjacent to one another
	// either vertically or horizontally
	public boolean isAdjacent(Coordinate other) {
		if (other == null) {
			return false;
		}

		// Finds the difference between both coordinate pairs' rows and cols
		int rowDifference = Math.abs(this.row - other.row);
		int colDifference = Math.abs(this.col - other.col);

		// When combining both terms, a sum of only 1 means that both tiles
		// are adjacent. If it doesn't quite click, try picking out any two
		// pairs of coordinates and testing the result on paper.
		return (rowDifference + colDifference == 1);
	}

}
