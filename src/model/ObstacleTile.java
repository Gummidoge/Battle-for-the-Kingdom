package model;

/*****************************************************************
 * ObstacleTile
 * A non-traversable tile. Also blocks line-of-sight.
 *****************************************************************/

public class ObstacleTile extends Tile {
	
	final char OBSTACLE_DISPLAY_CHAR = 'X';

	@Override
	public boolean isTraversable() {
		return false;
	}

	@Override
	public char getDisplayCharacter() {
		return OBSTACLE_DISPLAY_CHAR;
	}

	@Override 
	public boolean hasDefaultLineOfSight() {
		return false;
	}
}
