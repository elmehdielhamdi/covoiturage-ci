package fr.univ.covoiturage.service;

import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.repository.TripRepository;
import fr.univ.covoiturage.repository.UserRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.util.List;

@Stateless
public class TripService {
    @EJB
    private UserRepository userRepository;

    @EJB
    private TripRepository tripRepository;

    public List<Trip> findByParticipant(Long userId) {
        UserAccount participant = findParticipant(userId);
        return tripRepository.findByParticipant(participant);
    }

    public List<Trip> findByPassenger(Long userId) {
        UserAccount passenger = findParticipant(userId);
        return tripRepository.findByPassenger(passenger);
    }

    public List<Trip> findByDriver(Long userId) {
        UserAccount driver = findParticipant(userId);
        return tripRepository.findByDriver(driver);
    }

    public Trip findActiveByPassenger(Long userId) {
        UserAccount passenger = findParticipant(userId);
        return tripRepository.findActiveByPassenger(passenger);
    }

    public Trip findByIdForParticipant(Long userId, Long tripId) {
        UserAccount participant = findParticipant(userId);
        Trip trip = tripRepository.findByIdAndParticipant(requiredId(tripId), participant);

        if (trip == null) {
            throw new TripException("Trajet introuvable.");
        }

        return trip;
    }

    public Trip findByIdForPassenger(Long userId, Long tripId) {
        UserAccount passenger = findParticipant(userId);
        Trip trip = tripRepository.findByIdAndPassenger(requiredId(tripId), passenger);

        if (trip == null) {
            throw new TripException("Trajet introuvable.");
        }

        return trip;
    }

    public Trip findByIdForDriver(Long userId, Long tripId) {
        UserAccount driver = findParticipant(userId);
        Trip trip = tripRepository.findByIdAndDriver(requiredId(tripId), driver);

        if (trip == null) {
            throw new TripException("Trajet introuvable.");
        }

        return trip;
    }

    public void complete(Long driverId, Long tripId) {
        UserAccount driver = findParticipant(driverId);
        Trip trip = tripRepository.findByIdAndDriverForUpdate(requiredId(tripId), driver);

        if (trip == null) {
            throw new TripException("Trajet introuvable.");
        }

        if (trip.getStatus() != TripStatus.IN_PROGRESS) {
            throw new TripException("Ce trajet est déjà terminé.");
        }

        trip.setStatus(TripStatus.COMPLETED);
    }

    private UserAccount findParticipant(Long userId) {
        UserAccount participant = userRepository.findById(requiredId(userId));

        if (participant == null) {
            throw new TripException("Utilisateur connecté introuvable.");
        }

        return participant;
    }

    private Long requiredId(Long id) {
        if (id == null) {
            throw new TripException("Identifiant invalide.");
        }

        return id;
    }
}
