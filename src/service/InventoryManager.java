package service;

import exception.InvalidActionException;
import model.Character;
import model.Inventory;
import model.Item;
import model.Usable;

public class InventoryManager {

    public void useItem(Character character, Item item) throws InvalidActionException {
        if (character == null || character.isEliminated()) {
            throw new InvalidActionException("Only a living character can use an item.");
        }

        Inventory inventory = character.getInventory();
        if (!inventory.containsItem(item)) {
            throw new InvalidActionException("That item is not in the character's inventory.");
        }

        // Remove the item only when it takes effect
        Usable usable = item; // Use the interface contract for item effects.
        if (!usable.use(character)) {
            throw new InvalidActionException(item.getName() + " cannot be used right now.");
        }

        inventory.removeItem(item);
    }

    public void transferItem(Character sender, Character receiver, Item item)
            throws InvalidActionException {
        if (sender == null || receiver == null
                || sender.isEliminated() || receiver.isEliminated()) {
            throw new InvalidActionException("Both characters must be alive to transfer an item.");
        }

        if (sender == receiver || sender.getOwnerNumber() != receiver.getOwnerNumber()) {
            throw new InvalidActionException("Choose another character on your team.");
        }

        if (!sender.getPosition().isAdjacent(receiver.getPosition())) {
            throw new InvalidActionException("The receiving character must be next to the sender.");
        }

        Inventory senderInventory = sender.getInventory();
        Inventory receiverInventory = receiver.getInventory();

        if (!senderInventory.containsItem(item)) {
            throw new InvalidActionException("The sender does not have that item.");
        }
        if (receiverInventory.isFull()) {
            throw new InvalidActionException("The receiving character's inventory is full.");
        }

        // Move the item after all the transfer checks pass
        receiverInventory.addItem(item);
        senderInventory.removeItem(item);
    }
}