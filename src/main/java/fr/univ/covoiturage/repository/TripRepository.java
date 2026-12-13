package fr.univ.covoiturage.repository;

import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.Trip;
import fr.univ.covoiturage.model.TripStatus;
import fr.univ.covoiturage.model.UserAccount;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class TripRepository {
    @PersistenceContext(unitName = "covoituragePU")
    private EntityManager entityManager;

    public void save(Trip trip) {
        entityManager.persist(trip);
    }

    public Trip findById(Long id) {
        return entityManager.find(Trip.class, id);
    }

    public List<Trip> findByParticipant(UserAccount participant) {
        return entityManager
                .createQuery("""
                        select t
                        from Trip t
                        where t.driver = :participant
                        or t.passenger = :participant
                        order by t.createdAt desc, t.id desc
                        """, Trip.class)
                .setParameter("participant", participant)
                .getResultList();
    }

    public List<Trip> findByPassenger(UserAccount passenger) {
        return entityManager
                .createQuery("""
                        select t
                        from Trip t
                        where t.passenger = :passenger
                        order by t.createdAt desc, t.id desc
                        """, Trip.class)
                .setParameter("passenger", passenger)
                .getResultList();
    }

    public List<Trip> findByDriver(UserAccount driver) {
        return entityManager
                .createQuery("""
                        select t
                        from Trip t
                        where t.driver = :driver
                        order by t.createdAt desc, t.id desc
                        """, Trip.class)
                .setParameter("driver", driver)
                .getResultList();
    }

    public Trip findByIdAndParticipant(Long id, UserAccount participant) {
        try {
            return entityManager
                    .createQuery("""
                            select t
                            from Trip t
                            where t.id = :id
                            and (
                                t.driver = :participant
                                or t.passenger = :participant
                            )
                            """, Trip.class)
                    .setParameter("id", id)
                    .setParameter("participant", participant)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }

    public Trip findByIdAndPassenger(Long id, UserAccount passenger) {
        try {
            return entityManager
                    .createQuery("""
                            select t
                            from Trip t
                            where t.id = :id
                            and t.passenger = :passenger
                            """, Trip.class)
                    .setParameter("id", id)
                    .setParameter("passenger", passenger)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }

    public Trip findByIdAndDriver(Long id, UserAccount driver) {
        try {
            return entityManager
                    .createQuery("""
                            select t
                            from Trip t
                            where t.id = :id
                            and t.driver = :driver
                            """, Trip.class)
                    .setParameter("id", id)
                    .setParameter("driver", driver)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }

    public Trip findByIdAndParticipantForUpdate(Long id, UserAccount participant) {
        try {
            return entityManager
                    .createQuery("""
                            select t
                            from Trip t
                            where t.id = :id
                            and (
                                t.driver = :participant
                                or t.passenger = :participant
                            )
                            """, Trip.class)
                    .setParameter("id", id)
                    .setParameter("participant", participant)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }

    public Trip findByIdAndDriverForUpdate(Long id, UserAccount driver) {
        try {
            return entityManager
                    .createQuery("""
                            select t
                            from Trip t
                            where t.id = :id
                            and t.driver = :driver
                            """, Trip.class)
                    .setParameter("id", id)
                    .setParameter("driver", driver)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }

    public Trip findActiveByPassenger(UserAccount passenger) {
        List<Trip> trips = entityManager
                .createQuery("""
                        select t
                        from Trip t
                        where t.passenger = :passenger
                        and t.status = :status
                        order by t.createdAt desc, t.id desc
                        """, Trip.class)
                .setParameter("passenger", passenger)
                .setParameter("status", TripStatus.IN_PROGRESS)
                .setMaxResults(1)
                .getResultList();

        return trips.isEmpty() ? null : trips.get(0);
    }

    public boolean existsByRideRequest(RideRequest rideRequest) {
        Long count = entityManager
                .createQuery("""
                        select count(t)
                        from Trip t
                        where t.rideRequest = :rideRequest
                        """, Long.class)
                .setParameter("rideRequest", rideRequest)
                .getSingleResult();

        return count > 0;
    }

    public boolean existsActiveByDriver(UserAccount driver) {
        Long count = entityManager
                .createQuery("""
                        select count(t)
                        from Trip t
                        where t.driver = :driver
                        and t.status = :status
                        """, Long.class)
                .setParameter("driver", driver)
                .setParameter("status", TripStatus.IN_PROGRESS)
                .getSingleResult();

        return count > 0;
    }

    public boolean existsActiveByPassenger(UserAccount passenger) {
        Long count = entityManager
                .createQuery("""
                        select count(t)
                        from Trip t
                        where t.passenger = :passenger
                        and t.status = :status
                        """, Long.class)
                .setParameter("passenger", passenger)
                .setParameter("status", TripStatus.IN_PROGRESS)
                .getSingleResult();

        return count > 0;
    }

    public long countCompletedByParticipant(UserAccount participant) {
        return entityManager
                .createQuery("""
                        select count(t)
                        from Trip t
                        where t.status = :status
                        and (
                            t.driver = :participant
                            or t.passenger = :participant
                        )
                        """, Long.class)
                .setParameter("status", TripStatus.COMPLETED)
                .setParameter("participant", participant)
                .getSingleResult();
    }

    public long countByDriver(UserAccount driver) {
        return entityManager
                .createQuery("""
                        select count(t)
                        from Trip t
                        where t.driver = :driver
                        """, Long.class)
                .setParameter("driver", driver)
                .getSingleResult();
    }

    public long countByPassenger(UserAccount passenger) {
        return entityManager
                .createQuery("""
                        select count(t)
                        from Trip t
                        where t.passenger = :passenger
                        """, Long.class)
                .setParameter("passenger", passenger)
                .getSingleResult();
    }
}
