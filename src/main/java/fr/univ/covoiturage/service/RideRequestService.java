package fr.univ.covoiturage.service;

import fr.univ.covoiturage.model.RequestStatus;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.repository.RideRequestRepository;
import fr.univ.covoiturage.repository.TripRepository;
import fr.univ.covoiturage.repository.UserRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class RideRequestService {
    private static final int MAX_TEXT_LENGTH = 255;
    private static final int MIN_REQUESTED_SEATS = 1;
    private static final int MAX_REQUESTED_SEATS = 8;

    @EJB
    private RideRequestRepository rideRequestRepository;

    @EJB
    private TripRepository tripRepository;

    @EJB
    private UserRepository userRepository;

    public RideRequest create(
            Long passengerId,
            String pickupLocation,
            String destination,
            String requestedSeats
    ) {
        return create(
                passengerId,
                pickupLocation,
                destination,
                requestedSeats,
                null,
                null,
                null,
                null
        );
    }

    public RideRequest create(
            Long passengerId,
            String pickupLocation,
            String destination,
            String requestedSeats,
            String pickupLatitude,
            String pickupLongitude,
            String destinationLatitude,
            String destinationLongitude
    ) {
        UserAccount passenger = findPassengerForUpdate(passengerId);

        if (rideRequestRepository.findActiveByPassenger(passenger) != null) {
            throw new RideRequestException("Vous avez déjà une demande active.");
        }

        if (tripRepository.existsActiveByPassenger(passenger)) {
            throw new RideRequestException("Vous avez déjà un trajet en cours.");
        }

        CoordinatePair pickupCoordinates = parseCoordinates(
                pickupLatitude,
                pickupLongitude,
                "du point de départ"
        );
        CoordinatePair destinationCoordinates = parseCoordinates(
                destinationLatitude,
                destinationLongitude,
                "de la destination"
        );

        RideRequest rideRequest = new RideRequest();
        rideRequest.setPassenger(passenger);
        rideRequest.setPickupLocation(requiredText(
                pickupLocation,
                "Le point de départ est obligatoire.",
                "Le point de départ ne doit pas dépasser 255 caractères."
        ));
        rideRequest.setPickupLatitude(pickupCoordinates.latitude());
        rideRequest.setPickupLongitude(pickupCoordinates.longitude());
        rideRequest.setDestination(requiredText(
                destination,
                "La destination est obligatoire.",
                "La destination ne doit pas dépasser 255 caractères."
        ));
        rideRequest.setDestinationLatitude(destinationCoordinates.latitude());
        rideRequest.setDestinationLongitude(destinationCoordinates.longitude());
        rideRequest.setRequestedSeats(parseRequestedSeats(requestedSeats));
        rideRequest.setCreatedAt(LocalDateTime.now());
        rideRequest.setStatus(RequestStatus.PENDING);

        rideRequestRepository.save(rideRequest);
        return rideRequest;
    }

    public List<RideRequest> findByPassenger(Long passengerId) {
        UserAccount passenger = findPassenger(passengerId);
        return rideRequestRepository.findByPassenger(passenger);
    }

    public RideRequest findActiveByPassenger(Long passengerId) {
        UserAccount passenger = findPassenger(passengerId);
        return rideRequestRepository.findActiveByPassenger(passenger);
    }

    public RideRequest findByIdForPassenger(Long passengerId, Long requestId) {
        UserAccount passenger = findPassenger(passengerId);
        RideRequest rideRequest = rideRequestRepository.findByIdAndPassenger(requiredId(requestId), passenger);

        if (rideRequest == null) {
            throw new RideRequestException("Demande introuvable.");
        }

        return rideRequest;
    }

    public void cancel(Long passengerId, Long requestId) {
        RideRequest rideRequest = findByIdForPassengerForUpdate(passengerId, requestId);

        if (rideRequest.getStatus() != RequestStatus.PENDING) {
            throw new RideRequestException("Cette demande ne peut plus être annulée.");
        }

        rideRequest.setStatus(RequestStatus.CANCELLED);
    }

    private RideRequest findByIdForPassengerForUpdate(Long passengerId, Long requestId) {
        UserAccount passenger = findPassenger(passengerId);
        RideRequest rideRequest = rideRequestRepository.findByIdAndPassengerForUpdate(requiredId(requestId), passenger);

        if (rideRequest == null) {
            throw new RideRequestException("Demande introuvable.");
        }

        return rideRequest;
    }

    private UserAccount findPassenger(Long passengerId) {
        UserAccount passenger = userRepository.findById(requiredId(passengerId));

        if (passenger == null) {
            throw new RideRequestException("Utilisateur connecté introuvable.");
        }

        return passenger;
    }

    private UserAccount findPassengerForUpdate(Long passengerId) {
        UserAccount passenger = userRepository.findByIdForUpdate(requiredId(passengerId));

        if (passenger == null) {
            throw new RideRequestException("Utilisateur connecté introuvable.");
        }

        return passenger;
    }

    private Long requiredId(Long id) {
        if (id == null) {
            throw new RideRequestException("Identifiant invalide.");
        }

        return id;
    }

    private String required(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new RideRequestException(message);
        }

        return value.trim();
    }

    private String requiredText(String value, String requiredMessage, String lengthMessage) {
        String text = required(value, requiredMessage);

        if (text.length() > MAX_TEXT_LENGTH) {
            throw new RideRequestException(lengthMessage);
        }

        return text;
    }

    private Integer parseRequestedSeats(String value) {
        if (value == null || value.isBlank()) {
            throw new RideRequestException("Le nombre de places est obligatoire.");
        }

        try {
            int requestedSeats = Integer.parseInt(value.trim());

            if (requestedSeats < MIN_REQUESTED_SEATS || requestedSeats > MAX_REQUESTED_SEATS) {
                throw new RideRequestException("Le nombre de places doit être compris entre 1 et 8.");
            }

            return requestedSeats;
        } catch (NumberFormatException exception) {
            throw new RideRequestException("Le nombre de places n'est pas valide.");
        }
    }

    private CoordinatePair parseCoordinates(String latitudeValue, String longitudeValue, String label) {
        boolean missingLatitude = latitudeValue == null || latitudeValue.isBlank();
        boolean missingLongitude = longitudeValue == null || longitudeValue.isBlank();

        if (missingLatitude && missingLongitude) {
            return new CoordinatePair(null, null);
        }

        if (missingLatitude || missingLongitude) {
            throw new RideRequestException("Les coordonnées " + label + " sont incomplètes.");
        }

        try {
            double latitude = Double.parseDouble(latitudeValue.trim());
            double longitude = Double.parseDouble(longitudeValue.trim());

            if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
                throw new RideRequestException("Les coordonnées " + label + " ne sont pas valides.");
            }

            return new CoordinatePair(latitude, longitude);
        } catch (NumberFormatException exception) {
            throw new RideRequestException("Les coordonnées " + label + " ne sont pas valides.");
        }
    }

    private record CoordinatePair(Double latitude, Double longitude) {
    }
}
