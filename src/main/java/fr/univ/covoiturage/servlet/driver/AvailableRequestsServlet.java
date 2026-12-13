package fr.univ.covoiturage.servlet.driver;

import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.service.DriverRequestService;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.DriverRequestPageBuilder;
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
import java.util.List;

@WebServlet(name = "AvailableRequestsServlet", urlPatterns = "/driver/requests")
public class AvailableRequestsServlet extends HttpServlet {
    @EJB
    private DriverRequestService driverRequestService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireUserMode(request, response, SessionUtils.DRIVER_MODE);

        if (userId == null) {
            return;
        }

        List<RideRequest> rideRequests = driverRequestService.findAvailableRequests(userId);
        String csrfToken = CsrfTokens.get(request);
        request.setAttribute("csrfToken", csrfToken);
        request.setAttribute("success", HtmlEscaper.escape(FlashMessages.consumeSuccess(request)));
        request.setAttribute("error", HtmlEscaper.escape(FlashMessages.consumeError(request)));
        request.setAttribute("requestListContent", DriverRequestPageBuilder.content(request.getContextPath(), csrfToken, rideRequests));
        request.getRequestDispatcher("/WEB-INF/views/driver/available.jsp").forward(request, response);
    }
}
