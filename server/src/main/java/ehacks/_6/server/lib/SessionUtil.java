package ehacks._6.server.lib;

import java.security.SecureRandom;
import java.util.HexFormat;

public class SessionUtil {
    private static final SecureRandom secureRandom = new SecureRandom();

    public static String generateSessionId() {
        byte[] bytes = new byte[32]; // 256 bits
        secureRandom.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public static boolean isValidSessionId(String sessionId) {
        if (sessionId == null || sessionId.length() != 64) {
            return false;
        }
        return sessionId.matches("[0-9a-fA-F]{64}");
    }
}
