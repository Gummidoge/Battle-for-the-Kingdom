package model;

/** Contract for inventory items that can be applied to a character. */
public interface Usable {
    /** @return true only when the item effect was successfully applied. */
    boolean use(Character character);
}
