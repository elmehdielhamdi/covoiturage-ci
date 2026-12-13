package fr.univ.covoiturage.web;

import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.UserAccount;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class DriverRequestPageBuilder {
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private DriverRequestPageBuilder() {
    }

    public static String content(String contextPath, String csrfToken, List<RideRequest> requests) {
        if (requests.isEmpty()) {
            return PageStateBuilder.emptyState(
                    "ph-car",
                    "Aucune demande disponible",
                    "Les demandes compatibles avec vos places apparaîtront ici."
            );
        }

        return "<section class=\"ride-card-list\" aria-label=\"Demandes disponibles\">"
                + cards(contextPath, csrfToken, requests)
                + "</section>";
    }

    public static String cards(String contextPath, String csrfToken, List<RideRequest> requests) {
        StringBuilder cards = new StringBuilder();
        String safeCsrfToken = HtmlEscaper.escape(csrfToken);

        for (RideRequest request : requests) {
            cards.append("<article class=\"ride-card ride-card--available\">");
            cards.append("<div class=\"ride-card__id\">#").append(request.getId()).append("</div>");
            cards.append("<div class=\"ride-card__person\">");
            cards.append("<span class=\"ride-card__label\">Passager</span>");
            cards.append("<strong><i class=\"ph ph-user\" aria-hidden=\"true\"></i>")
                    .append(passengerLabel(request.getPassenger()))
                    .append("</strong>");
            cards.append("</div>");
            cards.append(route(request.getPickupLocation(), request.getDestination()));
            cards.append("<div class=\"ride-card__meta\">");
            cards.append(metaLine("ph-users", RideRequestPageBuilder.seatLabel(request.getRequestedSeats())));
            cards.append("<time datetime=\"").append(request.getCreatedAt()).append("\">");
            cards.append("<span>").append(DAY_FORMATTER.format(request.getCreatedAt())).append("</span>");
            cards.append("<strong>").append(TIME_FORMATTER.format(request.getCreatedAt())).append("</strong>");
            cards.append("</time>");
            cards.append("</div>");
            cards.append("<div class=\"ride-card__actions action-group\">");
            cards.append(actionForm(contextPath, "/driver/requests/accept", "Accepter", request.getId(), safeCsrfToken));
            cards.append(actionForm(contextPath, "/driver/requests/refuse", "Refuser", request.getId(), safeCsrfToken));
            cards.append("</div>");
            cards.append("</article>");
        }

        return cards.toString();
    }

    private static String passengerLabel(UserAccount passenger) {
        return HtmlEscaper.escape(passenger.getFirstName() + " " + passenger.getLastName());
    }

    private static String actionForm(String contextPath, String path, String label, Long requestId, String safeCsrfToken) {
        StringBuilder form = new StringBuilder();
        String buttonClass = path.endsWith("/refuse")
                ? "button button--small button--danger"
                : "button button--small";
        form.append("<form class=\"inline-form\" method=\"post\" action=\"").append(contextPath).append(path).append("\">");
        form.append("<input type=\"hidden\" name=\"id\" value=\"").append(requestId).append("\">");
        form.append("<input type=\"hidden\" name=\"").append(CsrfTokens.PARAMETER_NAME).append("\" value=\"").append(safeCsrfToken).append("\">");
        form.append("<button class=\"").append(buttonClass).append("\" type=\"submit\">").append(label).append("</button>");
        form.append("</form>");
        return form.toString();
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
