package fr.univ.covoiturage.service;

import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.repository.RatingRepository;
import fr.univ.covoiturage.repository.TripRepository;
import fr.univ.covoiturage.repository.UserRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

@Stateless
public class ProfileService {
    private static final int MIN_AVAILABLE_SEATS = 0;
    private static final int MAX_AVAILABLE_SEATS = 8;

    @EJB
    private UserRepository userRepository;

    @EJB
    private TripRepository tripRepository;

    @EJB
    private RatingRepository ratingRepository;

    public ProfileSummary findProfile(Long userId) {
        UserAccount user = findUser(userId);

        return new ProfileSummary(
                user,
                tripRepository.countCompletedByParticipant(user),
                ratingRepository.averageScoreForRatedUser(user),
                tripRepository.countByDriver(user),
                tripRepository.countByPassenger(user)
        );
    }

    public void updateAvailableSeats(Long userId, String rawAvailableSeats) {
        UserAccount user = findUser(userId);
        int availableSeats = parseAvailableSeats(rawAvailableSeats);

        user.setAvailableSeats(availableSeats);
    }

    private UserAccount findUser(Long userId) {
        if (userId == null) {
            throw new ProfileException("Utilisateur introuvable.");
        }

        UserAccount user = userRepository.findById(userId);

        if (user == null) {
            throw new ProfileException("Utilisateur introuvable.");
        }

        return user;
    }

    private int parseAvailableSeats(String rawAvailableSeats) {
        if (rawAvailableSeats == null || rawAvailableSeats.isBlank()) {
            throw new ProfileException("Le nombre de places est obligatoire.");
        }

        try {
            int availableSeats = Integer.parseInt(rawAvailableSeats);

            if (availableSeats < MIN_AVAILABLE_SEATS || availableSeats > MAX_AVAILABLE_SEATS) {
                throw new ProfileException("Le nombre de places doit être compris entre 0 et 8.");
            }

            return availableSeats;
        } catch (NumberFormatException exception) {
            throw new ProfileException("Le nombre de places n'est pas valide.");
        }
    }
}
