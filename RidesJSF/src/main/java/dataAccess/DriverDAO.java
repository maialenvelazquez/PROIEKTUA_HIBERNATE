package dataAccess;

import jakarta.persistence.EntityManager;

import jakarta.persistence.TypedQuery;

import domain.Driver;
import domain.User;

public class DriverDAO {

	private EntityManager em;

	public DriverDAO(EntityManager em) {
		this.em = em;
	}

	public void save(Driver driver) {
	    if (driver.getUser() != null) {
	        em.persist(driver.getUser()); 
	    }
	    em.persist(driver); 
	}
	
	public Driver getDriver(String email) {
	    TypedQuery<Driver> query = em.createQuery(
	        "SELECT d FROM Driver d WHERE d.email = :email", Driver.class);
	    query.setParameter("email", email);
	    return query.getResultList().stream().findFirst().orElse(null);
	}

	public Driver getDriverByUser(User user) {
	    TypedQuery<Driver> query = em.createQuery(
	        "SELECT d FROM Driver d WHERE d.user = :user", Driver.class);
	    query.setParameter("user", user);
	    return query.getResultList().stream().findFirst().orElse(null);
	}
	
	public Driver getDriverByEmail(String email) {
	    TypedQuery<Driver> query = em.createQuery(
	        "FROM Driver d WHERE d.email = :email", Driver.class
	    );
	    query.setParameter("email", email);

	    try {
	        return query.getSingleResult();
	    } catch (Exception e) {
	        return null;
	    }
	}

}