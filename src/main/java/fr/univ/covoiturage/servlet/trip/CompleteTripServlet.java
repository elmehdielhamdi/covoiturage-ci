package fr.univ.covoiturage.servlet.trip;

import fr.univ.covoiturage.service.TripException;
import fr.univ.covoiturage.service.TripService;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.FlashMessages;
import fr.univ.covoiturage.web.SessionUtils;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "CompleteTripServlet", urlPatterns = "/trips/complete")
public class CompleteTripServlet extends HttpServlet {
    @EJB
    private TripService tripService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = SessionUtils.requireUserMode(request, response, SessionUtils.DRIVER_MODE);

        if (userId == null) {
            return;
        }

        if (!CsrfTokens.isValid(request)) {
            FlashMessages.error(request, "Requête invalide.");
            response.sendRedirect(request.getContextPath() + "/trips");
            return;
        }

        try {
            tripService.complete(userId, parseId(request.getParameter("id")));
            FlashMessages.success(request, "Trajet terminé.");
        } catch (TripException exception) {
            FlashMessages.error(request, exception.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/trips");
    }

    private Long parseId(String value) {
        if (value == null) {
            throw new TripException("Identifiant invalide.");
        }

        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            throw new TripException("Identifiant invalide.");
        }
    }
}
