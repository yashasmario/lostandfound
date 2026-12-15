package lostfound.model;

import java.io.Serializable;

public class User implements Serializable {
    private final String username;
    private final String password;
    private final String contact;

    public User(String username, String password, String contact) {
        this.username = username;
        this.password = password;
        this.contact = contact;
    }

    public String getUsername() { return username; }
    public String getContact()  { return contact; }
    public boolean checkPassword(String p) { return password.equals(p); }
}
