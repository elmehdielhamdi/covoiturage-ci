package fr.univ.covoiturage.service;

import static fr.univ.covoiturage.TestSupport.inject;
import static fr.univ.covoiturage.TestSupport.rideRequest;
import static fr.univ.covoiturage.TestSupport.trip;
import static fr.univ.covoiturage.TestSupport.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.univ.covoiturage.TestSupport.FakeRideRequestRepository;
import fr.univ.covoiturage.TestSupport.FakeTripRepository;
import fr.univ.covoiturage.TestSupport.FakeUserRepository;
import fr.univ.covoiturage.model.RequestStatus;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RideRequestServiceTest {
    private UserAccount passenger;
    private UserAccount otherPassenger;
    private FakeRideRequestRepository rideRequestRepository;
    private FakeTripRepository tripRepository;
    private RideRequestService rideRequestService;

    @BeforeEach
    void setUp() {
        passenger = user(1, "Alice", "Passenger", "alice@example.com");
        otherPassenger = user(2, "Bob", "Passenger", "bob@example.com");

        FakeUserRepository userRepository = new FakeUserRepository();
        userRepository.add(passenger);
        userRepository.add(otherPassenger);

        rideRequestRepository = new FakeRideRequestRepository();
        tripRepository = new FakeTripRepository();
        rideRequestService = new RideRequestService();
        inject(rideRequestService, "userRepository", userRepository);
        inject(rideRequestService, "rideRequestRepository", rideRequestRepository);
        inject(rideRequestService, "tripRepository", tripRepository);
    }

    @Test
    void createsValidRequestWithPendingStatusAndPassenger() {
        RideRequest request = rideRequestService.create(1L, "Campus", "Station", "2");

        assertNotNull(request.getId());
        assertSame(passenger, request.getPassenger());
        assertEquals("Campus", request.getPickupLocation());
        assertEquals("Station", request.getDestination());
        assertEquals(2, request.getRequestedSeats());
        assertNull(request.getPickupLatitude());
        assertNull(request.getPickupLongitude());
        assertNull(request.getDestinationLatitude());
        assertNull(request.getDestinationLongitude());
        assertNotNull(request.getCreatedAt());
        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertEquals(1, rideRequestRepository.all().size());
    }

    @Test
    void createsValidRequestWithCoordinates() {
        RideRequest request = rideRequestService.create(
                1L,
                "Campus",
                "Station",
                "2",
                "48.8501",
                "2.3101",
                "48.8523",
                "2.3303"
        );

        assertEquals(48.8501, request.getPickupLatitude());
        assertEquals(2.3101, request.getPickupLongitude());
        assertEquals(48.8523, request.getDestinationLatitude());
        assertEquals(2.3303, request.getDestinationLongitude());
    }

    @Test
    void rejectsRequiredPickupLocation() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(1L, " ", "Station", "1"));
    }

    @Test
    void rejectsRequiredDestination() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(1L, "Campus", "", "1"));
    }

    @Test
    void rejectsTooLongField() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(1L, "x".repeat(256), "Station", "1"));
    }

    @Test
    void rejectsMissingRequestedSeats() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(1L, "Campus", "Station", " "));
    }

    @Test
    void rejectsInvalidRequestedSeats() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(1L, "Campus", "Station", "abc"));
    }

    @Test
    void rejectsRequestedSeatsBelowMinimum() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(1L, "Campus", "Station", "0"));
    }

    @Test
    void rejectsRequestedSeatsAboveMaximum() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(1L, "Campus", "Station", "9"));
    }

    @Test
    void rejectsPickupLatitudeWithoutLongitude() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(
                        1L,
                        "Campus",
                        "Station",
                        "1",
                        "48.8501",
                        "",
                        null,
                        null
                ));
    }

    @Test
    void rejectsDestinationLongitudeWithoutLatitude() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(
                        1L,
                        "Campus",
                        "Station",
                        "1",
                        null,
                        null,
                        "",
                        "2.3303"
                ));
    }

    @Test
    void rejectsInvalidCoordinates() {
        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(
                        1L,
                        "Campus",
                        "Station",
                        "1",
                        "95",
                        "2.3101",
                        null,
                        null
                ));
    }

    @Test
    void rejectsCreateWhenPassengerHasPendingRequest() {
        rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.PENDING));

        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(1L, "Campus", "Station", "1"));
    }

    @Test
    void rejectsCreateWhenPassengerHasInProgressTrip() {
        RideRequest acceptedRequest = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.ACCEPTED));
        tripRepository.add(trip(20, acceptedRequest, otherPassenger, passenger, TripStatus.IN_PROGRESS));

        assertThrows(RideRequestException.class, () ->
                rideRequestService.create(1L, "Campus", "Station", "1"));
    }

    @Test
    void allowsCreateAfterCompletedTrip() {
        RideRequest acceptedRequest = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.ACCEPTED));
        tripRepository.add(trip(20, acceptedRequest, otherPassenger, passenger, TripStatus.COMPLETED));

        RideRequest request = rideRequestService.create(1L, "Campus", "Station", "1");

        assertNotNull(request.getId());
        assertEquals(RequestStatus.PENDING, request.getStatus());
    }

    @Test
    void allowsCreateAfterCancelledRequest() {
        rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.CANCELLED));

        RideRequest request = rideRequestService.create(1L, "Campus", "Station", "1");

        assertNotNull(request.getId());
        assertEquals(RequestStatus.PENDING, request.getStatus());
    }

    @Test
    void cancelsPendingRequest() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.PENDING));

        rideRequestService.cancel(1L, request.getId());

        assertEquals(RequestStatus.CANCELLED, request.getStatus());
    }

    @Test
    void cannotCancelCancelledRequest() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.CANCELLED));

        assertThrows(RideRequestException.class, () -> rideRequestService.cancel(1L, request.getId()));
    }

    @Test
    void cannotCancelAcceptedRequest() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.ACCEPTED));

        assertThrows(RideRequestException.class, () -> rideRequestService.cancel(1L, request.getId()));
    }

    @Test
    void cannotCancelMissingRequest() {
        assertThrows(RideRequestException.class, () -> rideRequestService.cancel(1L, 999L));
    }

    @Test
    void cannotCancelAnotherPassengerRequest() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, otherPassenger, RequestStatus.PENDING));

        assertThrows(RideRequestException.class, () -> rideRequestService.cancel(1L, request.getId()));
    }
}
