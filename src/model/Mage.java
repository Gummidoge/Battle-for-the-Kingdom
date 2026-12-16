package model;

/*************************************************************************
 * Mage
 * Character unit that is able to deal large amounts of damage, but is 
 * lacking in movement range and health
 * Its special skill, Heal, can recover 20 health of any ally unit, but it 
 * only has two charges.
 * 
 * 	HP: 			60
 *  Movement: 		2
 *  Attack Range: 	1
 *  Attack Damage:	30
 * 	Special:		Heal (+20 health to a friendly unit)
 * 
 * Notable methods:
 *************************************************************************/

public class Mage extends Character {

	private int healCharge;

	// Constructor
	public Mage(Player owner) {
		super("Mage", owner, 60, 2, 1, 30, 
        owner.getNumber() == 1 
			      ? new Coordinate(0,2)
			      : new Coordinate(7,7));
		
		// initial heal charges 
		healCharge = 2;
    //healrange = 2; this is here because I am unsure how the targetting system works right now
	}

	// Checks if Power Shot cooldown is ready
	public boolean canUseHeal() {
		return (healCharge != 0);
	}

	@Override
	public void useSpecialAbility(Character target) {

		// Exception checks
		if (target == null) {
			throw new IllegalArgumentException(
				"Your target cannot be null.");
		}
		if (target.getOwner() != getOwner()) {
			throw new IllegalArgumentException(
				"You cannot target enemy units.");
		}
		if (target.isEliminated()) {
			throw new IllegalArgumentException(
				"You cannot target an eliminated character.");
		}
		if (healCharge == 0) {
			throw new IllegalStateException(
				"No heal charges left");
		}

		target.heal(20);
		healCharge--;

    if (target.currentHealth > target.maximumHealth) {
            target.currentHealth = target.maximumHealth;
		}
	}

	public int getCurrentHealth() {
		return currentHealth;
	}

	public int getMaximumHealth() {
		return MaximumHealth;
	}

	public int getHealCharge() {
		return healCharge;
	}
}
