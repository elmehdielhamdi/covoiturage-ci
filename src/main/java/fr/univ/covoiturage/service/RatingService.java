package fr.univ.covoiturage.service;

import fr.univ.covoiturage.model.Rating;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.repository.RatingRepository;
import fr.univ.covoiturage.repository.TripRepository;
import fr.univ.covoiturage.repository.UserRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.time.LocalDateTime;

@Stateless
public class RatingService {
    private static final int MIN_SCORE = 1;
    private static final int MAX_SCORE = 5;
    private static final int MAX_COMMENT_LENGTH = 1000;

    @EJB
    private UserRepository userRepository;

    @EJB
    private TripRepository tripRepository;

    @EJB
    private RatingRepository ratingRepository;

    public Rating findGivenRating(Long raterId, Long tripId) {
        UserAccount rater = findUser(raterId);
        Trip trip = findTripForParticipant(rater, requiredId(tripId));
        return ratingRepository.findByTripAndRater(trip, rater);
    }

    public UserAccount findRatedUserForNewRating(Long raterId, Long tripId) {
        return formDataForNewRating(raterId, tripId).ratedUser();
    }

    public RatingFormData formDataForNewRating(Long raterId, Long tripId) {
        UserAccount rater = findUser(raterId);
        Trip trip = findTripForParticipant(rater, requiredId(tripId));
        validateTripCanBeRated(trip, rater);
        return new RatingFormData(trip, rater, otherParticipant(trip, rater));
    }

    public Rating create(Long raterId, Long tripId, String scoreValue, String commentValue) {
        UserAccount rater = findUser(raterId);
        Trip trip = findTripForParticipantForUpdate(rater, requiredId(tripId));
        validateTripCanBeRated(trip, rater);

        UserAccount ratedUser = otherParticipant(trip, rater);
        Integer score = requiredScore(scoreValue);
        String comment = optionalComment(commentValue);

        Rating rating = new Rating();
        rating.setTrip(trip);
        rating.setRater(rater);
        rating.setRatedUser(ratedUser);
        rating.setScore(score);
        rating.setComment(comment);
        rating.setCreatedAt(LocalDateTime.now());
        ratingRepository.save(rating);
        return rating;
    }

    private void validateTripCanBeRated(Trip trip, UserAccount rater) {
        if (trip.getStatus() != TripStatus.COMPLETED) {
            throw new RatingException("La notation est possible uniquement après la fin du trajet.");
        }

        UserAccount ratedUser = otherParticipant(trip, rater);

        if (ratedUser.getId().equals(rater.getId())) {
            throw new RatingException("Vous ne pouvez pas vous noter vous-même.");
        }

        if (ratingRepository.existsByTripAndRater(trip, rater)) {
            throw new RatingException("Vous avez déjà noté ce trajet.");
        }
    }

    private UserAccount otherParticipant(Trip trip, UserAccount rater) {
        if (trip.getDriver().getId().equals(rater.getId())) {
            return trip.getPassenger();
        }

        if (trip.getPassenger().getId().equals(rater.getId())) {
            return trip.getDriver();
        }

        throw new RatingException("Trajet introuvable.");
    }

    private UserAccount findUser(Long userId) {
        UserAccount user = userRepository.findById(requiredId(userId));

        if (user == null) {
            throw new RatingException("Utilisateur connecté introuvable.");
        }

        return user;
    }

    private Trip findTripForParticipant(UserAccount participant, Long tripId) {
        Trip trip = tripRepository.findByIdAndParticipant(tripId, participant);

        if (trip == null) {
            throw new RatingException("Trajet introuvable.");
        }

        return trip;
    }

    private Trip findTripForParticipantForUpdate(UserAccount participant, Long tripId) {
        Trip trip = tripRepository.findByIdAndParticipantForUpdate(tripId, participant);

        if (trip == null) {
            throw new RatingException("Trajet introuvable.");
        }

        return trip;
    }

    private Long requiredId(Long id) {
        if (id == null) {
            throw new RatingException("Identifiant invalide.");
        }

        return id;
    }

    private Integer requiredScore(String value) {
        if (value == null || value.isBlank()) {
            throw new RatingException("La note est obligatoire.");
        }

        try {
            int score = Integer.parseInt(value);

            if (score < MIN_SCORE || score > MAX_SCORE) {
                throw new RatingException("La note doit être comprise entre 1 et 5.");
            }

            return score;
        } catch (NumberFormatException exception) {
            throw new RatingException("La note doit être comprise entre 1 et 5.");
        }
    }

    private String optionalComment(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String comment = value.trim();

        if (comment.length() > MAX_COMMENT_LENGTH) {
            throw new RatingException("Le commentaire ne doit pas dépasser 1000 caractères.");
        }

        return comment;
    }

    public record RatingFormData(Trip trip, UserAccount rater, UserAccount ratedUser) {
    }
}
