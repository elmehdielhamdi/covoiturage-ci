package fr.univ.covoiturage.web;

import fr.univ.covoiturage.model.Rating;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;

public final class RatingPageBuilder {
    private RatingPageBuilder() {
    }

    public static String detailSection(String contextPath, Trip trip, Rating rating, Long currentUserId) {
        String title = rating == null
                ? "Votre avis sur " + otherParticipantRole(trip, currentUserId)
                : "Votre avis sur " + participantRole(trip, rating.getRatedUser().getId());

        if (trip.getStatus() != TripStatus.COMPLETED) {
            return """
                    <section class="trip-rating-card">
                        <h2>%s</h2>
                        <p class="trip-rating-card__empty">La notation sera disponible après la fin du trajet.</p>
                    </section>
                    """.formatted(title);
        }

        if (rating != null) {
            StringBuilder section = new StringBuilder();
            section.append("<section class=\"trip-rating-card\">");
            section.append("<div class=\"trip-rating-card__header\">");
            section.append("<h2>").append(title).append("</h2>");
            section.append("<span class=\"trip-rating-score\">").append(rating.getScore()).append("/5</span>");
            section.append("</div>");
            section.append(stars(rating.getScore()));

            if (rating.getComment() != null && !rating.getComment().isBlank()) {
                section.append("<p class=\"trip-rating-card__comment\">").append(HtmlEscaper.escape(rating.getComment())).append("</p>");
            }

            section.append("</section>");
            return section.toString();
        }

        if (trip.getDriver().getId().equals(trip.getPassenger().getId())) {
            return """
                    <section class="trip-rating-card">
                        <h2>%s</h2>
                        <p class="trip-rating-card__empty">La notation n'est pas possible pour ce trajet.</p>
                    </section>
                    """.formatted(title);
        }

        return """
                <section class="trip-rating-card">
                    <h2>%s</h2>
                    <p class="trip-rating-card__empty">Vous n'avez pas encore donné d'avis pour ce trajet.</p>
                    <a class="button button--secondary" href="%s/ratings/new?tripId=%s">Noter le trajet</a>
                </section>
                """.formatted(title, contextPath, trip.getId());
    }

    private static String stars(Integer score) {
        int safeScore = score == null ? 0 : Math.max(0, Math.min(5, score));
        StringBuilder stars = new StringBuilder();
        stars.append("<div class=\"trip-rating-stars\" aria-label=\"").append(safeScore).append(" sur 5\">");

        for (int index = 1; index <= 5; index++) {
            String iconClass = index <= safeScore ? "ph-fill ph-star" : "ph ph-star";
            stars.append("<i class=\"").append(iconClass).append("\" aria-hidden=\"true\"></i>");
        }

        stars.append("</div>");
        return stars.toString();
    }

    private static String otherParticipantRole(Trip trip, Long currentUserId) {
        if (currentUserId != null && trip.getDriver().getId().equals(currentUserId)) {
            return "le passager";
        }

        if (currentUserId != null && trip.getPassenger().getId().equals(currentUserId)) {
            return "le conducteur";
        }

        return "le trajet";
    }

    private static String participantRole(Trip trip, Long userId) {
        if (userId != null && trip.getDriver().getId().equals(userId)) {
            return "le conducteur";
        }

        if (userId != null && trip.getPassenger().getId().equals(userId)) {
            return "le passager";
        }

        return "le trajet";
    }
}
