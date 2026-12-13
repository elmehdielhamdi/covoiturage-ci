package fr.univ.covoiturage.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

public final class SessionUtils {
    public static final String USER_MODE_ATTRIBUTE = "userMode";
    public static final String PASSENGER_MODE = "PASSENGER";
    public static final String DRIVER_MODE = "DRIVER";

    private SessionUtils() {
    }

    public static Long currentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object userId = session.getAttribute("userId");
        return userId instanceof Long ? (Long) userId : null;
    }

    public static Long requireUserId(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = currentUserId(request);

        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
        }

        return userId;
    }

    public static String currentUserMode(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object userMode = session.getAttribute(USER_MODE_ATTRIBUTE);
        return userMode instanceof String value && isKnownMode(value) ? value : null;
    }

    public static Long requireSelectedMode(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = requireUserId(request, response);

        if (userId == null) {
            return null;
        }

        if (currentUserMode(request) == null) {
            response.sendRedirect(request.getContextPath() + "/mode");
            return null;
        }

        return userId;
    }

    public static Long requireUserMode(
            HttpServletRequest request,
            HttpServletResponse response,
            String requiredMode
    ) throws IOException {
        Long userId = requireUserId(request, response);

        if (userId == null) {
            return null;
        }

        String currentMode = currentUserMode(request);

        if (currentMode == null) {
            response.sendRedirect(request.getContextPath() + "/mode");
            return null;
        }

        if (!currentMode.equals(requiredMode)) {
            response.sendRedirect(request.getContextPath() + landingPathForMode(currentMode));
            return null;
        }

        return userId;
    }

    public static boolean setUserMode(HttpServletRequest request, String mode) {
        String cleanMode = normalizeMode(mode);

        if (cleanMode == null) {
            return false;
        }

        request.getSession().setAttribute(USER_MODE_ATTRIBUTE, cleanMode);
        return true;
    }

    public static void clearUserMode(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.removeAttribute(USER_MODE_ATTRIBUTE);
        }
    }

    public static String landingPathForCurrentMode(HttpServletRequest request) {
        return landingPathForMode(currentUserMode(request));
    }

    public static String landingPathForMode(String mode) {
        if (DRIVER_MODE.equals(mode)) {
            return "/driver/requests";
        }

        if (PASSENGER_MODE.equals(mode)) {
            return "/requests";
        }

        return "/mode";
    }

    public static boolean isKnownMode(String mode) {
        return PASSENGER_MODE.equals(mode) || DRIVER_MODE.equals(mode);
    }

    private static String normalizeMode(String mode) {
        if (mode == null) {
            return null;
        }

        String cleanMode = mode.trim().toUpperCase();
        return isKnownMode(cleanMode) ? cleanMode : null;
    }
}
