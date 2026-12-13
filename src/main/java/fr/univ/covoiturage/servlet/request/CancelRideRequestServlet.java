package fr.univ.covoiturage.servlet.request;

import fr.univ.covoiturage.service.RideRequestException;
import fr.univ.covoiturage.service.RideRequestService;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.FlashMessages;
import fr.univ.covoiturage.web.SessionUtils;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "CancelRideRequestServlet", urlPatterns = "/requests/cancel")
public class CancelRideRequestServlet extends HttpServlet {
    @EJB
    private RideRequestService rideRequestService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = SessionUtils.requireUserMode(request, response, SessionUtils.PASSENGER_MODE);

        if (userId == null) {
            return;
        }

        if (!CsrfTokens.isValid(request)) {
            FlashMessages.error(request, "Requête invalide.");
            response.sendRedirect(request.getContextPath() + "/requests");
            return;
        }

        try {
            rideRequestService.cancel(userId, parseId(request.getParameter("id")));
            FlashMessages.success(request, "Demande annulée.");
        } catch (RideRequestException exception) {
            FlashMessages.error(request, exception.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/requests");
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            throw new RideRequestException("Identifiant invalide.");
        }
    }
}
