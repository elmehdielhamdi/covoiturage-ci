package fr.univ.covoiturage.servlet;

import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.HtmlEscaper;
import fr.univ.covoiturage.web.SessionUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "ModeServlet", urlPatterns = "/mode")
public class ModeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireUserId(request, response);

        if (userId == null) {
            return;
        }

        preparePage(request, null);
        request.getRequestDispatcher("/WEB-INF/views/mode/select.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireUserId(request, response);

        if (userId == null) {
            return;
        }

        if (!CsrfTokens.isValid(request)) {
            preparePage(request, "Requête invalide.");
            request.getRequestDispatcher("/WEB-INF/views/mode/select.jsp").forward(request, response);
            return;
        }

        if (!SessionUtils.setUserMode(request, request.getParameter("mode"))) {
            preparePage(request, "Choix invalide.");
            request.getRequestDispatcher("/WEB-INF/views/mode/select.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/home");
    }

    private void preparePage(HttpServletRequest request, String error) {
        String currentMode = SessionUtils.currentUserMode(request);
        request.setAttribute("csrfToken", CsrfTokens.get(request));
        request.setAttribute("error", HtmlEscaper.escape(error));
        request.setAttribute(
                "passengerModeClass",
                SessionUtils.PASSENGER_MODE.equals(currentMode) ? " is-selected" : ""
        );
        request.setAttribute(
                "driverModeClass",
                SessionUtils.DRIVER_MODE.equals(currentMode) ? " is-selected" : ""
        );
    }
}
