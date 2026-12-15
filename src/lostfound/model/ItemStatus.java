package lostfound.model;

/** Enum: the states of an item. Each state also carries its own display colour. */
public enum ItemStatus {
    LOST("\u001B[31m"),      // red
    FOUND("\u001B[32m"),     // green
    CLAIMED("\u001B[33m");   // yellow

    private final String color;

    ItemStatus(String color) { this.color = color; }

    public String getColor() { return color; }
}
