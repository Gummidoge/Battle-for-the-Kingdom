package service;

import exception.InvalidActionException;
import model.Archer;
import model.Battlefield;
import model.Character;
import model.Coordinate;
import model.Warrior;
import model.Mage;
import java.util.List;

/**
 * Validates normal attacks, Archer Power Shot, and defensive actions.
 * The GameManager controls whose turn it is and action consumption.
 */
public class CombatController {

    /** Applies a character's normal attack after validating the target and line of sight. */
    public void attack(Character attacker, Character target,
                       Battlefield battlefield, List<Character> characters)
            throws InvalidActionException {
        validateAttack(attacker, target, battlefield, characters);
        target.takeDamage(attacker.getAttackStrength());
    }

    /** Performs Archer Power Shot, but only after validating the complete attack path. */
    public void powerShot(Archer archer, Character target,
                          Battlefield battlefield, List<Character> characters)
            throws InvalidActionException {
        validateAttack(archer, target, battlefield, characters);
        if (!archer.canUsePowerShot()) {
            throw new InvalidActionException("Power Shot is on cooldown.");
        }
        // Archer applies 35 damage and starts its own cooldown.
        archer.useSpecialAbility(target);
    }

    public void heal(Mage mage, Character target,
                       Battlefield battlefield, List<Character> characters)
            throws InvalidActionException {
        validateHeal(attacker, target, battlefield, characters);
        if (!mage.canUseHeal()) {
            throw new InvalidActionException("No heals left.");
        }
        mage.useSpecialAbility(target);
    }

    /** Uses the ordinary Defend action. */
    public void defend(Character character) throws InvalidActionException {
        if (character == null || character.isEliminated()) {
            throw new InvalidActionException("Only a living character can defend.");
        }
        if (character.isDefending()) {
            throw new InvalidActionException("Character is already defending.");
        }
        if (character instanceof Warrior && ((Warrior) character).isShielded()) {
            throw new InvalidActionException("Defend cannot be combined with Shield.");
        }
        character.defend();
    }

    /** Activates Warrior Shield. */
    public void shield(Warrior warrior) throws InvalidActionException {
        if (warrior == null || warrior.isEliminated()) {
            throw new InvalidActionException("Only a living Warrior can use Shield.");
        }
        if (warrior.isDefending() || warrior.isShielded()) {
            throw new InvalidActionException("Shield is already active or Defend is active.");
        }
        warrior.useSpecialAbility(null);
    }

    private void validateAttack(Character attacker, Character target,
                                Battlefield battlefield, List<Character> characters)
            throws InvalidActionException {
        if (attacker == null || target == null || battlefield == null || characters == null) {
            throw new InvalidActionException("Combat requires an attacker, target, battlefield, and unit list.");
        }
        if (attacker.isEliminated() || target.isEliminated()) {
            throw new InvalidActionException("Eliminated characters cannot attack or be targeted.");
        }
        if (attacker == target || attacker.getOwner() == target.getOwner()) {
            throw new InvalidActionException("Friendly fire is not allowed.");
        }
        if (!characters.contains(attacker) || !characters.contains(target)) {
            throw new InvalidActionException("Both characters must belong to the current battlefield.");
        }
        Coordinate from = attacker.getPosition();
        Coordinate to = target.getPosition();
        if (from == null || to == null ||
                !battlefield.isWithinBounds(from) || !battlefield.isWithinBounds(to)) {
            throw new InvalidActionException("Attacker or target is outside the battlefield.");
        }
        int rowDelta = to.getRow() - from.getRow();
        int colDelta = to.getCol() - from.getCol();
        if ((rowDelta != 0 && colDelta != 0) || (rowDelta == 0 && colDelta == 0)) {
            throw new InvalidActionException("Attacks must be in a straight horizontal or vertical line.");
        }
        int distance = Math.abs(rowDelta) + Math.abs(colDelta);
        if (distance > attacker.getAttackRange()) {
            throw new InvalidActionException("Target is outside attack range.");
        }
        int rowStep = Integer.compare(rowDelta, 0);
        int colStep = Integer.compare(colDelta, 0);
        for (int step = 1; step < distance; step++) {
            int row = from.getRow() + step * rowStep;
            int col = from.getCol() + step * colStep;
            Coordinate location = new Coordinate(row, col);
            if (!battlefield.getTile(location).hasDefaultLineOfSight()) {
                throw new InvalidActionException("An obstacle blocks the attack.");
            }
            for (Character other : characters) {
                if (other != null && !other.isEliminated() &&
                        other.getPosition() != null && other.getPosition().equals(location)) {
                    throw new InvalidActionException("Another character blocks the attack.");
                }
            }
        }
    }

    private void validateHeal(Character attacker, Character target,
                                Battlefield battlefield, List<Character> characters)
            throws InvalidActionException {
        if (attacker == null || target == null || battlefield == null || characters == null) {
            throw new InvalidActionException("Combat requires an attacker, target, battlefield, and unit list.");
        }
        if (attacker.isEliminated() || target.isEliminated()) {
            throw new InvalidActionException("Eliminated characters cannot heal or be healed.");
        }
        if (attacker != target || attacker.getOwner() != target.getOwner()) {
            throw new InvalidActionException("Healing the enemy is not allowed.");
        }
        if (!characters.contains(attacker) || !characters.contains(target)) {
            throw new InvalidActionException("Both characters must belong to the current battlefield.");
        }
        Coordinate from = attacker.getPosition();
        Coordinate to = target.getPosition();
        if (from == null || to == null ||
                !battlefield.isWithinBounds(from) || !battlefield.isWithinBounds(to)) {
            throw new InvalidActionException("Attacker or target is outside the battlefield.");
        }
        int rowDelta2 = to.getRow() - from.getRow();
        int colDelta2 = to.getCol() - from.getCol();
        if ((rowDelta2 != 0 && colDelta2 != 0) || (rowDelta2 == 0 && colDelta2 == 0)) {
            throw new InvalidActionException("Attacks must be in a straight horizontal or vertical line.");
        }
        int distance2 = Math.abs(rowDelta2) + Math.abs(colDelta2);
        if (distance2 > 2) {
            throw new InvalidActionException("Target is outside heal range.");
        }
    }
}
