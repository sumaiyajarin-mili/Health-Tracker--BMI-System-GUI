import java.util.HashMap;
import java.util.Map;
public class UserManager {
    private Map<String, User> users = new HashMap<>();
    public boolean register(String username, String password) {
        if (users.containsKey(username) || username.isEmpty()) return false;
        users.put(username, new User(username, password));
        return true;
    }
    public boolean login(String username, String password) {
        User u = users.get(username);
        return u != null && u.getPassword().equals(password);
    }
}

