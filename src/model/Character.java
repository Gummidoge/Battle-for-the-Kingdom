package model;

public abstract class Character {

    private final String name;
    private final Player owner;
    private final int maximumHealth;
    private int currentHealth;
    private final int movementRange;
    private final int attackRange;
    private final int attackStrength;
    private Coordinate position;
    private final Inventory inventory;
    private boolean isDefending;


    protected Character(String name, Player owner, int maximumHealth,
                        int movementRange, int attackRange, int attackStrength,
                        Coordinate position, Inventory inventory) {

        this.name = name;
        this.owner = owner;

        this.maximumHealth = maximumHealth;
        this.currentHealth = maximumHealth;
        this.movementRange = movementRange;
        this.attackRange = attackRange;
        this.attackStrength = attackStrength;

        this.position = position;
        this.inventory = inventory;
    }


    // Getters

    public String getName() {
        return name;
    }

    public Player getOwner() {
        return owner;
    }

    public int getMaximumHealth() {
        return maximumHealth;
    }

    public int getCurrentHealth() {
        return currentHealth;
    }

    public int getMovementRange() {
        return movementRange;
    }

    public int getAttackRange() {
        return attackRange;
    }

    public int getAttackStrength() {
        return attackStrength;
    }

    public Coordinate getPosition() {
        return position;
    }

    public Inventory getInventory() {
        return inventory;
    }

    // Return the char represeting the character on the grid
    public char getDisplayCharacter() {
        // If the owner is player 1, return the upper case version
        // of the first letter of the character's name
        if (owner.getNumber() == 1) {
            return java.lang.Character.toUpperCase(name.charAt(0));
        }
        // Otherwise, return the lower case version of the
        // first letter of the character's name
        else {
            return java.lang.Character.toLowerCase(name.charAt(0));
        }
    }

    // If character's current health is 0, returns true
    public boolean isEliminated() {
        return currentHealth == 0;
    }



    // Other various functions for character abilities

    // Move a character's position to a given space
    public void move(Coordinate destination) {
        position = destination;
    }

    // Have a character take a given amount of damage
    public void takeDamage(int damage) {
        // Call calculateDamage to take defense/shield into account
        int totalDamage = calculateDamage(damage);

        // Update character's health
        currentHealth -= totalDamage;

        // If the character's health went into the negative, make it 0
        if (currentHealth < 0) {
            currentHealth = 0;
        }

        // Reset defensive state
        resetDefense();
    }

    // Reduce damage if character is defending or shielding
    protected int calculateDamage(int damage) {
        int totalDamage = damage;

        // If defending, reduce incoming damage by 25% (round down)
        if (isDefending) {
            totalDamage = (damage * 75) / 100;
        }

        return totalDamage;
    }

    // Heal a character a given amount of health
    public void heal(int healAmount) {
        // Guard against healing an eliminated character
        if (isEliminated()) {
            return;
        }

        // Update current health
        currentHealth += healAmount;

        // If the character's health has exceeded maximum health, reduce to health cap
        if (currentHealth > maximumHealth) {
            currentHealth = maximumHealth;
        }
    }

    // Set a character to defend
    public void defend() {
        isDefending = true;
    }

    // Reset a character's defending state. This should be called when
    // the character takes damage, or when their next turn starts.
    public void resetDefense() {
        isDefending = false;
    }

    // Given a target, use the character's special ability.
    // Note: Warrior's ability does not need a target, so target is unused in their definition of this method.
    public abstract void useSpecialAbility(Character target);
}