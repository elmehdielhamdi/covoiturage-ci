package fr.univ.covoiturage.service;

import static fr.univ.covoiturage.TestSupport.inject;
import static fr.univ.covoiturage.TestSupport.refusal;
import static fr.univ.covoiturage.TestSupport.rideRequest;
import static fr.univ.covoiturage.TestSupport.trip;
import static fr.univ.covoiturage.TestSupport.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.univ.covoiturage.TestSupport.FakeRequestRefusalRepository;
import fr.univ.covoiturage.TestSupport.FakeRideRequestRepository;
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

class DriverRequestServiceTest {
    private UserAccount driver;
    private UserAccount passenger;
    private UserAccount otherPassenger;
    private FakeRideRequestRepository rideRequestRepository;
    private FakeRequestRefusalRepository requestRefusalRepository;
    private FakeTripRepository tripRepository;
    private DriverRequestService driverRequestService;

    @BeforeEach
    void setUp() {
        driver = user(1, "Alice", "Driver", "alice@example.com");
        driver.setAvailableSeats(2);
        passenger = user(2, "Bob", "Passenger", "bob@example.com");
        otherPassenger = user(3, "Carol", "Passenger", "carol@example.com");

        FakeUserRepository userRepository = new FakeUserRepository();
        userRepository.add(driver);
        userRepository.add(passenger);
        userRepository.add(otherPassenger);

        requestRefusalRepository = new FakeRequestRefusalRepository();
        rideRequestRepository = new FakeRideRequestRepository(requestRefusalRepository);
        tripRepository = new FakeTripRepository();
        driverRequestService = new DriverRequestService();
        inject(driverRequestService, "userRepository", userRepository);
        inject(driverRequestService, "rideRequestRepository", rideRequestRepository);
        inject(driverRequestService, "requestRefusalRepository", requestRefusalRepository);
        inject(driverRequestService, "tripRepository", tripRepository);
    }

    @Test
    void listsAvailableRequestsAndExcludesOwnAcceptedAndRefusedRequests() {
        RideRequest available = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.PENDING));
        rideRequestRepository.add(rideRequest(11, driver, RequestStatus.PENDING));
        rideRequestRepository.add(rideRequest(12, passenger, RequestStatus.ACCEPTED));
        RideRequest refused = rideRequestRepository.add(rideRequest(13, otherPassenger, RequestStatus.PENDING));
        rideRequestRepository.add(rideRequest(14, otherPassenger, RequestStatus.PENDING, 3));
        requestRefusalRepository.add(refusal(20, refused, driver));

        List<RideRequest> availableRequests = driverRequestService.findAvailableRequests(driver.getId());

        assertEquals(List.of(available), availableRequests);
    }

    @Test
    void refusesPendingRequest() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.PENDING));

        driverRequestService.refuse(driver.getId(), request.getId());

        assertEquals(1, requestRefusalRepository.all().size());
        assertSame(request, requestRefusalRepository.all().get(0).getRideRequest());
        assertSame(driver, requestRefusalRepository.all().get(0).getDriver());
    }

    @Test
    void rejectsDuplicateRefusal() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.PENDING));
        requestRefusalRepository.add(refusal(20, request, driver));

        assertThrows(RideRequestException.class, () ->
                driverRequestService.refuse(driver.getId(), request.getId()));
    }

    @Test
    void acceptsPendingRequestAndCreatesTrip() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.PENDING));

        Trip trip = driverRequestService.accept(driver.getId(), request.getId());

        assertEquals(RequestStatus.ACCEPTED, request.getStatus());
        assertEquals(TripStatus.IN_PROGRESS, trip.getStatus());
        assertSame(request, trip.getRideRequest());
        assertSame(driver, trip.getDriver());
        assertSame(passenger, trip.getPassenger());
        assertEquals(List.of(trip), tripRepository.all());
    }

    @Test
    void cannotAcceptRequestWithTooManyRequestedSeats() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.PENDING, 3));

        assertThrows(RideRequestException.class, () ->
                driverRequestService.accept(driver.getId(), request.getId()));
    }

    @Test
    void cannotAcceptWhenDriverAlreadyHasActiveTrip() {
        RideRequest existingRequest = rideRequestRepository.add(rideRequest(10, otherPassenger, RequestStatus.ACCEPTED));
        tripRepository.add(trip(30, existingRequest, driver, otherPassenger, TripStatus.IN_PROGRESS));
        RideRequest request = rideRequestRepository.add(rideRequest(11, passenger, RequestStatus.PENDING));

        assertThrows(RideRequestException.class, () ->
                driverRequestService.accept(driver.getId(), request.getId()));
    }

    @Test
    void canAcceptWhenDriverOnlyHasCompletedTrip() {
        RideRequest completedRequest = rideRequestRepository.add(rideRequest(10, otherPassenger, RequestStatus.ACCEPTED));
        tripRepository.add(trip(30, completedRequest, driver, otherPassenger, TripStatus.COMPLETED));
        RideRequest request = rideRequestRepository.add(rideRequest(11, passenger, RequestStatus.PENDING));

        Trip trip = driverRequestService.accept(driver.getId(), request.getId());

        assertSame(request, trip.getRideRequest());
        assertEquals(TripStatus.IN_PROGRESS, trip.getStatus());
    }

    @Test
    void cannotAcceptOwnRequest() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, driver, RequestStatus.PENDING));

        assertThrows(RideRequestException.class, () ->
                driverRequestService.accept(driver.getId(), request.getId()));
    }

    @Test
    void cannotHandleCancelledRequest() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.CANCELLED));

        assertThrows(RideRequestException.class, () ->
                driverRequestService.accept(driver.getId(), request.getId()));
        assertThrows(RideRequestException.class, () ->
                driverRequestService.refuse(driver.getId(), request.getId()));
    }

    @Test
    void cannotHandleAcceptedRequest() {
        RideRequest request = rideRequestRepository.add(rideRequest(10, passenger, RequestStatus.ACCEPTED));

        assertThrows(RideRequestException.class, () ->
                driverRequestService.accept(driver.getId(), request.getId()));
        assertThrows(RideRequestException.class, () ->
                driverRequestService.refuse(driver.getId(), request.getId()));
    }
}
