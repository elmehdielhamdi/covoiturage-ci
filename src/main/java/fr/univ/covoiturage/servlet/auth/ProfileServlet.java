package fr.univ.covoiturage.servlet.auth;

import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.service.ProfileException;
import fr.univ.covoiturage.service.ProfileService;
import fr.univ.covoiturage.service.ProfileSummary;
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
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@WebServlet(name = "ProfileServlet", urlPatterns = "/profile")
public class ProfileServlet extends HttpServlet {
    private static final DateTimeFormatter MEMBER_SINCE_FORMATTER =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH);
    private static final DecimalFormat RATING_FORMATTER =
            new DecimalFormat("0.0", DecimalFormatSymbols.getInstance(Locale.FRENCH));

    @EJB
    private ProfileService profileService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireSelectedMode(request, response);

        if (userId == null) {
            return;
        }

        try {
            ProfileSummary summary = profileService.findProfile(userId);
            prepareProfile(request, summary);
            request.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(request, response);
        } catch (ProfileException exception) {
            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            response.sendRedirect(request.getContextPath() + "/login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireSelectedMode(request, response);

        if (userId == null) {
            return;
        }

        if (!CsrfTokens.isValid(request)) {
            FlashMessages.error(request, "Requête invalide.");
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        try {
            profileService.updateAvailableSeats(userId, request.getParameter("availableSeats"));
            FlashMessages.success(request, "Profil mis à jour.");
        } catch (ProfileException exception) {
            FlashMessages.error(request, exception.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/profile");
    }

    private void prepareProfile(HttpServletRequest request, ProfileSummary summary) {
        UserAccount user = summary.user();

        request.setAttribute("profileDisplayName", HtmlEscaper.escape(displayName(user)));
        request.setAttribute("profileEmail", HtmlEscaper.escape(user.getEmail()));
        request.setAttribute("profileInitials", HtmlEscaper.escape(initials(user)));
        request.setAttribute("profileMemberSince", HtmlEscaper.escape(memberSince(user.getCreatedAt())));
        request.setAttribute("profileAvailableSeats", user.getAvailableSeats());
        request.setAttribute("profileCompletedTrips", summary.completedTrips());
        request.setAttribute("profileAverageRating", HtmlEscaper.escape(averageRating(summary.averageRating())));
        request.setAttribute("profileDriverTrips", summary.driverTrips());
        request.setAttribute("profilePassengerTrips", summary.passengerTrips());
        request.setAttribute("csrfToken", CsrfTokens.get(request));
        request.setAttribute("success", HtmlEscaper.escape(FlashMessages.consumeSuccess(request)));
        request.setAttribute("error", HtmlEscaper.escape(FlashMessages.consumeError(request)));
    }

    private String displayName(UserAccount user) {
        String firstName = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String lastName = user.getLastName() == null ? "" : user.getLastName().trim();

        if (lastName.isBlank()) {
            return firstName;
        }

        return firstName + " " + lastName.charAt(0) + ".";
    }

    private String initials(UserAccount user) {
        return firstLetter(user.getFirstName()) + firstLetter(user.getLastName());
    }

    private String firstLetter(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }

        return value.trim().substring(0, 1).toUpperCase(Locale.FRENCH);
    }

    private String memberSince(LocalDateTime createdAt) {
        if (createdAt == null) {
            return "Membre depuis une date non renseignée";
        }

        return "Membre depuis " + MEMBER_SINCE_FORMATTER.format(createdAt);
    }

    private String averageRating(Double averageRating) {
        if (averageRating == null) {
            return "—";
        }

        return RATING_FORMATTER.format(averageRating);
    }
}
