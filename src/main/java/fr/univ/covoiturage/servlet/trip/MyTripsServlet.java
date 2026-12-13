package fr.univ.covoiturage.servlet.trip;

import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.service.TripService;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.FlashMessages;
import fr.univ.covoiturage.web.HtmlEscaper;
import fr.univ.covoiturage.web.SessionUtils;
import fr.univ.covoiturage.web.TripPageBuilder;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "MyTripsServlet", urlPatterns = "/trips")
public class MyTripsServlet extends HttpServlet {
    @EJB
    private TripService tripService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireSelectedMode(request, response);

        if (userId == null) {
            return;
        }

        String userMode = SessionUtils.currentUserMode(request);
        List<Trip> trips = SessionUtils.DRIVER_MODE.equals(userMode)
                ? tripService.findByDriver(userId)
                : tripService.findByPassenger(userId);
        String csrfToken = CsrfTokens.get(request);
        request.setAttribute("csrfToken", csrfToken);
        request.setAttribute("success", HtmlEscaper.escape(FlashMessages.consumeSuccess(request)));
        request.setAttribute("error", HtmlEscaper.escape(FlashMessages.consumeError(request)));
        request.setAttribute("tripListContent", TripPageBuilder.content(request.getContextPath(), csrfToken, trips, userMode));
        request.getRequestDispatcher("/WEB-INF/views/trip/list.jsp").forward(request, response);
    }
}
