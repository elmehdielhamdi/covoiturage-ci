package fr.univ.covoiturage.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class CsrfTokens {
    public static final String PARAMETER_NAME = "csrfToken";
    private static final String SESSION_ATTRIBUTE = "csrfToken";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private CsrfTokens() {
    }

    public static String get(HttpServletRequest request) {
        HttpSession session = request.getSession();
        Object token = session.getAttribute(SESSION_ATTRIBUTE);

        if (token instanceof String existingToken) {
            return existingToken;
        }

        String newToken = generate();
        session.setAttribute(SESSION_ATTRIBUTE, newToken);
        return newToken;
    }

    public static void rotate(HttpServletRequest request) {
        HttpSession session = request.getSession();
        session.setAttribute(SESSION_ATTRIBUTE, generate());
    }

    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return false;
        }

        Object expectedToken = session.getAttribute(SESSION_ATTRIBUTE);
        String receivedToken = request.getParameter(PARAMETER_NAME);

        if (!(expectedToken instanceof String expected) || receivedToken == null) {
            return false;
        }

        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                receivedToken.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String generate() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
