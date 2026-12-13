package fr.univ.covoiturage.web;

import fr.univ.covoiturage.model.RequestStatus;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public final class RideRequestPageBuilder {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("dd");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MMM", Locale.FRENCH);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private RideRequestPageBuilder() {
    }

    public static String tableRows(String contextPath, String csrfToken, List<RideRequest> requests) {
        StringBuilder rows = new StringBuilder();
        String safeCsrfToken = HtmlEscaper.escape(csrfToken);

        for (RideRequest request : requests) {
            rows.append("<tr>");
            rows.append("<td class=\"cell-id\">#").append(request.getId()).append("</td>");
            rows.append("<td>").append(HtmlEscaper.escape(request.getPickupLocation())).append("</td>");
            rows.append("<td>").append(HtmlEscaper.escape(request.getDestination())).append("</td>");
            rows.append("<td>").append(request.getRequestedSeats()).append("</td>");
            rows.append("<td>").append(DATE_FORMATTER.format(request.getCreatedAt())).append("</td>");
            rows.append("<td>").append(statusBadge(request.getStatus())).append("</td>");
            rows.append("<td class=\"cell-actions\"><div class=\"action-group\">");
            rows.append("<a class=\"button button--small button--secondary\" href=\"")
                    .append(contextPath)
                    .append("/requests/detail?id=")
                    .append(request.getId())
                    .append("\">Voir</a>");

            if (request.getStatus() == RequestStatus.PENDING) {
                rows.append("<form class=\"inline-form\" method=\"post\" action=\"").append(contextPath).append("/requests/cancel\">");
                rows.append("<input type=\"hidden\" name=\"id\" value=\"").append(request.getId()).append("\">");
                rows.append("<input type=\"hidden\" name=\"").append(CsrfTokens.PARAMETER_NAME).append("\" value=\"").append(safeCsrfToken).append("\">");
                rows.append("<button class=\"button button--small button--danger\" type=\"submit\">Annuler</button>");
                rows.append("</form>");
            }

            rows.append("</div></td>");
            rows.append("</tr>");
        }

        return rows.toString();
    }

    public static String cards(String contextPath, String csrfToken, List<RideRequest> requests) {
        StringBuilder cards = new StringBuilder();
        String safeCsrfToken = HtmlEscaper.escape(csrfToken);

        for (RideRequest request : requests) {
            cards.append("<article class=\"request-ticket\">");
            cards.append("<a class=\"request-ticket__link\" href=\"")
                    .append(contextPath)
                    .append("/requests/detail?id=")
                    .append(request.getId())
                    .append("\" aria-label=\"Voir la demande ")
                    .append(request.getId())
                    .append("\"></a>");
            cards.append("<div class=\"request-ticket__date\">");
            cards.append("<strong>").append(DAY_FORMATTER.format(request.getCreatedAt())).append("</strong>");
            cards.append("<span>").append(HtmlEscaper.escape(MONTH_FORMATTER.format(request.getCreatedAt()))).append("</span>");
            cards.append("<time>").append(TIME_FORMATTER.format(request.getCreatedAt())).append("</time>");
            cards.append("</div>");
            cards.append("<div class=\"request-ticket__route\">");
            cards.append(routeLine("pickup", request.getPickupLocation()));
            cards.append("<div class=\"request-ticket__route-arrow\" aria-hidden=\"true\"><i class=\"ph ph-arrow-down\"></i></div>");
            cards.append(routeLine("destination", request.getDestination()));
            cards.append("</div>");
            cards.append("<div class=\"request-ticket__status\">").append(statusBadge(request.getStatus())).append("</div>");
            cards.append("<div class=\"request-ticket__actions\">");

            if (request.getStatus() == RequestStatus.PENDING) {
                cards.append("<form class=\"inline-form\" method=\"post\" action=\"").append(contextPath).append("/requests/cancel\">");
                cards.append("<input type=\"hidden\" name=\"id\" value=\"").append(request.getId()).append("\">");
                cards.append("<input type=\"hidden\" name=\"").append(CsrfTokens.PARAMETER_NAME).append("\" value=\"").append(safeCsrfToken).append("\">");
                cards.append("<button class=\"button button--small button--danger\" type=\"submit\">Annuler</button>");
                cards.append("</form>");
            }

            cards.append("</div>");
            cards.append("</article>");
        }

        return cards.toString();
    }

    public static String activeCard(String contextPath, String csrfToken, RideRequest request) {
        if (request == null) {
            return "";
        }

        StringBuilder card = new StringBuilder();
        String safeCsrfToken = HtmlEscaper.escape(csrfToken);

        card.append("<article class=\"active-request-card\">");
        card.append("<div class=\"active-request-card__summary\">");
        card.append("<div>");
        card.append("<span class=\"active-request-card__label\">Demande active</span>");
        card.append("<strong>#").append(request.getId()).append("</strong>");
        card.append("</div>");
        card.append("<div class=\"active-request-card__meta\">");
        card.append("<time>").append(createdAt(request)).append("</time>");
        card.append(statusBadge(request.getStatus()));
        card.append("</div>");
        card.append("</div>");

        card.append("<div class=\"active-request-card__route\">");
        card.append(detailRouteStep("pickup", "Point de départ", request.getPickupLocation()));
        card.append(detailRouteStep("destination", "Destination", request.getDestination()));
        card.append("</div>");

        card.append("<div class=\"active-request-card__seats\">");
        card.append("<i class=\"ph ph-users\" aria-hidden=\"true\"></i>");
        card.append("<span>").append(seatLabel(request.getRequestedSeats())).append("</span>");
        card.append("</div>");

        card.append("<div class=\"active-request-card__actions\">");
        card.append("<a class=\"button button--secondary\" href=\"")
                .append(contextPath)
                .append("/requests/detail?id=")
                .append(request.getId())
                .append("\">Voir le détail</a>");

        if (request.getStatus() == RequestStatus.PENDING) {
            card.append("<form class=\"inline-form\" method=\"post\" action=\"").append(contextPath).append("/requests/cancel\">");
            card.append("<input type=\"hidden\" name=\"id\" value=\"").append(request.getId()).append("\">");
            card.append("<input type=\"hidden\" name=\"").append(CsrfTokens.PARAMETER_NAME).append("\" value=\"").append(safeCsrfToken).append("\">");
            card.append("<button class=\"button button--danger\" type=\"submit\">Annuler</button>");
            card.append("</form>");
        }

        card.append("</div>");
        card.append("</article>");

        return card.toString();
    }

    public static String emptyActiveRequest(String contextPath) {
        return """
                <section class="request-empty-card">
                    <span class="request-empty-card__icon" aria-hidden="true">
                        <i class="ph ph-map-pin-line"></i>
                    </span>
                    <h2>Aucune demande active</h2>
                    <p>Créez une demande lorsque vous voulez chercher un trajet.</p>
                    <a class="button" href="%s/requests/new">
                        <i class="ph ph-plus" aria-hidden="true"></i>
                        <span>Créer une demande</span>
                    </a>
                </section>
                """.formatted(contextPath);
    }

    public static String activeTripCard(String contextPath, Trip trip) {
        RideRequest request = trip.getRideRequest();
        StringBuilder card = new StringBuilder();

        card.append("<article class=\"active-request-card active-request-card--trip\">");
        card.append("<div class=\"active-request-card__summary\">");
        card.append("<div>");
        card.append("<span class=\"active-request-card__label\">Trajet en cours</span>");
        card.append("<strong>#").append(trip.getId()).append("</strong>");
        card.append("</div>");
        card.append("<div class=\"active-request-card__meta\">");
        card.append("<time>").append(TripPageBuilder.createdAt(trip)).append("</time>");
        card.append(TripPageBuilder.statusBadge(trip.getStatus()));
        card.append("</div>");
        card.append("</div>");

        card.append("<p class=\"active-request-card__message\">Votre demande a été acceptée. Vous avez un trajet en cours.</p>");

        card.append("<div class=\"active-request-card__route\">");
        card.append(detailRouteStep("pickup", "Point de départ", request.getPickupLocation()));
        card.append(detailRouteStep("destination", "Destination", request.getDestination()));
        card.append("</div>");

        card.append("<div class=\"active-request-card__seats\">");
        card.append("<i class=\"ph ph-car\" aria-hidden=\"true\"></i>");
        card.append("<span>Conducteur : ").append(TripPageBuilder.userLabel(trip.getDriver())).append("</span>");
        card.append("</div>");

        card.append("<div class=\"active-request-card__actions\">");
        card.append("<a class=\"button\" href=\"")
                .append(contextPath)
                .append("/trips/detail?id=")
                .append(trip.getId())
                .append("\">Voir le trajet</a>");
        card.append("</div>");
        card.append("</article>");

        return card.toString();
    }

    public static String statusLabel(RequestStatus status) {
        if (status == RequestStatus.CANCELLED) {
            return "Annulée";
        }

        if (status == RequestStatus.ACCEPTED) {
            return "Acceptée";
        }

        return "En attente";
    }

    public static String createdAt(RideRequest request) {
        return DATE_FORMATTER.format(request.getCreatedAt());
    }

    public static String seatLabel(Integer seats) {
        if (seats == null || seats <= 1) {
            return "1 place demandée";
        }

        return seats + " places demandées";
    }

    public static String statusBadge(RequestStatus status) {
        String className = "badge--pending";

        if (status == RequestStatus.CANCELLED) {
            className = "badge--cancelled";
        } else if (status == RequestStatus.ACCEPTED) {
            className = "badge--accepted";
        }

        return "<span class=\"badge " + className + "\">" + statusLabel(status) + "</span>";
    }

    private static String routeLine(String type, String value) {
        return "<div class=\"request-ticket__route-line request-ticket__route-line--" + type + "\">"
                + "<i class=\"ph-fill ph-map-pin\" aria-hidden=\"true\"></i>"
                + "<span>" + HtmlEscaper.escape(value) + "</span>"
                + "</div>";
    }

    private static String detailRouteStep(String type, String label, String value) {
        return "<div class=\"active-request-card__route-step active-request-card__route-step--" + type + "\">"
                + "<i class=\"ph-fill ph-map-pin\" aria-hidden=\"true\"></i>"
                + "<span>"
                + "<span class=\"active-request-card__route-label\">" + label + "</span>"
                + "<strong>" + HtmlEscaper.escape(value) + "</strong>"
                + "</span>"
                + "</div>";
    }
}
