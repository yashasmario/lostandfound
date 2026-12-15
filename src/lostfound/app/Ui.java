package lostfound.app;

/** Small helper for coloured, boxed terminal output. */
public class Ui {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN = "\u001B[36m";

    public static void banner(String text) {
        String bar = "═".repeat(text.length() + 4);
        System.out.println(CYAN + BOLD + "╔" + bar + "╗");
        System.out.println("║  " + text + "  ║");
        System.out.println("╚" + bar + "╝" + RESET);
    }

    /** Options are written as "key=label", e.g. "1=Register". */
    public static void menu(String title, String... options) {
        System.out.println("\n" + CYAN + BOLD + "── " + title + " ──" + RESET);
        for (String o : options) {
            String[] parts = o.split("=", 2);
            System.out.println("  " + YELLOW + "[" + parts[0] + "]" + RESET + " " + parts[1]);
        }
    }

    public static void success(String msg) { System.out.println(GREEN + "✔ " + msg + RESET); }
    public static void error(String msg)   { System.out.println(RED + "✘ " + msg + RESET); }
    public static void info(String msg)    { System.out.println(YELLOW + "• " + msg + RESET); }

    public static void tableHeader() {
        System.out.println(BOLD + String.format("%-4s %-18s %-9s %s", "ID", "ITEM", "STATUS", "LOCATION") + RESET);
        System.out.println("─".repeat(50));
    }

    /** Draws a box around multi-line plain text. */
    public static void box(String text) {
        String[] lines = text.split("\n");
        int width = 0;
        for (String l : lines) width = Math.max(width, l.length());
        System.out.println(CYAN + "┌" + "─".repeat(width + 2) + "┐" + RESET);
        for (String l : lines)
            System.out.println(CYAN + "│" + RESET + " " + l + " ".repeat(width - l.length()) + " " + CYAN + "│" + RESET);
        System.out.println(CYAN + "└" + "─".repeat(width + 2) + "┘" + RESET);
    }

    public static String prompt(String text) { return CYAN + "› " + RESET + text; }
}
