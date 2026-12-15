package model;

import exception.InvalidActionException;

public class Warrior extends Character {

	private boolean shieldActive;


	// Constructor
	public Warrior(Player owner) {
    	super("Warrior", owner, 100, 2, 1, 25,
        	owner.getNumber() == 1
            	? new Coordinate(0, 0)	// If warrior belongs to player 1, place it at 0,0
            	: new Coordinate(7, 5));	// Else it belongs to player 2, so place it at 7,5
        
		// Give the newly created warrior one health potion
		getInventory().addItem(new HealthPotion());
	}


	// Getter

	public boolean isShielded() {
		return shieldActive;
	}


	// Other various functions for warriors

	@Override
	protected int calculateDamage(int damage) {
		// If warrior's shield is active, reduce the damage using that factor, then return it
		if (shieldActive) {
			return (damage * 50) / 100;
		}

		// Otherwise, fall through to the standard function defined in Character
		return super.calculateDamage(damage);
	}

	// When a warrior defends, ensures shield is not active
	@Override
	public void defend() throws InvalidActionException {
    	if (!shieldActive) {
        	super.defend();
    	}
	}

	// Reset a warrior's defensive state, along with their shield. It should not be
	// possible for both be active at once, but this function will help reset both.
	@Override
	public void resetDefense() {
		super.resetDefense();
		shieldActive = false;
	}

	// Warrior's special ability: Shield
	@Override
	public void useSpecialAbility(Character target) {
		// Make sure the warrior is not defending and is not already shielded
		if (!isDefending() && !shieldActive) {
    		shieldActive = true;
		}
	}
}
