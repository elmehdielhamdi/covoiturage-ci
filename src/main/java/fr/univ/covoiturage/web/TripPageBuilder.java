package fr.univ.covoiturage.web;

import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class TripPageBuilder {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private TripPageBuilder() {
    }

    public static String content(String contextPath, String csrfToken, List<Trip> trips, String userMode) {
        if (trips.isEmpty()) {
            boolean driverMode = SessionUtils.DRIVER_MODE.equals(userMode);
            String title = driverMode ? "Aucun trajet conducteur" : "Aucun trajet passager";
            String body = driverMode
                    ? "Acceptez une demande disponible pour démarrer un trajet."
                    : "Vos trajets acceptés apparaîtront ici.";
            String href = driverMode ? contextPath + "/driver/requests" : contextPath + "/requests";
            String label = driverMode ? "Voir les demandes disponibles" : "Voir ma demande";

            return PageStateBuilder.emptyState("ph-car", title, body, href, label);
        }

        return "<section class=\"ride-card-list\" aria-label=\"Mes trajets\">"
                + cards(contextPath, csrfToken, trips, userMode)
                + "</section>";
    }

    public static String cards(String contextPath, String csrfToken, List<Trip> trips, String userMode) {
        StringBuilder cards = new StringBuilder();
        boolean driverMode = SessionUtils.DRIVER_MODE.equals(userMode);

        for (Trip trip : trips) {
            RideRequest request = trip.getRideRequest();
            UserAccount participant = driverMode ? trip.getPassenger() : trip.getDriver();
            String participantRole = driverMode ? "Passager" : "Conducteur";
            String participantIcon = driverMode ? "ph-user" : "ph-steering-wheel";

            cards.append("<article class=\"ride-card ride-card--trip\">");
            cards.append("<div class=\"ride-card__id\">#").append(trip.getId()).append("</div>");
            cards.append("<div class=\"ride-card__person\">");
            cards.append("<span class=\"ride-card__label\">").append(participantRole).append("</span>");
            cards.append("<strong><i class=\"ph ").append(participantIcon).append("\" aria-hidden=\"true\"></i>")
                    .append(userLabel(participant))
                    .append("</strong>");
            cards.append("</div>");
            cards.append(route(request.getPickupLocation(), request.getDestination()));
            cards.append("<div class=\"ride-card__meta\">");
            cards.append(metaLine("ph-users", RideRequestPageBuilder.seatLabel(request.getRequestedSeats())));
            cards.append("<time datetime=\"").append(trip.getCreatedAt()).append("\">");
            cards.append("<span>").append(DAY_FORMATTER.format(trip.getCreatedAt())).append("</span>");
            cards.append("<strong>").append(TIME_FORMATTER.format(trip.getCreatedAt())).append("</strong>");
            cards.append("</time>");
            cards.append(statusBadge(trip.getStatus()));
            cards.append("</div>");
            cards.append("<div class=\"ride-card__actions action-group\">");
            cards.append("<a class=\"button button--small button--secondary\" href=\"")
                    .append(contextPath)
                    .append("/trips/detail?id=")
                    .append(trip.getId())
                    .append("\">Voir</a>");

            if (driverMode && trip.getStatus() == TripStatus.IN_PROGRESS) {
                cards.append(completeForm(contextPath, trip.getId(), csrfToken));
            }

            cards.append("</div>");
            cards.append("</article>");
        }

        return cards.toString();
    }

    public static String completeForm(String contextPath, Long tripId, String csrfToken) {
        String safeCsrfToken = HtmlEscaper.escape(csrfToken);
        StringBuilder form = new StringBuilder();
        form.append("<form class=\"inline-form\" method=\"post\" action=\"").append(contextPath).append("/trips/complete\">");
        form.append("<input type=\"hidden\" name=\"id\" value=\"").append(tripId).append("\">");
        form.append("<input type=\"hidden\" name=\"").append(CsrfTokens.PARAMETER_NAME).append("\" value=\"").append(safeCsrfToken).append("\">");
        form.append("<button class=\"button button--small\" type=\"submit\">Marquer comme terminé</button>");
        form.append("</form>");
        return form.toString();
    }

    public static String userLabel(UserAccount user) {
        return HtmlEscaper.escape(user.getFirstName() + " " + user.getLastName());
    }

    public static String createdAt(Trip trip) {
        return DATE_FORMATTER.format(trip.getCreatedAt());
    }

    public static String statusLabel(TripStatus status) {
        if (status == TripStatus.COMPLETED) {
            return "Terminé";
        }

        return "En cours";
    }

    public static String statusBadge(TripStatus status) {
        String className = status == TripStatus.COMPLETED ? "badge--completed" : "badge--progress";
        return "<span class=\"badge " + className + "\">" + statusLabel(status) + "</span>";
    }

    private static String route(String pickupLocation, String destination) {
        return "<div class=\"ride-card__route\">"
                + routePoint("pickup", "Point de départ", pickupLocation)
                + "<div class=\"ride-card__route-line\" aria-hidden=\"true\"><i class=\"ph ph-arrow-down\"></i></div>"
                + routePoint("destination", "Destination", destination)
                + "</div>";
    }

    private static String routePoint(String type, String label, String value) {
        return "<div class=\"ride-card__route-point ride-card__route-point--" + type + "\">"
                + "<i class=\"ph-fill ph-map-pin\" aria-hidden=\"true\"></i>"
                + "<span>"
                + "<span class=\"ride-card__label\">" + label + "</span>"
                + "<strong>" + HtmlEscaper.escape(value) + "</strong>"
                + "</span>"
                + "</div>";
    }

    private static String metaLine(String icon, String value) {
        return "<span class=\"ride-card__meta-line\">"
                + "<i class=\"ph " + icon + "\" aria-hidden=\"true\"></i>"
                + HtmlEscaper.escape(value)
                + "</span>";
    }
}
