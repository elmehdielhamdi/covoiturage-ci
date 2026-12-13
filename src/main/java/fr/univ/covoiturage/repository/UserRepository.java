package fr.univ.covoiturage.repository;

import fr.univ.covoiturage.model.UserAccount;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Stateless
public class UserRepository {
    @PersistenceContext(unitName = "covoituragePU")
    private EntityManager entityManager;

    public void save(UserAccount user) {
        entityManager.persist(user);
    }

    public UserAccount findById(Long id) {
        return entityManager.find(UserAccount.class, id);
    }

    public UserAccount findByIdForUpdate(Long id) {
        return entityManager.find(UserAccount.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public UserAccount findByEmail(String email) {
        try {
            return entityManager
                    .createQuery("select u from UserAccount u where u.email = :email", UserAccount.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException exception) {
            return null;
        }
    }

    public boolean existsByEmail(String email) {
        Long count = entityManager
                .createQuery("select count(u) from UserAccount u where u.email = :email", Long.class)
                .setParameter("email", email)
                .getSingleResult();

        return count > 0;
    }
}
