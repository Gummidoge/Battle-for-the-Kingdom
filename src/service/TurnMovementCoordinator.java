package service;

import exception.InvalidMoveException;
import model.Battlefield;
import model.Character;
import model.Coordinate;
import model.Player;
import java.util.List;

/**
 * Connects movement validation to the current game turn.
 * GameManager remains responsible for turn order and actions.
 */
public class TurnMovementCoordinator {

    private final MovementController controller = new MovementController();
    private Player activePlayer;
    private boolean moved;

    public void beginTurn(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Active player is required.");
        }
        activePlayer = player;
        moved = false;
    }

    public void moveCharacter(
            Character character,
            Coordinate destination,
            Battlefield battlefield,
            List<Character> allCharacters)
            throws InvalidMoveException {

        if (activePlayer == null) {
            throw new InvalidMoveException("No active turn.");
        }

        if (character == null ||
                character.getOwner() != activePlayer ||
                !activePlayer.getCharacters().contains(character)) {
            throw new InvalidMoveException(
                "Select a character belonging to the active player."
            );
        }

        if (moved) {
            throw new InvalidMoveException(
                "Movement has already been used this turn."
            );
        }

        // Failed movement does not consume the movement opportunity.
        controller.moveCharacter(
            character, destination, battlefield, allCharacters
        );

        moved = true;
    }

    public boolean hasMoved() {
        return moved;
    }
}
