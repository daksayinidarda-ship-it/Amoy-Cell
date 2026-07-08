package konterpulsa.web;

import konterpulsa.models.User;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

public class SessionManager {
    private static final Map<String, User> sessions = new ConcurrentHashMap<>();
    private static final Map<String, Long> sessionTime = new ConcurrentHashMap<>();
    private static final long SESSION_TIMEOUT = 30 * 60 * 1000; // 30 menit

    public static String createSession(User user) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, user);
        sessionTime.put(token, System.currentTimeMillis());
        return token;
    }

    public static User getUser(String token) {
        if (token == null) return null;
        Long time = sessionTime.get(token);
        if (time == null) return null;
        if (System.currentTimeMillis() - time > SESSION_TIMEOUT) {
            sessions.remove(token);
            sessionTime.remove(token);
            return null;
        }
        // Update waktu akses
        sessionTime.put(token, System.currentTimeMillis());
        return sessions.get(token);
    }

    public static void removeSession(String token) {
        if (token != null) {
            sessions.remove(token);
            sessionTime.remove(token);
        }
    }
}