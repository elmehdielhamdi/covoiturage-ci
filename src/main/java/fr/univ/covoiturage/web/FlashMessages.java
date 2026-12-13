package fr.univ.covoiturage.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class FlashMessages {
    private static final String SUCCESS_KEY = "flashSuccess";
    private static final String ERROR_KEY = "flashError";

    private FlashMessages() {
    }

    public static void success(HttpServletRequest request, String message) {
        HttpSession session = request.getSession();
        session.setAttribute(SUCCESS_KEY, message);
        session.removeAttribute(ERROR_KEY);
    }

    public static void error(HttpServletRequest request, String message) {
        HttpSession session = request.getSession();
        session.setAttribute(ERROR_KEY, message);
        session.removeAttribute(SUCCESS_KEY);
    }

    public static String consumeSuccess(HttpServletRequest request) {
        return consume(request, SUCCESS_KEY);
    }

    public static String consumeError(HttpServletRequest request) {
        return consume(request, ERROR_KEY);
    }

    private static String consume(HttpServletRequest request, String key) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return "";
        }

        Object message = session.getAttribute(key);
        session.removeAttribute(key);

        return message instanceof String ? (String) message : "";
    }
}
