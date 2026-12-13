package fr.univ.covoiturage.servlet.request;

import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.service.RideRequestService;
import fr.univ.covoiturage.service.TripService;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.FlashMessages;
import fr.univ.covoiturage.web.HtmlEscaper;
import fr.univ.covoiturage.web.RideRequestPageBuilder;
import fr.univ.covoiturage.web.SessionUtils;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "MyRideRequestsServlet", urlPatterns = "/requests")
public class MyRideRequestsServlet extends HttpServlet {
    @EJB
    private RideRequestService rideRequestService;

    @EJB
    private TripService tripService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireUserMode(request, response, SessionUtils.PASSENGER_MODE);

        if (userId == null) {
            return;
        }

        RideRequest activeRequest = rideRequestService.findActiveByPassenger(userId);
        Trip activeTrip = activeRequest == null ? tripService.findActiveByPassenger(userId) : null;
        String csrfToken = CsrfTokens.get(request);
        request.setAttribute("csrfToken", csrfToken);
        request.setAttribute("success", HtmlEscaper.escape(FlashMessages.consumeSuccess(request)));
        request.setAttribute("error", HtmlEscaper.escape(FlashMessages.consumeError(request)));
        request.setAttribute(
                "requestContent",
                content(request.getContextPath(), csrfToken, activeRequest, activeTrip)
        );
        request.getRequestDispatcher("/WEB-INF/views/request/list.jsp").forward(request, response);
    }

    private String content(String contextPath, String csrfToken, RideRequest activeRequest, Trip activeTrip) {
        if (activeRequest != null) {
            return RideRequestPageBuilder.activeCard(contextPath, csrfToken, activeRequest);
        }

        if (activeTrip != null) {
            return RideRequestPageBuilder.activeTripCard(contextPath, activeTrip);
        }

        return RideRequestPageBuilder.emptyActiveRequest(contextPath);
    }
}
