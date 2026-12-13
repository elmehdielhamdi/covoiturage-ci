package fr.univ.covoiturage.service;

import fr.univ.covoiturage.model.RequestRefusal;
import fr.univ.covoiturage.model.RequestStatus;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.repository.RequestRefusalRepository;
import fr.univ.covoiturage.repository.RideRequestRepository;
import fr.univ.covoiturage.repository.TripRepository;
import fr.univ.covoiturage.repository.UserRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class DriverRequestService {
    @EJB
    private UserRepository userRepository;

    @EJB
    private RideRequestRepository rideRequestRepository;

    @EJB
    private RequestRefusalRepository requestRefusalRepository;

    @EJB
    private TripRepository tripRepository;

    public List<RideRequest> findAvailableRequests(Long driverId) {
        UserAccount driver = findDriver(driverId);
        return rideRequestRepository.findAvailableForDriver(driver);
    }

    public void refuse(Long driverId, Long requestId) {
        UserAccount driver = findDriver(driverId);
        RideRequest rideRequest = findRequestForUpdate(requestId);
        validateDriverCanHandle(driver, rideRequest);

        if (requestRefusalRepository.existsByRideRequestAndDriver(rideRequest, driver)) {
            throw new RideRequestException("Vous avez déjà refusé cette demande.");
        }

        RequestRefusal refusal = new RequestRefusal();
        refusal.setRideRequest(rideRequest);
        refusal.setDriver(driver);
        refusal.setCreatedAt(LocalDateTime.now());
        requestRefusalRepository.save(refusal);
    }

    public Trip accept(Long driverId, Long requestId) {
        UserAccount driver = findDriverForUpdate(driverId);
        RideRequest rideRequest = findRequestForUpdate(requestId);
        validateDriverCanHandle(driver, rideRequest);

        if (tripRepository.existsByRideRequest(rideRequest)) {
            throw new RideRequestException("Cette demande n'est plus disponible.");
        }

        if (tripRepository.existsActiveByDriver(driver)) {
            throw new RideRequestException("Vous avez déjà un trajet en cours.");
        }

        if (hasInsufficientSeats(driver, rideRequest)) {
            throw new RideRequestException("Cette demande nécessite plus de places que vous n'en proposez.");
        }

        rideRequest.setStatus(RequestStatus.ACCEPTED);

        Trip trip = new Trip();
        trip.setRideRequest(rideRequest);
        trip.setDriver(driver);
        trip.setPassenger(rideRequest.getPassenger());
        trip.setStatus(TripStatus.IN_PROGRESS);
        trip.setCreatedAt(LocalDateTime.now());
        tripRepository.save(trip);
        return trip;
    }

    private UserAccount findDriver(Long driverId) {
        UserAccount driver = userRepository.findById(requiredId(driverId));

        if (driver == null) {
            throw new RideRequestException("Utilisateur connecté introuvable.");
        }

        return driver;
    }

    private UserAccount findDriverForUpdate(Long driverId) {
        UserAccount driver = userRepository.findByIdForUpdate(requiredId(driverId));

        if (driver == null) {
            throw new RideRequestException("Utilisateur connecté introuvable.");
        }

        return driver;
    }

    private RideRequest findRequestForUpdate(Long requestId) {
        RideRequest rideRequest = rideRequestRepository.findByIdForUpdate(requiredId(requestId));

        if (rideRequest == null) {
            throw new RideRequestException("Demande introuvable.");
        }

        return rideRequest;
    }

    private void validateDriverCanHandle(UserAccount driver, RideRequest rideRequest) {
        if (rideRequest.getPassenger().getId().equals(driver.getId())) {
            throw new RideRequestException("Vous ne pouvez pas traiter votre propre demande.");
        }

        if (rideRequest.getStatus() != RequestStatus.PENDING) {
            throw new RideRequestException("Cette demande n'est plus disponible.");
        }
    }

    private boolean hasInsufficientSeats(UserAccount driver, RideRequest rideRequest) {
        Integer availableSeats = driver.getAvailableSeats();
        Integer requestedSeats = rideRequest.getRequestedSeats();

        return availableSeats == null || requestedSeats == null || requestedSeats > availableSeats;
    }

    private Long requiredId(Long id) {
        if (id == null) {
            throw new RideRequestException("Identifiant invalide.");
        }

        return id;
    }
}
