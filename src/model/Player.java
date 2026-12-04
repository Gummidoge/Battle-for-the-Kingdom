package model;

import java.util.List;
import java.util.ArrayList;

public class Player {
	
	private final int playerNum;
	private final List<Character> characters;


	// Constructor
	public Player(int num) {
		// Make sure the number entered is either 1 or 2
		if (num != 1 && num != 2) {
    		throw new IllegalArgumentException("Player number must be 1 or 2.");
		}

		this.playerNum = num;
		this.characters = new ArrayList<>();
	}


	// Getters

	public int getNumber() {
		return playerNum;
	}

	public List<Character> getCharacters() {
		return List.copyOf(characters);	// Returns unmodifiable list
	}


	// Other various functions for players

	public void addCharacter(Character character) {
		// Make sure character is not null
		if (character == null) {
			throw new IllegalArgumentException("Cannot add null character.");
		}

		// Make sure the character belongs to this player
		if (character.getOwner() != this) {
			throw new IllegalArgumentException("This character does not belong to this player.");
		}

		// Make sure the player doesnt already have 3 characters
		if (characters.size() >= 3) {
			throw new IllegalArgumentException("Players cannot have more than 3 characters.");
		}

		// Make sure this character doesnt already belong to this player
		if (characters.contains(character)) {
    		throw new IllegalArgumentException("This player already owns this character.");
		}

		characters.add(character);
	}

	public List<Character> getAliveCharacters() {
		List<Character> alive = new ArrayList<>();

		// Loop through all the characters, add them to a list if they are not eliminated.
		// If no characters are alive, an empty list is returned
		for (Character c : characters) {
			if (!c.isEliminated()) {
				alive.add(c);
			}
		}

		return alive;
	}

	public boolean hasLost() {
		// Loop through all the characters, check if any are not eliminated
		for (Character c : characters) {
			if (!c.isEliminated()) {
				return false;	// If any are found to be alive, immediately return false
			}
		}

		// If loop finishes without finding any alive, then all of them must be eliminated
		return true;
	}
}
