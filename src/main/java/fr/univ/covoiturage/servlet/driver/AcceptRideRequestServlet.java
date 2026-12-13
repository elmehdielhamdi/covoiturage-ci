package fr.univ.covoiturage.servlet.driver;

import fr.univ.covoiturage.service.DriverRequestService;
import fr.univ.covoiturage.service.RideRequestException;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.FlashMessages;
import fr.univ.covoiturage.web.SessionUtils;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AcceptRideRequestServlet", urlPatterns = "/driver/requests/accept")
public class AcceptRideRequestServlet extends HttpServlet {
    @EJB
    private DriverRequestService driverRequestService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = SessionUtils.requireUserMode(request, response, SessionUtils.DRIVER_MODE);

        if (userId == null) {
            return;
        }

        if (!CsrfTokens.isValid(request)) {
            FlashMessages.error(request, "Requête invalide.");
            response.sendRedirect(request.getContextPath() + "/driver/requests");
            return;
        }

        try {
            driverRequestService.accept(userId, parseId(request.getParameter("id")));
            FlashMessages.success(request, "Demande acceptée.");
        } catch (RideRequestException exception) {
            FlashMessages.error(request, exception.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/driver/requests");
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            throw new RideRequestException("Identifiant invalide.");
        }
    }
}
