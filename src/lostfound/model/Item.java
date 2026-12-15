package lostfound.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Item implements Reportable, Serializable {
    private static final DateTimeFormatter FULL = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd MMM, hh:mm a");

    private final int id;
    private final String name;
    private final String description;
    private final String location;
    private final String reportedBy;
    private final String contact;
    private final LocalDateTime reportedAt = LocalDateTime.now();   // date + time of reporting
    private ItemStatus status;

    public Item(int id, String name, String description, String location,
                String reportedBy, String contact, ItemStatus status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.location = location;
        this.reportedBy = reportedBy;
        this.contact = contact;
        this.status = status;
    }

    public int getId()            { return id; }
    public String getName()       { return name; }
    public ItemStatus getStatus() { return status; }
    public void setStatus(ItemStatus status) { this.status = status; }

    /** Used by search: looks in name, description and location. */
    public boolean matches(String keyword) {
        String k = keyword.toLowerCase();
        return name.toLowerCase().contains(k)
            || description.toLowerCase().contains(k)
            || location.toLowerCase().contains(k);
    }

    /** Used for lookup by name. */
    public boolean nameContains(String keyword) {
        return name.toLowerCase().contains(keyword.toLowerCase());
    }

    /** True if the names overlap: one contains the other, or they share a word (3+ letters). */
    public boolean isSimilarTo(String otherName) {
        String a = name.toLowerCase();
        String b = otherName.toLowerCase();
        if (a.contains(b) || b.contains(a)) return true;
        for (String w : a.split("\\s+")) if (w.length() >= 3 && b.contains(w)) return true;
        for (String w : b.split("\\s+")) if (w.length() >= 3 && a.contains(w)) return true;
        return false;
    }

    @Override
    public String getSummary() {
        return "#" + id + " | " + name + " | " + status + " | " + location
             + " | " + reportedAt.format(SHORT);
    }

    @Override
    public String getDetails() {
        return "ID          : " + id + "\n"
             + "Item        : " + name + "\n"
             + "Description : " + description + "\n"
             + "Location    : " + location + "\n"
             + "Reported on : " + reportedAt.format(FULL) + "\n"
             + "Status      : " + status + "\n"
             + "Reported by : " + reportedBy + "\n"
             + "Contact     : " + contact;
    }
}
