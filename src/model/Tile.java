package model;

/****************************************************************** 
 * Tile
 * Abstract. A generic tile space. Used as the building blocks to
 * create the battlefield board.
 ******************************************************************/

public abstract class Tile {
	
	// Checks if the tile can be moved onto by a player unit
	public abstract boolean isTraversable();

	// Returns a char character representing the tile
	public abstract char getDisplayCharacter();

	// Checks if the tile has default line-of-sight. Note that this
	// may change depending on whether or not a unit is stationed
	// on a tile, so that condition must be checked as well.
	public abstract boolean hasDefaultLineOfSight();
}
