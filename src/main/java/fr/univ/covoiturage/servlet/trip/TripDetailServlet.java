package fr.univ.covoiturage.servlet.trip;

import fr.univ.covoiturage.model.Rating;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.service.RatingException;
import fr.univ.covoiturage.service.RatingService;
import fr.univ.covoiturage.service.TripException;
import fr.univ.covoiturage.service.TripService;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.FlashMessages;
import fr.univ.covoiturage.web.HtmlEscaper;
import fr.univ.covoiturage.web.RatingPageBuilder;
import fr.univ.covoiturage.web.RideRequestPageBuilder;
import fr.univ.covoiturage.web.SessionUtils;
import fr.univ.covoiturage.web.TripPageBuilder;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "TripDetailServlet", urlPatterns = "/trips/detail")
public class TripDetailServlet extends HttpServlet {
    @EJB
    private TripService tripService;

    @EJB
    private RatingService ratingService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireSelectedMode(request, response);

        if (userId == null) {
            return;
        }

        try {
            String userMode = SessionUtils.currentUserMode(request);
            Long tripId = parseId(request.getParameter("id"));
            Trip trip = SessionUtils.DRIVER_MODE.equals(userMode)
                    ? tripService.findByIdForDriver(userId, tripId)
                    : tripService.findByIdForPassenger(userId, tripId);
            RideRequest rideRequest = trip.getRideRequest();
            Rating rating = ratingService.findGivenRating(userId, trip.getId());
            String csrfToken = CsrfTokens.get(request);

            request.setAttribute("success", HtmlEscaper.escape(FlashMessages.consumeSuccess(request)));
            request.setAttribute("error", HtmlEscaper.escape(FlashMessages.consumeError(request)));
            request.setAttribute("csrfToken", csrfToken);
            request.setAttribute("tripId", trip.getId());
            request.setAttribute("driver", TripPageBuilder.userLabel(trip.getDriver()));
            request.setAttribute("passenger", TripPageBuilder.userLabel(trip.getPassenger()));
            request.setAttribute("requestedSeats", RideRequestPageBuilder.seatLabel(rideRequest.getRequestedSeats()));
            request.setAttribute("pickupLocation", HtmlEscaper.escape(rideRequest.getPickupLocation()));
            request.setAttribute("pickupLatitude", coordinate(rideRequest.getPickupLatitude()));
            request.setAttribute("pickupLongitude", coordinate(rideRequest.getPickupLongitude()));
            request.setAttribute("destination", HtmlEscaper.escape(rideRequest.getDestination()));
            request.setAttribute("destinationLatitude", coordinate(rideRequest.getDestinationLatitude()));
            request.setAttribute("destinationLongitude", coordinate(rideRequest.getDestinationLongitude()));
            request.setAttribute("createdAt", TripPageBuilder.createdAt(trip));
            request.setAttribute("status", TripPageBuilder.statusBadge(trip.getStatus()));
            request.setAttribute("completeForm", SessionUtils.DRIVER_MODE.equals(userMode)
                    && trip.getStatus() == TripStatus.IN_PROGRESS
                    ? TripPageBuilder.completeForm(request.getContextPath(), trip.getId(), csrfToken)
                    : "");
            request.setAttribute("ratingSection", RatingPageBuilder.detailSection(request.getContextPath(), trip, rating, userId));
            request.getRequestDispatcher("/WEB-INF/views/trip/detail.jsp").forward(request, response);
        } catch (TripException | RatingException exception) {
            FlashMessages.error(request, exception.getMessage());
            response.sendRedirect(request.getContextPath() + "/trips");
        }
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

    private String coordinate(Double value) {
        return value == null ? "" : value.toString();
    }
}
