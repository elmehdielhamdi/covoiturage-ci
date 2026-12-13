package fr.univ.covoiturage.repository;

import fr.univ.covoiturage.model.RequestRefusal;
import fr.univ.covoiturage.model.RideRequest;
import fr.univ.covoiturage.model.UserAccount;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class RequestRefusalRepository {
    @PersistenceContext(unitName = "covoituragePU")
    private EntityManager entityManager;

    public void save(RequestRefusal requestRefusal) {
        entityManager.persist(requestRefusal);
    }

    public boolean existsByRideRequestAndDriver(RideRequest rideRequest, UserAccount driver) {
        Long count = entityManager
                .createQuery("""
                        select count(refusal)
                        from RequestRefusal refusal
                        where refusal.rideRequest = :rideRequest
                        and refusal.driver = :driver
                        """, Long.class)
                .setParameter("rideRequest", rideRequest)
                .setParameter("driver", driver)
                .getSingleResult();

        return count > 0;
    }

    public List<RequestRefusal> findByDriver(UserAccount driver) {
        return entityManager
                .createQuery("""
                        select refusal
                        from RequestRefusal refusal
                        where refusal.driver = :driver
                        order by refusal.createdAt desc, refusal.id desc
                        """, RequestRefusal.class)
                .setParameter("driver", driver)
                .getResultList();
    }
}
