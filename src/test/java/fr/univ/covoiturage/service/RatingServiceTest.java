package fr.univ.covoiturage.service;

import static fr.univ.covoiturage.TestSupport.inject;
import static fr.univ.covoiturage.TestSupport.rating;
import static fr.univ.covoiturage.TestSupport.rideRequest;
import static fr.univ.covoiturage.TestSupport.trip;
import static fr.univ.covoiturage.TestSupport.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.univ.covoiturage.TestSupport.FakeRatingRepository;
import fr.univ.covoiturage.TestSupport.FakeTripRepository;
import fr.univ.covoiturage.TestSupport.FakeUserRepository;
import fr.univ.covoiturage.model.Rating;
import fr.univ.covoiturage.model.RequestStatus;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RatingServiceTest {
    private UserAccount driver;
    private UserAccount passenger;
    private UserAccount outsider;
    private FakeTripRepository tripRepository;
    private FakeRatingRepository ratingRepository;
    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        driver = user(1, "Alice", "Driver", "alice@example.com");
        passenger = user(2, "Bob", "Passenger", "bob@example.com");
        outsider = user(3, "Carol", "Outside", "carol@example.com");

        FakeUserRepository userRepository = new FakeUserRepository();
        userRepository.add(driver);
        userRepository.add(passenger);
        userRepository.add(outsider);

        tripRepository = new FakeTripRepository();
        ratingRepository = new FakeRatingRepository();
        ratingService = new RatingService();
        inject(ratingService, "userRepository", userRepository);
        inject(ratingService, "tripRepository", tripRepository);
        inject(ratingService, "ratingRepository", ratingRepository);
    }

    @Test
    void createsRatingAfterCompletedTripAndLinksParticipants() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.COMPLETED));

        Rating rating = ratingService.create(driver.getId(), trip.getId(), "5", "Good trip");

        assertSame(trip, rating.getTrip());
        assertSame(driver, rating.getRater());
        assertSame(passenger, rating.getRatedUser());
        assertEquals(5, rating.getScore());
        assertEquals("Good trip", rating.getComment());
        assertEquals(1, ratingRepository.all().size());
    }

    @Test
    void formDataForNewRatingReturnsTripRaterAndRatedUser() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.COMPLETED));

        RatingService.RatingFormData formData = ratingService.formDataForNewRating(driver.getId(), trip.getId());

        assertSame(trip, formData.trip());
        assertSame(driver, formData.rater());
        assertSame(passenger, formData.ratedUser());
    }

    @Test
    void rejectsRatingBeforeCompletedTrip() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.IN_PROGRESS));

        assertThrows(RatingException.class, () ->
                ratingService.create(driver.getId(), trip.getId(), "5", null));
    }

    @Test
    void rejectsEmptyScore() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.COMPLETED));

        assertThrows(RatingException.class, () ->
                ratingService.create(driver.getId(), trip.getId(), "", null));
    }

    @Test
    void rejectsOutOfRangeScore() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.COMPLETED));

        assertThrows(RatingException.class, () ->
                ratingService.create(driver.getId(), trip.getId(), "6", null));
    }

    @Test
    void acceptsOptionalBlankComment() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.COMPLETED));

        Rating rating = ratingService.create(driver.getId(), trip.getId(), "4", " ");

        assertNull(rating.getComment());
    }

    @Test
    void rejectsTooLongComment() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.COMPLETED));

        assertThrows(RatingException.class, () ->
                ratingService.create(driver.getId(), trip.getId(), "4", "x".repeat(1001)));
    }

    @Test
    void rejectsDuplicateRating() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.COMPLETED));
        ratingRepository.add(rating(20, trip, driver, passenger, 4));

        assertThrows(RatingException.class, () ->
                ratingService.create(driver.getId(), trip.getId(), "5", null));
    }

    @Test
    void rejectsOutsideUser() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.COMPLETED));

        assertThrows(RatingException.class, () ->
                ratingService.create(outsider.getId(), trip.getId(), "5", null));
    }

    @Test
    void rejectsSelfRating() {
        RideRequest request = rideRequest(110, driver, RequestStatus.ACCEPTED);
        Trip trip = tripRepository.add(trip(10, request, driver, driver, TripStatus.COMPLETED));

        assertThrows(RatingException.class, () ->
                ratingService.create(driver.getId(), trip.getId(), "5", null));
    }

    private Trip newTrip(long id, TripStatus status) {
        RideRequest request = rideRequest(id + 100, passenger, RequestStatus.ACCEPTED);
        return trip(id, request, driver, passenger, status);
    }
}
