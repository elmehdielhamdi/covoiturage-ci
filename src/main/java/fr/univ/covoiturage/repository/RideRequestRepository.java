package fr.univ.covoiturage.repository;

import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.RequestStatus;
import fr.univ.covoiturage.model.UserAccount;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class RideRequestRepository {
    @PersistenceContext(unitName = "covoituragePU")
    private EntityManager entityManager;

    public void save(RideRequest rideRequest) {
        entityManager.persist(rideRequest);
    }

    public RideRequest findById(Long id) {
        return entityManager.find(RideRequest.class, id);
    }

    public RideRequest findByIdForUpdate(Long id) {
        return entityManager.find(RideRequest.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public List<RideRequest> findAvailableForDriver(UserAccount driver) {
        int availableSeats = driver.getAvailableSeats() == null ? 0 : driver.getAvailableSeats();

        return entityManager
                .createQuery("""
                        select r
                        from RideRequest r
                        where r.status = :status
                        and r.passenger <> :driver
                        and r.requestedSeats <= :availableSeats
                        and not exists (
                            select refusal.id
                            from RequestRefusal refusal
                            where refusal.rideRequest = r
                            and refusal.driver = :driver
                        )
                        order by r.createdAt desc, r.id desc
                """, RideRequest.class)
                .setParameter("status", RequestStatus.PENDING)
                .setParameter("driver", driver)
                .setParameter("availableSeats", availableSeats)
                .getResultList();
    }

    public List<RideRequest> findByPassengerId(Long passengerId) {
        return entityManager
                .createQuery("""
                        select r
                        from RideRequest r
                        where r.passenger.id = :passengerId
                        order by r.createdAt desc, r.id desc
                        """, RideRequest.class)
                .setParameter("passengerId", passengerId)
                .getResultList();
    }

    public List<RideRequest> findByPassenger(UserAccount passenger) {
        return entityManager
                .createQuery("""
                        select r
                        from RideRequest r
                        where r.passenger = :passenger
                        order by r.createdAt desc, r.id desc
                        """, RideRequest.class)
                .setParameter("passenger", passenger)
                .getResultList();
    }

    public RideRequest findActiveByPassenger(UserAccount passenger) {
        List<RideRequest> requests = entityManager
                .createQuery("""
                        select r
                        from RideRequest r
                        where r.passenger = :passenger
                        and r.status = :status
                        order by r.createdAt desc, r.id desc
                        """, RideRequest.class)
                .setParameter("passenger", passenger)
                .setParameter("status", RequestStatus.PENDING)
                .setMaxResults(1)
                .getResultList();

        return requests.isEmpty() ? null : requests.get(0);
    }

    public RideRequest findByIdAndPassengerId(Long id, Long passengerId) {
        try {
            return entityManager
                    .createQuery("""
                            select r
                            from RideRequest r
                            where r.id = :id
                            and r.passenger.id = :passengerId
                            """, RideRequest.class)
                    .setParameter("id", id)
                    .setParameter("passengerId", passengerId)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }

    public RideRequest findByIdAndPassenger(Long id, UserAccount passenger) {
        try {
            return entityManager
                    .createQuery("""
                            select r
                            from RideRequest r
                            where r.id = :id
                            and r.passenger = :passenger
                            """, RideRequest.class)
                    .setParameter("id", id)
                    .setParameter("passenger", passenger)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }

    public RideRequest findByIdAndPassengerForUpdate(Long id, UserAccount passenger) {
        try {
            return entityManager
                    .createQuery("""
                            select r
                            from RideRequest r
                            where r.id = :id
                            and r.passenger = :passenger
                            """, RideRequest.class)
                    .setParameter("id", id)
                    .setParameter("passenger", passenger)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }
}
