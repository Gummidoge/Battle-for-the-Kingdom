package model;

public class HealthPotion extends Item {

    private final int healAmount = 30;

    // Set the potion's name and description
    public HealthPotion() {
        super("Health Potion", "Restores up to 30 HP.");
    }

    // Return true if the potion was used
    @Override
    public boolean use(Character character) {
        // A character must be alive and below full health to use a potion
        if (character.isEliminated()
                || character.getCurrentHealth() >= character.getMaximumHealth()) {
            return false;
        }

        // The heal method keeps health from going above the maximum
        character.heal(healAmount);
        return true;
    }
}