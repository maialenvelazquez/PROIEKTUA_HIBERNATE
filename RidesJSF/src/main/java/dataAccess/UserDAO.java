package dataAccess;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import domain.User;
import domain.Driver;

public class UserDAO {

    private EntityManager em;

    public UserDAO(EntityManager em) {
        this.em = em;
    }

    public User getUserByEmailAndPassword(String email, String pasahitza) {
        TypedQuery<User> query = em.createQuery(
                "FROM User u WHERE u.email = :email AND u.pasahitza = :pasahitza", User.class);
        query.setParameter("email", email);
        query.setParameter("pasahitza", pasahitza);

        try {
            return query.getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    public User getUserByEmail(String email) {
        TypedQuery<User> query = em.createQuery(
                "FROM User u WHERE u.email = :email", User.class);
        query.setParameter("email", email);

        try {
            return query.getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    public void save(User user) {
        em.persist(user);
    }

    // Este método se puede eliminar si se maneja la creación de usuarios en la capa de negocio
    // Pero si quieres mantenerlo, así sería seguro:
    public boolean registerUser(User user) {
        if (getUserByEmail(user.getEmail()) != null) {
            return false; // El usuario ya existe
        }

        try {
            // No abrimos transacción aquí, se debe manejar en la capa de servicio
            em.persist(user);
            Driver driver = new Driver(user.getEmail(), user.getIzena(), user);
            em.persist(driver);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
