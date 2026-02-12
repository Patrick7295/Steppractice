
import java.util.*;
        import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class UsernameAvailabilityChecker {

    // username -> userId mapping
    private final ConcurrentHashMap<String, Integer> usernameMap;

    // username -> attempt frequency
    private final ConcurrentHashMap<String, AtomicInteger> attemptFrequency;

    public UsernameAvailabilityChecker() {
        usernameMap = new ConcurrentHashMap<>();
        attemptFrequency = new ConcurrentHashMap<>();
    }

    // Register a user (for simulation)
    public boolean registerUser(String username, int userId) {
        if (usernameMap.putIfAbsent(username.toLowerCase(), userId) == null) {
            return true;
        }
        return false;
    }

    // O(1) availability check
    public boolean checkAvailability(String username) {
        username = username.toLowerCase();

        // Track attempt frequency
        attemptFrequency.putIfAbsent(username, new AtomicInteger(0));
        attemptFrequency.get(username).incrementAndGet();

        return !usernameMap.containsKey(username);
    }

    // Suggest alternatives if username is taken
    public List<String> suggestAlternatives(String username) {
        username = username.toLowerCase();
        List<String> suggestions = new ArrayList<>();

        if (checkAvailability(username)) {
            suggestions.add(username);
            return suggestions;
        }

        int counter = 1;

        // Suggest username + number
        while (suggestions.size() < 5) {
            String suggestion = username + counter;
            if (!usernameMap.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
            counter++;
        }

        // Replace underscore with dot if applicable
        if (username.contains("_")) {
            String modified = username.replace("_", ".");
            if (!usernameMap.containsKey(modified)) {
                suggestions.add(modified);
            }
        }

        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {
        String mostAttempted = null;
        int max = 0;

        for (Map.Entry<String, AtomicInteger> entry : attemptFrequency.entrySet()) {
            int count = entry.getValue().get();
            if (count > max) {
                max = count;
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted;
    }

    // ----------------- MAIN METHOD FOR TESTING -----------------
    public static void main(String[] args) {

        UsernameAvailabilityChecker checker = new UsernameAvailabilityChecker();

        // Simulate existing users
        checker.registerUser("john_doe", 1);
        checker.registerUser("admin", 2);
        checker.registerUser("player1", 3);

        // Availability checks
        System.out.println("john_doe available? " + checker.checkAvailability("john_doe"));   // false
        System.out.println("jane_smith available? " + checker.checkAvailability("jane_smith")); // true

        // Suggestions
        System.out.println("Suggestions for john_doe: " + checker.suggestAlternatives("john_doe"));

        // Simulate multiple attempts
        for (int i = 0; i < 10543; i++) {
            checker.checkAvailability("admin");
        }

        System.out.println("Most attempted username: " + checker.getMostAttempted());
    }
}
