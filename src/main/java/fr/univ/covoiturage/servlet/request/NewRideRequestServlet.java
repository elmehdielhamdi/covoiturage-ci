package fr.univ.covoiturage.servlet.request;

import fr.univ.covoiturage.service.RideRequestException;
import fr.univ.covoiturage.service.RideRequestService;
import fr.univ.covoiturage.service.TripService;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.FlashMessages;
import fr.univ.covoiturage.web.HtmlEscaper;
import fr.univ.covoiturage.web.SessionUtils;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "NewRideRequestServlet", urlPatterns = "/requests/new")
public class NewRideRequestServlet extends HttpServlet {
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

        if (rideRequestService.findActiveByPassenger(userId) != null) {
            FlashMessages.error(request, "Vous avez déjà une demande active.");
            response.sendRedirect(request.getContextPath() + "/requests");
            return;
        }

        if (tripService.findActiveByPassenger(userId) != null) {
            FlashMessages.error(request, "Vous avez déjà un trajet en cours.");
            response.sendRedirect(request.getContextPath() + "/requests");
            return;
        }

        prepareForm(request, null);
        request.getRequestDispatcher("/WEB-INF/views/request/new.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireUserMode(request, response, SessionUtils.PASSENGER_MODE);

        if (userId == null) {
            return;
        }

        if (!CsrfTokens.isValid(request)) {
            prepareForm(request, "Requête invalide.");
            request.getRequestDispatcher("/WEB-INF/views/request/new.jsp").forward(request, response);
            return;
        }

        try {
            rideRequestService.create(
                    userId,
                    request.getParameter("pickupLocation"),
                    request.getParameter("destination"),
                    request.getParameter("requestedSeats"),
                    request.getParameter("pickupLatitude"),
                    request.getParameter("pickupLongitude"),
                    request.getParameter("destinationLatitude"),
                    request.getParameter("destinationLongitude")
            );
            FlashMessages.success(request, "Demande créée.");
            response.sendRedirect(request.getContextPath() + "/requests");
        } catch (RideRequestException exception) {
            prepareForm(request, exception.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/request/new.jsp").forward(request, response);
        }
    }

    private void prepareForm(HttpServletRequest request, String error) {
        request.setAttribute("csrfToken", CsrfTokens.get(request));
        request.setAttribute("error", HtmlEscaper.escape(error));
        request.setAttribute("pickupLocation", HtmlEscaper.escape(request.getParameter("pickupLocation")));
        request.setAttribute("destination", HtmlEscaper.escape(request.getParameter("destination")));
        request.setAttribute("requestedSeats", HtmlEscaper.escape(request.getParameter("requestedSeats")));
        request.setAttribute("pickupLatitude", HtmlEscaper.escape(request.getParameter("pickupLatitude")));
        request.setAttribute("pickupLongitude", HtmlEscaper.escape(request.getParameter("pickupLongitude")));
        request.setAttribute("destinationLatitude", HtmlEscaper.escape(request.getParameter("destinationLatitude")));
        request.setAttribute("destinationLongitude", HtmlEscaper.escape(request.getParameter("destinationLongitude")));
    }
}
