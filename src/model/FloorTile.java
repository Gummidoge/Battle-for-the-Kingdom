package model;

/****************************************************************** 
 * FloorTile 
 * A traversable tile for all units. Does not block line-of-sight.
 ******************************************************************/

public class FloorTile extends Tile {
	
	final char FLOOR_DISPLAY_CHAR = '.';

	@Override
	public boolean isTraversable() {
		return true;
	}

	@Override
	public char getDisplayCharacter() {
		return FLOOR_DISPLAY_CHAR;
	}

	@Override 
	public boolean hasDefaultLineOfSight() {
		return true;
	}
}
