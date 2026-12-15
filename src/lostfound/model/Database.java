package lostfound.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Everything we save to the file. */
public class Database implements Serializable {
    public final Map<String, User> users = new HashMap<>();
    public final List<Item> items = new ArrayList<>();
}
