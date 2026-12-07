package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Inventory {

    private final List<Item> items = new ArrayList<>();
    private final int capacity;

    // Start with an empty inventory and set its capacity
    public Inventory(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Inventory capacity must be positive.");
        }
        this.capacity = capacity;
    }

    // Check for a valid item and an open slot before adding it
    public void addItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item is required.");
        }
        if (isFull()) {
            throw new IllegalStateException("Inventory is full.");
        }
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public boolean containsItem(Item item) {
        return items.contains(item);
    }

    public boolean isFull() {
        return items.size() >= capacity;
    }

    // Let other classes read the list. Changes go through addItem or removeItem.
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    public int getCapacity() {
        return capacity;
    }

    public int getItemCount() {
        return items.size();
    }
}