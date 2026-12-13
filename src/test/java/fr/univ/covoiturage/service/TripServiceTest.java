package fr.univ.covoiturage.service;

import static fr.univ.covoiturage.TestSupport.inject;
import static fr.univ.covoiturage.TestSupport.rideRequest;
import static fr.univ.covoiturage.TestSupport.trip;
import static fr.univ.covoiturage.TestSupport.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.univ.covoiturage.TestSupport.FakeTripRepository;
import fr.univ.covoiturage.TestSupport.FakeUserRepository;
import fr.univ.covoiturage.model.RequestStatus;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TripServiceTest {
    private UserAccount driver;
    private UserAccount passenger;
    private UserAccount outsider;
    private FakeTripRepository tripRepository;
    private TripService tripService;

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
        tripService = new TripService();
        inject(tripService, "userRepository", userRepository);
        inject(tripService, "tripRepository", tripRepository);
    }

    @Test
    void listsParticipantTrips() {
        Trip participantTrip = tripRepository.add(newTrip(10, TripStatus.IN_PROGRESS));
        tripRepository.add(newOutsideTrip(11, TripStatus.IN_PROGRESS));

        List<Trip> trips = tripService.findByParticipant(driver.getId());

        assertEquals(List.of(participantTrip), trips);
    }

    @Test
    void listsPassengerTripsOnly() {
        Trip passengerTrip = tripRepository.add(newTripWithDriverAndPassenger(10, driver, passenger, TripStatus.IN_PROGRESS));
        tripRepository.add(newTripWithDriverAndPassenger(11, passenger, outsider, TripStatus.IN_PROGRESS));

        List<Trip> trips = tripService.findByPassenger(passenger.getId());

        assertEquals(List.of(passengerTrip), trips);
    }

    @Test
    void listsDriverTripsOnly() {
        Trip driverTrip = tripRepository.add(newTripWithDriverAndPassenger(10, driver, passenger, TripStatus.IN_PROGRESS));
        tripRepository.add(newTripWithDriverAndPassenger(11, outsider, driver, TripStatus.IN_PROGRESS));

        List<Trip> trips = tripService.findByDriver(driver.getId());

        assertEquals(List.of(driverTrip), trips);
    }

    @Test
    void detailIsAccessibleToDriverAndPassenger() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.IN_PROGRESS));

        assertSame(trip, tripService.findByIdForParticipant(driver.getId(), trip.getId()));
        assertSame(trip, tripService.findByIdForParticipant(passenger.getId(), trip.getId()));
    }

    @Test
    void detailIsAccessibleOnlyInMatchingMode() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.IN_PROGRESS));

        assertSame(trip, tripService.findByIdForDriver(driver.getId(), trip.getId()));
        assertSame(trip, tripService.findByIdForPassenger(passenger.getId(), trip.getId()));
        assertThrows(TripException.class, () -> tripService.findByIdForDriver(passenger.getId(), trip.getId()));
        assertThrows(TripException.class, () -> tripService.findByIdForPassenger(driver.getId(), trip.getId()));
    }

    @Test
    void detailIsDeniedToOutsideUser() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.IN_PROGRESS));

        assertThrows(TripException.class, () ->
                tripService.findByIdForParticipant(outsider.getId(), trip.getId()));
    }

    @Test
    void completesInProgressTrip() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.IN_PROGRESS));

        tripService.complete(driver.getId(), trip.getId());

        assertEquals(TripStatus.COMPLETED, trip.getStatus());
    }

    @Test
    void passengerCannotCompleteTrip() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.IN_PROGRESS));

        assertThrows(TripException.class, () -> tripService.complete(passenger.getId(), trip.getId()));
        assertEquals(TripStatus.IN_PROGRESS, trip.getStatus());
    }

    @Test
    void cannotCompleteAlreadyCompletedTrip() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.COMPLETED));

        assertThrows(TripException.class, () -> tripService.complete(driver.getId(), trip.getId()));
    }

    @Test
    void cannotCompleteMissingTrip() {
        assertThrows(TripException.class, () -> tripService.complete(driver.getId(), 999L));
    }

    @Test
    void cannotCompleteOutsideUserTrip() {
        Trip trip = tripRepository.add(newTrip(10, TripStatus.IN_PROGRESS));

        assertThrows(TripException.class, () -> tripService.complete(outsider.getId(), trip.getId()));
    }

    private Trip newTrip(long id, TripStatus status) {
        return newTripWithPassenger(id, passenger, status);
    }

    private Trip newTripWithPassenger(long id, UserAccount tripPassenger, TripStatus status) {
        return newTripWithDriverAndPassenger(id, driver, tripPassenger, status);
    }

    private Trip newTripWithDriverAndPassenger(long id, UserAccount tripDriver, UserAccount tripPassenger, TripStatus status) {
        RideRequest request = rideRequest(id + 100, tripPassenger, RequestStatus.ACCEPTED);
        return trip(id, request, tripDriver, tripPassenger, status);
    }

    private Trip newOutsideTrip(long id, TripStatus status) {
        RideRequest request = rideRequest(id + 100, outsider, RequestStatus.ACCEPTED);
        return trip(id, request, outsider, outsider, status);
    }
}
