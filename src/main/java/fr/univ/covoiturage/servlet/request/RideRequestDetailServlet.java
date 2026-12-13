package fr.univ.covoiturage.servlet.request;

import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.service.RideRequestException;
import fr.univ.covoiturage.service.RideRequestService;
import fr.univ.covoiturage.web.CsrfTokens;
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

@WebServlet(name = "RideRequestDetailServlet", urlPatterns = "/requests/detail")
public class RideRequestDetailServlet extends HttpServlet {
    @EJB
    private RideRequestService rideRequestService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireUserMode(request, response, SessionUtils.PASSENGER_MODE);

        if (userId == null) {
            return;
        }

        try {
            RideRequest rideRequest = rideRequestService.findByIdForPassenger(userId, parseId(request.getParameter("id")));
            request.setAttribute("requestId", rideRequest.getId());
            request.setAttribute("pickupLocation", HtmlEscaper.escape(rideRequest.getPickupLocation()));
            request.setAttribute("pickupLatitude", coordinate(rideRequest.getPickupLatitude()));
            request.setAttribute("pickupLongitude", coordinate(rideRequest.getPickupLongitude()));
            request.setAttribute("destination", HtmlEscaper.escape(rideRequest.getDestination()));
            request.setAttribute("destinationLatitude", coordinate(rideRequest.getDestinationLatitude()));
            request.setAttribute("destinationLongitude", coordinate(rideRequest.getDestinationLongitude()));
            request.setAttribute("requestedSeats", rideRequest.getRequestedSeats());
            request.setAttribute("createdAt", RideRequestPageBuilder.createdAt(rideRequest));
            request.setAttribute("status", RideRequestPageBuilder.statusBadge(rideRequest.getStatus()));
        } catch (RideRequestException exception) {
            request.setAttribute("error", HtmlEscaper.escape(exception.getMessage()));
        }

        request.setAttribute("csrfToken", CsrfTokens.get(request));
        request.getRequestDispatcher("/WEB-INF/views/request/detail.jsp").forward(request, response);
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            throw new RideRequestException("Identifiant invalide.");
        }
    }

    private String coordinate(Double value) {
        return value == null ? "" : value.toString();
    }
}
