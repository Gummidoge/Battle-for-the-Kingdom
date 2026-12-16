package service;

import model.Player;
import model.Character;
import model.Archer;
import model.Mage;
import model.Battlefield;
import model.Coordinate;
import model.Item;

import exception.InvalidMoveException;
import exception.InvalidActionException;

import java.util.List;
import java.util.ArrayList;

public class GameManager {

    private final List<Player> players;
    private final List<Character> characters;
    private final Battlefield battlefield;
    private final MovementController movementController;
    private final CombatController combatController;
    private final InventoryManager inventoryManager;

    private int currentPlayerIndex;
    private Character activeCharacter;
    private boolean hasMoved;
    private boolean hasActed;
    private boolean gameOver;

    public GameManager (Player player1, Player player2, Battlefield battlefield) {
        // Initialize empty player list
        this.players = new ArrayList<>();

        // Make sure player 1 is not null
        if (player1 == null) {
            throw new IllegalArgumentException("Player 1 cannot be null.");
        }

        // Make sure player 2 is not null
        if (player2 == null) {
            throw new IllegalArgumentException("Player 2 cannot be null.");
        }

        // Make sure players are not the same
        if (player1 == player2) {
            throw new IllegalArgumentException("Players must be different.");
        }

        // Add the players to the player list
        players.add(player1);
        players.add(player2);

        // Initialize a list containing all the characters owned by the players
        this.characters = new ArrayList<>();
        this.characters.addAll(player1.getCharacters());
        this.characters.addAll(player2.getCharacters());

        // Make sure battlefield is not empty
        if (battlefield == null) {
            throw new IllegalArgumentException("Battlefield cannot be null.");
        }

        // Initialize the battlefield
        this.battlefield = battlefield;

        // Initialize the controller and management objects
        this.movementController = new MovementController();
        this.combatController = new CombatController();
        this.inventoryManager = new InventoryManager();

        // Initialize the rest of the members
        this.currentPlayerIndex = 0;    // Start the game on player 1's turn
        this.activeCharacter = null;
        this.hasMoved = false;
        this.hasActed = false;
        this.gameOver = false;
    }


    // Getters

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public Battlefield getBattlefield() {
        return battlefield;
    }

    public List<Player> getPlayers() {
        return List.copyOf(players);    // Returns unmodifiable list
    }

    public List<Character> getCharacters() {
        return List.copyOf(characters);    // Returns unmodifiable list
    }

    public Character getActiveCharacter() {
        return activeCharacter;
    }

    public boolean isGameOver() {
        return gameOver;
    }


    // Various functions for controlling game progression

    // Select a given character, at the start of a player's turn
    public boolean selectCharacter(Character selectedCharacter) {
        // Make sure the game is not over
        if (gameOver) {
            return false;
        }

        // Make sure a character has not already been selected
        if (activeCharacter != null) {
            return false;
        }

        // Make sure the selected character is not null
        if (selectedCharacter == null) {
            return false;
        }

        // Make sure the selected character is not eliminated
        if (selectedCharacter.isEliminated()) {
            return false;
        }

        // Make sure the selected character belongs to this player
        if (selectedCharacter.getOwner() != getCurrentPlayer() ||
                !getCurrentPlayer().getCharacters().contains(selectedCharacter)) {
            return false;
        }
        
        // Assign the selected character to be the active character
        activeCharacter = selectedCharacter;

        // Reset the defense of the character when their turn starts
        activeCharacter.resetDefense();

        return true;
    }

    // Move the active character to a given position
    public void moveActiveCharacter(Coordinate destination) throws InvalidMoveException {
        checkMoveExceptions();

        // Move the character to the destination, will throw an exception if this fails
        movementController.moveCharacter(activeCharacter, destination, battlefield, characters);

        // If the controller succeeds, character has moved
        hasMoved = true;
    }

