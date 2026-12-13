package fr.univ.covoiturage.repository;

import fr.univ.covoiturage.model.Rating;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.UserAccount;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Stateless
public class RatingRepository {
    @PersistenceContext(unitName = "covoituragePU")
    private EntityManager entityManager;

    public void save(Rating rating) {
        entityManager.persist(rating);
    }

    public Rating findByTripAndRater(Trip trip, UserAccount rater) {
        try {
            return entityManager
                    .createQuery("""
                            select r
                            from Rating r
                            where r.trip = :trip
                            and r.rater = :rater
                            """, Rating.class)
                    .setParameter("trip", trip)
                    .setParameter("rater", rater)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }

    public boolean existsByTripAndRater(Trip trip, UserAccount rater) {
        Long count = entityManager
                .createQuery("""
                        select count(r)
                        from Rating r
                        where r.trip = :trip
                        and r.rater = :rater
                        """, Long.class)
                .setParameter("trip", trip)
                .setParameter("rater", rater)
                .getSingleResult();

        return count > 0;
    }

    public Double averageScoreForRatedUser(UserAccount ratedUser) {
        Number averageScore = entityManager
                .createQuery("""
                        select avg(r.score)
                        from Rating r
                        where r.ratedUser = :ratedUser
                        """, Number.class)
                .setParameter("ratedUser", ratedUser)
                .getSingleResult();

        return averageScore == null ? null : averageScore.doubleValue();
    }
}
