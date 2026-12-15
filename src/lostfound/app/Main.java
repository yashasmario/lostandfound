package lostfound.app;

import lostfound.exception.AuthenticationException;
import lostfound.exception.InvalidInputException;
import lostfound.exception.ItemNotFoundException;
import lostfound.model.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String FILE = "lostfound.dat";
    private static final String LINE = "----------------------------------------";
    private static final Scanner in = new Scanner(System.in);
    private static Database db = load();

    public static void main(String[] args) {
        // Multithreading: background thread that saves data every 5 seconds
        Thread autoSave = new Thread(() -> {
            while (true) {
                try { Thread.sleep(5000); } catch (InterruptedException e) { return; }
                save();
            }
        });
        autoSave.setDaemon(true);
        autoSave.start();

        System.out.println("========================================");
        System.out.println("      Campus Lost & Found System");
        System.out.println("========================================");
        while (true) {
            System.out.println("\n1. Register\n2. Login\n3. Exit");
            String choice = ask("Choose: ");
            try {
                if (choice.equals("1")) register();
                else if (choice.equals("2")) menu(login());
                else if (choice.equals("3")) break;
                else System.out.println("Please enter 1, 2 or 3.");
            } catch (InvalidInputException | AuthenticationException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        save();
        System.out.println("Saved. Bye!");
    }

    // ---------- accounts ----------
    static void register() throws InvalidInputException {
        String name = required("Username", ask("Choose a username: "));
        String pass = required("Password", ask("Choose a password: "));
        String contact = required("Contact", ask("Your contact (phone/email): "));
        synchronized (db) {
            if (db.users.containsKey(name)) throw new InvalidInputException("Username already taken.");
            db.users.put(name, new User(name, pass, contact));
        }
        System.out.println("Registered! You can log in now.");
    }

    static User login() throws AuthenticationException {
        String name = ask("Username: ");
        String pass = ask("Password: ");
        User u;
        synchronized (db) { u = db.users.get(name); }
        if (u == null || !u.checkPassword(pass)) throw new AuthenticationException("Wrong username or password.");
        System.out.println("Welcome, " + name + "!");
        return u;
    }

    // ---------- main menu ----------
    static void menu(User user) {
        while (true) {
            System.out.println("\n--- Menu (" + user.getUsername() + ") ---");
            System.out.println("1. Report a LOST item");
            System.out.println("2. Report a FOUND item");
            System.out.println("3. Search items");
            System.out.println("4. List all items");
            System.out.println("5. View item details   (by ID or name)");
            System.out.println("6. Update item status  (by ID or name)");
            System.out.println("0. Logout");
            String choice = ask("Choose: ");
            try {
                switch (choice) {
                    case "1": report(user, ItemStatus.LOST); break;
                    case "2": report(user, ItemStatus.FOUND); break;
                    case "3": search(); break;
                    case "4": printList(db.items); break;
                    case "5": viewDetails(); break;
                    case "6": updateStatus(); break;
                    case "0": return;
                    default: System.out.println("Please enter a number from the menu.");
                }
            } catch (InvalidInputException | ItemNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ---------- reporting + automatic matching ----------
    static void report(User user, ItemStatus status) throws InvalidInputException {
        System.out.println("\n-- Report a " + status + " item --");
        String name = required("Item name", ask("Item name: "));
        String desc = required("Description", ask("Short description (colour, brand, etc.): "));
        String location = required("Location", ask("Where was it " + status.name().toLowerCase() + "? "));

        Item item;
        synchronized (db) {
            item = new Item(db.items.size() + 1, name, desc, location,
                            user.getUsername(), user.getContact(), status);
            db.items.add(item);
        }
        System.out.println("\nSaved! Your report ID is " + item.getId() + ".");
        showMatches(item);
    }

    /** Suggests items of the opposite status with a similar name. */
    static void showMatches(Item item) {
        ItemStatus wanted = item.getStatus() == ItemStatus.LOST ? ItemStatus.FOUND : ItemStatus.LOST;
        List<Item> matches = new ArrayList<>();
        synchronized (db) {
            for (Item i : db.items) {
                if (i.getId() != item.getId() && i.getStatus() == wanted && i.isSimilarTo(item.getName()))
                    matches.add(i);
            }
        }
        if (matches.isEmpty()) {
            System.out.println("No matching " + wanted + " items yet. Your report stays on file.");
            return;
        }
        System.out.println("\n*** " + matches.size() + " possible match(es) - similar " + wanted + " item(s) ***");
        for (Item m : matches) {
            System.out.println(LINE);
            System.out.println(m.getDetails());
        }
        System.out.println(LINE);
        System.out.println(item.getStatus() == ItemStatus.LOST
                ? "Is one of these yours? Contact the reporter, then mark it CLAIMED (menu option 6)."
                : "These owners may be looking for it. Contact them to return the item.");
    }

    // ---------- search / list / view / update ----------
    static void search() {
        String keyword = ask("Search (name, description or location): ");
        List<Item> results = new ArrayList<>();
        synchronized (db) {
            for (Item i : db.items) if (i.matches(keyword)) results.add(i);
        }
        printList(results);
    }

    static void printList(List<Item> list) {
        synchronized (db) {
            if (list.isEmpty()) { System.out.println("No items found."); return; }
            System.out.println(LINE);
            for (Item i : list) System.out.println(i.getSummary());
            System.out.println(LINE + "\n" + list.size() + " item(s).");
        }
    }

    static void viewDetails() throws ItemNotFoundException {
        for (Item i : lookup(ask("Item ID or name: "))) {
            System.out.println(LINE);
            System.out.println(i.getDetails());
        }
        System.out.println(LINE);
    }

    static void updateStatus() throws InvalidInputException, ItemNotFoundException {
        List<Item> found = lookup(ask("Item ID or name: "));
        Item item = found.get(0);
        if (found.size() > 1) {
            System.out.println("Several items match:");
            printList(found);
            int id = parseNumber(ask("Enter the ID of the one you mean: "));
            item = null;
            for (Item i : found) if (i.getId() == id) item = i;
            if (item == null) throw new ItemNotFoundException("ID " + id + " is not in the list above.");
        }
        System.out.println("Current status of '" + item.getName() + "': " + item.getStatus());
        ItemStatus status = parseStatus(ask("New status (1=LOST, 2=FOUND, 3=CLAIMED): "));
        synchronized (db) { item.setStatus(status); }
        System.out.println("Updated.");
    }

    /** Finds items by ID (if the input is a number) or by name. */
    static List<Item> lookup(String input) throws ItemNotFoundException {
        input = input.trim();
        List<Item> result = new ArrayList<>();
        synchronized (db) {
            for (Item i : db.items) {
                boolean hit = input.matches("\\d+") ? i.getId() == Integer.parseInt(input)
                                                    : !input.isEmpty() && i.nameContains(input);
                if (hit) result.add(i);
            }
        }
        if (result.isEmpty()) throw new ItemNotFoundException("No item found for '" + input + "'.");
        return result;
    }

    // ---------- helpers ----------
    static int parseNumber(String text) throws InvalidInputException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Please enter a number.");
        }
    }

    static ItemStatus parseStatus(String text) throws InvalidInputException {
        switch (text.trim().toUpperCase()) {
            case "1": case "LOST": return ItemStatus.LOST;
            case "2": case "FOUND": return ItemStatus.FOUND;
            case "3": case "CLAIMED": return ItemStatus.CLAIMED;
            default: throw new InvalidInputException("Status must be 1, 2, 3 or LOST/FOUND/CLAIMED.");
        }
    }

    static String required(String field, String value) throws InvalidInputException {
        if (value.trim().isEmpty()) throw new InvalidInputException(field + " cannot be empty.");
        return value.trim();
    }

    static String ask(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine() : "";
    }

    static Database load() {
        try (ObjectInputStream o = new ObjectInputStream(new FileInputStream(FILE))) {
            return (Database) o.readObject();
        } catch (Exception e) {
            return new Database();   // no file yet -> start empty
        }
    }

    static void save() {
        synchronized (db) {
            try (ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream(FILE))) {
                o.writeObject(db);
            } catch (IOException e) {
                System.out.println("Could not save: " + e.getMessage());
            }
        }
    }
}