    // Attack with the selected character; a failed attack never consumes the action.
    public void attack(Character target) throws InvalidActionException {
        checkActionExceptions();
        combatController.attack(activeCharacter, target, battlefield, characters);
        hasActed = true;
        checkVictory();
    }

    // Dispatch special abilities through CombatController, not directly through models.
    public void useSpecialAbility(Character target) throws InvalidActionException {
        checkActionExceptions();
        if (activeCharacter instanceof Archer) {
            combatController.powerShot((Archer) activeCharacter, target, battlefield, characters);
        } else if (activeCharacter instanceof model.Warrior) {
            combatController.shield((model.Warrior) activeCharacter);
        } else if (activeCharacter instanceof Mage) {
            combatController.heal((Mage) activeCharacter, target, battlefield, characters);
        } else {
            throw new InvalidActionException("Special ability is not supported for this character.");
        }
        hasActed = true;
        checkVictory();
    }

    public void useItem(Item item) throws InvalidActionException {
        checkActionExceptions();

        // Use the item on the active character, will throw an exception if this fails
        inventoryManager.useItem(activeCharacter, item);

        // If the item is used, character has acted
        hasActed = true;
    }

    public void transferItem(Character target, Item item) throws InvalidActionException {
        checkActionExceptions();

        // Make sure a target has been selected
        if (target == null) {
            throw new InvalidActionException("No target has been selected.");
        }

        // Transfer the item from the active character to the target, will throw an exception if this fails
        inventoryManager.transferItem(activeCharacter, target, item);

        // If the item is transferred, character has acted
        hasActed = true;
    }

    // Set the active character's status to defending
    public void defend() throws InvalidActionException {
        checkActionExceptions();

        // Set the defense of the active character, will throw an exception is this fails
        combatController.defend(activeCharacter);

        // If the defense succeeds, character has acted
        hasActed = true;
    }

    // If the player chooses not to act, passes their move
    public void pass() {
        endTurn();
    }

    // End the current turn
    public void endTurn() {
        // Check for victory
        checkVictory();

        // If the game is over, exit
        if (gameOver) {
            return;
        }

        // Switch players
        currentPlayerIndex = (currentPlayerIndex + 1) % 2;

        // Cooldowns advance when their owner's NEXT turn begins, not on the
        // turn an ability was used. Tick all owned Archers, even if not selected.
        for (Character character : getCurrentPlayer().getCharacters()) {
            if (character instanceof Archer) {
                ((Archer) character).updatePowerShotCooldown();
            }
        }

        // Update turn status
        activeCharacter = null;
        hasMoved = false;
        hasActed = false;
    }

    // Check if the game has been completed
    public void checkVictory() {
        List<Character> player1AliveCharacters = players.get(0).getAliveCharacters();
        List<Character> player2AliveCharacters = players.get(1).getAliveCharacters();

        // If either returns an empty list, the game is over
        if (player1AliveCharacters.isEmpty() || player2AliveCharacters.isEmpty()) {
            gameOver = true;
        }
    }



    // Helper functions for exception checking in methods

    // Move exceptions
    private void checkMoveExceptions() throws InvalidMoveException {
        // Make sure the game is not over
        if (gameOver) {
            throw new InvalidMoveException("The game is already over.");
        }
        
        // Make sure a character has been selected
        if (activeCharacter == null) {
            throw new InvalidMoveException("No character has been selected.");
        }

        // Make sure the character hasn't already moved
        if (hasMoved) {
            throw new InvalidMoveException("This character has already moved this turn.");
        }
    }

    // Action exceptions
    private void checkActionExceptions() throws InvalidActionException {
        // Make sure the game is not over
        if (gameOver) {
            throw new InvalidActionException("The game is already over.");
        }
        
        // Make sure a character has been selected
        if (activeCharacter == null) {
            throw new InvalidActionException("No character has been selected.");
        }

        // Make sure the character hasn't already acted
        if (hasActed) {
            throw new InvalidActionException("This character has already acted this turn.");
        }
    }
}