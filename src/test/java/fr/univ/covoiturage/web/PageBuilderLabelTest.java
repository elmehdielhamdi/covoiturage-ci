package fr.univ.covoiturage.web;

import static fr.univ.covoiturage.TestSupport.rating;
import static fr.univ.covoiturage.TestSupport.rideRequest;
import static fr.univ.covoiturage.TestSupport.trip;
import static fr.univ.covoiturage.TestSupport.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.univ.covoiturage.model.Rating;
import fr.univ.covoiturage.model.RequestStatus;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import org.junit.jupiter.api.Test;

class PageBuilderLabelTest {
    @Test
    void rideRequestStatusLabelsAreDisplayedInFrench() {
        assertEquals("En attente", RideRequestPageBuilder.statusLabel(RequestStatus.PENDING));
        assertEquals("Annulée", RideRequestPageBuilder.statusLabel(RequestStatus.CANCELLED));
        assertEquals("Acceptée", RideRequestPageBuilder.statusLabel(RequestStatus.ACCEPTED));
    }

    @Test
    void rideRequestSeatLabelsAreDisplayedInFrench() {
        assertEquals("1 place demandée", RideRequestPageBuilder.seatLabel(1));
        assertEquals("2 places demandées", RideRequestPageBuilder.seatLabel(2));
    }

    @Test
    void tripStatusLabelsAreDisplayedInFrench() {
        assertEquals("En cours", TripPageBuilder.statusLabel(TripStatus.IN_PROGRESS));
        assertEquals("Terminé", TripPageBuilder.statusLabel(TripStatus.COMPLETED));
    }

    @Test
    void emptyStateEscapesTextAndRendersOptionalAction() {
        String html = PageStateBuilder.emptyState("ph-car", "<Titre>", "Corps & suite", "/trips?q=<x>", "Voir");

        assertTrue(html.contains("&lt;Titre&gt;"));
        assertTrue(html.contains("Corps &amp; suite"));
        assertTrue(html.contains("/trips?q=&lt;x&gt;"));
        assertTrue(html.contains("Voir"));
    }

    @Test
    void ratingDetailSectionDisplaysStarsWhenRatingExists() {
        UserAccount driver = user(1, "Alice", "Driver", "alice@example.com");
        UserAccount passenger = user(2, "Bob", "Passenger", "bob@example.com");
        RideRequest request = rideRequest(10, passenger, RequestStatus.ACCEPTED);
        Trip trip = trip(20, request, driver, passenger, TripStatus.COMPLETED);
        Rating rating = rating(30, trip, passenger, driver, 4);

        String html = RatingPageBuilder.detailSection("/application", trip, rating, passenger.getId());

        assertTrue(html.contains("Votre avis sur le conducteur"));
        assertTrue(html.contains("4/5"));
        assertTrue(html.contains("ph-fill ph-star"));
    }

    @Test
    void ratingDetailSectionDisplaysButtonWhenRatingIsMissing() {
        UserAccount driver = user(1, "Alice", "Driver", "alice@example.com");
        UserAccount passenger = user(2, "Bob", "Passenger", "bob@example.com");
        RideRequest request = rideRequest(10, passenger, RequestStatus.ACCEPTED);
        Trip trip = trip(20, request, driver, passenger, TripStatus.COMPLETED);

        String html = RatingPageBuilder.detailSection("/application", trip, null, passenger.getId());

        assertTrue(html.contains("Votre avis sur le conducteur"));
        assertTrue(html.contains("Noter le trajet"));
        assertTrue(html.contains("/application/ratings/new?tripId=20"));
    }
}
