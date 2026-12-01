package exception;

/**
 * Exception thrown when a character attempts an invalid game action.
 *
 * Examples:
 * - Attacking an ally
 * - Using an unavailable special ability
 * - Using a potion when health is already full
 * - Transferring items to a full inventory
 */
public class InvalidActionException extends Exception {

    public InvalidActionException(String message) {
        super(message);
    }

    public InvalidActionException(String message, Throwable cause) {
        super(message, cause);
    }
}
