package fr.univ.covoiturage.servlet.rating;

import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.service.RatingException;
import fr.univ.covoiturage.service.RatingService.RatingFormData;
import fr.univ.covoiturage.service.RatingService;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.FlashMessages;
import fr.univ.covoiturage.web.HtmlEscaper;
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

@WebServlet(name = "NewRatingServlet", urlPatterns = "/ratings/new")
public class NewRatingServlet extends HttpServlet {
    @EJB
    private RatingService ratingService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireSelectedMode(request, response);

        if (userId == null) {
            return;
        }

        Long tripId = null;

        try {
            tripId = parseId(request.getParameter("tripId"));
            prepareForm(request, userId, tripId);
            request.setAttribute("error", HtmlEscaper.escape(FlashMessages.consumeError(request)));
            request.getRequestDispatcher("/WEB-INF/views/rating/new.jsp").forward(request, response);
        } catch (RatingException exception) {
            FlashMessages.error(request, exception.getMessage());
            response.sendRedirect(request.getContextPath() + redirectPath(tripId));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireSelectedMode(request, response);

        if (userId == null) {
            return;
        }

        Long tripId = null;

        try {
            tripId = parseId(request.getParameter("tripId"));
        } catch (RatingException exception) {
            FlashMessages.error(request, exception.getMessage());
            response.sendRedirect(request.getContextPath() + "/trips");
            return;
        }

        if (!CsrfTokens.isValid(request)) {
            FlashMessages.error(request, "Requête invalide.");
            response.sendRedirect(request.getContextPath() + "/ratings/new?tripId=" + tripId);
            return;
        }

        try {
            ratingService.create(userId, tripId, request.getParameter("score"), request.getParameter("comment"));
            FlashMessages.success(request, "Note enregistrée.");
            response.sendRedirect(request.getContextPath() + "/trips/detail?id=" + tripId);
        } catch (RatingException exception) {
            request.setAttribute("error", HtmlEscaper.escape(exception.getMessage()));
            request.setAttribute("score", HtmlEscaper.escape(request.getParameter("score")));
            request.setAttribute("comment", HtmlEscaper.escape(request.getParameter("comment")));

            try {
                prepareForm(request, userId, tripId);
                request.getRequestDispatcher("/WEB-INF/views/rating/new.jsp").forward(request, response);
            } catch (RatingException formException) {
                FlashMessages.error(request, exception.getMessage());
                response.sendRedirect(request.getContextPath() + redirectPath(tripId));
            }
        }
    }

    private void prepareForm(HttpServletRequest request, Long userId, Long tripId) {
        RatingFormData formData = ratingService.formDataForNewRating(userId, tripId);
        Trip trip = formData.trip();
        RideRequest rideRequest = trip.getRideRequest();
        UserAccount ratedUser = formData.ratedUser();
        boolean raterIsDriver = trip.getDriver().getId().equals(formData.rater().getId());

        request.setAttribute("csrfToken", CsrfTokens.get(request));
        request.setAttribute("tripId", tripId);
        request.setAttribute("createdAt", TripPageBuilder.createdAt(trip));
        request.setAttribute("status", TripPageBuilder.statusBadge(trip.getStatus()));
        request.setAttribute("userRole", raterIsDriver ? "Conducteur" : "Passager");
        request.setAttribute("ratedRole", raterIsDriver ? "le passager" : "le conducteur");
        request.setAttribute("ratedUser", TripPageBuilder.userLabel(ratedUser));
        request.setAttribute("pickupLocation", HtmlEscaper.escape(rideRequest.getPickupLocation()));
        request.setAttribute("pickupLatitude", coordinate(rideRequest.getPickupLatitude()));
        request.setAttribute("pickupLongitude", coordinate(rideRequest.getPickupLongitude()));
        request.setAttribute("destination", HtmlEscaper.escape(rideRequest.getDestination()));
        request.setAttribute("destinationLatitude", coordinate(rideRequest.getDestinationLatitude()));
        request.setAttribute("destinationLongitude", coordinate(rideRequest.getDestinationLongitude()));
        request.setAttribute("requestedSeats", RideRequestPageBuilder.seatLabel(rideRequest.getRequestedSeats()));
    }

    private Long parseId(String value) {
        if (value == null) {
            throw new RatingException("Identifiant invalide.");
        }

        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            throw new RatingException("Identifiant invalide.");
        }
    }

    private String redirectPath(Long tripId) {
        if (tripId == null) {
            return "/trips";
        }

        return "/trips/detail?id=" + tripId;
    }

    private String coordinate(Double value) {
        return value == null ? "" : value.toString();
    }
}
