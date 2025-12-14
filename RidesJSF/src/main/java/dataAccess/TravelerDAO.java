package dataAccess;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import domain.Traveler;
import domain.User;

public class TravelerDAO {

	private EntityManager em;

	public TravelerDAO(EntityManager em) {
		this.em = em;
	}

	public void save(Traveler traveler) {
		em.persist(traveler);
	}

	public Traveler getTravelerByEmail(String email) {
		return em.find(Traveler.class, email);
	}

	public Traveler getTravelerByUser(User user) {
		TypedQuery<Traveler> query = em.createQuery("FROM Traveler t WHERE t.email = :email", Traveler.class);
		query.setParameter("email", user.getEmail());

		try {
			return query.getSingleResult();
		} catch (Exception e) {
			return null; 
		}
	}
}