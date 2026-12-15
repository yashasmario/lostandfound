package lostfound.model;

/** Interface: anything that can describe itself. */
public interface Reportable {
    String getSummary();   // one line, for lists
    String getDetails();   // full view
}
