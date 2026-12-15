package model;

/*************************************************************************
 * Archer
 * Character unit that is able to attack vertically or horizontally from 
 * range. Its special skill, Power Shot, has a 3 turn cooldown after use.
 * 
 * 	HP: 			70
 *  Movement: 		3
 *  Attack Range: 	3
 *  Attack Damage:	20
 * 	Special:		Power Shot (35 damage to a hostile target)
 * 
 * Notable methods:
 *  - Archer						// Constructor
 *  - canUsePowerShot				// Checks if special is ready
 *  - useSpecialAbility				// Power Shot use
 *  - updatePowerShotCooldown		// Decreases special cooldown
 *************************************************************************/

public class Archer extends Character {

	private int powerShotCooldown;

	// Constructor
	public Archer(Player owner) {
		super("Archer", owner, 70, 3, 
		3, 20, owner.getNumber() == 1 
			? new Coordinate(0,1)
			: new Coordinate(7,6));
		
		// Power Shot initially ready to go! 
		powerShotCooldown = 0;

		// Give the newly created archer one health potion
		getInventory().addItem(new HealthPotion());
	}


	// Checks if Power Shot cooldown is ready
	public boolean canUsePowerShot() {
		return (powerShotCooldown == 0);
	}


	// Power Shot use
	@Override
	public void useSpecialAbility(Character target) {

		// Exception checks
		if (target == null) {
			throw new IllegalArgumentException(
				"Your target cannot be null.");
		}
		if (target == this) {
			throw new IllegalArgumentException(
				"Your archer unit cannot target itself.");
		}
		if (target.getOwner() == getOwner()) {
			throw new IllegalArgumentException(
				"You cannot target friendly allied units.");
		}
		if (target.isEliminated()) {
			throw new IllegalArgumentException(
				"You cannot target an eliminated character.");
		}
		if (powerShotCooldown > 0) {
			throw new IllegalStateException(
				"Power Shot is still on cooldown for " + powerShotCooldown + " turn(s).");
		}

		target.takeDamage(35);
		powerShotCooldown = 3;
	}
	

	// Getter
	public int getPowerShotCooldown() {
		return powerShotCooldown;
	}


	// Decrements Power Shot cooldown - call after end turn (or begin turn)
	public void updatePowerShotCooldown() {
		if (powerShotCooldown > 0)
			powerShotCooldown--;
	}
}
