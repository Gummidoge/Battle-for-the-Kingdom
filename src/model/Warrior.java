package model;

public class Warrior extends Character {

	private boolean shieldActive;


	// Constructor
	public Warrior(Player owner) {
    	super("Warrior", owner, 100, 2, 1, 25,
        	owner.getNumber() == 1
            	? new Coordinate(0, 0)	// If warrior belongs to player 1, place it at 0,0
            	: new Coordinate(7, 5));	// Else it belongs to player 2, so place it at 7,5
        
		// Give the newly created warrior one health potion
		// getInventory().addItem(new HealthPotion());
	}

	@Override
	protected int calculateDamage(int damage) {
		// If warrior's shield is active, reduce the damage using that factor, then return it
		if (shieldActive) {
			return (damage * 50) / 100;
		}

		// Otherwise, fall through to the standard function defined in Character
		return super.calculateDamage(damage);
	}

	// Reset a warrior's shield along with their defensive state
	@Override
	public void resetDefense() {
		super.resetDefense();
		shieldActive = false;
	}

	// Warrior's special ability: Shield
	@Override
	public void useSpecialAbility(Character target) {
		// Activate shield
    	shieldActive = true;
	}
}
