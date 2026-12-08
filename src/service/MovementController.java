package service;

import model.Character;
import model.Coordinate;
import model.Battlefield;
import exception.InvalidMoveException;

import java.util.List;

/**
 * Validates and executes character movement.
 *
 * Uses breadth-first search to determine whether a
 * destination is reachable within the movement range.
 */
public class MovementController {

    public MovementController() {
    }

    /**
     * Moves a character only after all validation succeeds.
     */
    public void moveCharacter(
            Character character,
            Coordinate destination,
            Battlefield battlefield,
            List<Character> characters)
            throws InvalidMoveException {

        if (character == null || destination == null ||
                battlefield == null || characters == null) {

            throw new InvalidMoveException(
                "Movement requires valid game objects."
            );
        }

        if (character.isEliminated()) {
            throw new InvalidMoveException(
                "Eliminated characters cannot move."
            );
        }

        if (!isValidMove(character, destination, battlefield)) {
            throw new InvalidMoveException(
                "Invalid destination or movement range."
            );
        }

        if (!isPathClear(
                character, destination, characters, battlefield)) {

            throw new InvalidMoveException(
                "No valid path to the destination."
            );
        }

        // Update position only after successful validation.
        character.move(destination);
    }

    /**
     * Validates boundaries, terrain and minimum distance.
     */
    private boolean isValidMove(
            Character character,
            Coordinate destination,
            Battlefield battlefield) {

        Coordinate start = character.getPosition();

        if (start == null ||
                !battlefield.isWithinBounds(start) ||
                !battlefield.isWithinBounds(destination)) {
            return false;
        }

        if (!battlefield.isTraversable(start) ||
                !battlefield.isTraversable(destination)) {
            return false;
        }

        int distance =
            Math.abs(start.getRow() - destination.getRow()) +
            Math.abs(start.getCol() - destination.getCol());

        return distance <= character.getMovementRange();
    }

    /**
     * Checks whether a continuous, unobstructed path exists.
     */
    private boolean isPathClear(
            Character character,
            Coordinate destination,
            List<Character> characters,
            Battlefield battlefield) {

        Coordinate start = character.getPosition();

        return Pathfinder.hasPath(
            start.getRow(),
            start.getCol(),
            destination.getRow(),
            destination.getCol(),
            character.getMovementRange(),

            (row, col) -> {

                if (row < 0 || col < 0 ||
                        row >= battlefield.getRows() ||
                        col >= battlefield.getCols()) {
                    return false;
                }

                Coordinate position = new Coordinate(row, col);

                if (!battlefield.isTraversable(position)) {
                    return false;
                }

                for (Character other : characters) {

                    if (other == null ||
                            other == character ||
                            other.isEliminated()) {
                        continue;
                    }

                    Coordinate occupied = other.getPosition();

                    if (occupied != null &&
                            occupied.getRow() == row &&
                            occupied.getCol() == col) {
                        return false;
                    }
                }

                return true;
            }
        );
    }
}
