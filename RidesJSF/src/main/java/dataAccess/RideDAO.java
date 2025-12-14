package dataAccess;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import domain.Ride;
import domain.Driver;

import java.util.Date;
import java.util.Calendar;
import java.util.List;
import java.util.ArrayList;

public class RideDAO {

	private EntityManager em;

	public RideDAO(EntityManager em) {
		this.em = em;
	}

	public void save(Ride ride) {
		em.getTransaction().begin();
		em.persist(ride);
		em.getTransaction().commit();
	}

	
	public List<String> getDepartCities() {
		TypedQuery<String> query = em.createQuery("SELECT DISTINCT r.departCity FROM Ride r ORDER BY r.departCity",
				String.class);
		return query.getResultList();
	}

	
	public List<String> getArrivalCities(String departCity) {
		TypedQuery<String> query = em.createQuery(
				"SELECT DISTINCT r.arrivalCity FROM Ride r WHERE r.departCity = :departCity ORDER BY r.arrivalCity",
				String.class);
		query.setParameter("departCity", departCity);
		return query.getResultList();
	}

	public List<Ride> getRides(String departCity, String arrivalCity, Date date) {
		if (departCity == null || arrivalCity == null || date == null) {
			return new ArrayList<>();
		}

		
		Calendar calStart = Calendar.getInstance();
		calStart.setTime(date);
		calStart.set(Calendar.HOUR_OF_DAY, 0);
		calStart.set(Calendar.MINUTE, 0);
		calStart.set(Calendar.SECOND, 0);
		calStart.set(Calendar.MILLISECOND, 0);

		Calendar calEnd = Calendar.getInstance();
		calEnd.setTime(date);
		calEnd.set(Calendar.HOUR_OF_DAY, 23);
		calEnd.set(Calendar.MINUTE, 59);
		calEnd.set(Calendar.SECOND, 59);
		calEnd.set(Calendar.MILLISECOND, 999);

		TypedQuery<Ride> query = em.createQuery(
				"FROM Ride r WHERE r.departCity = :departCity AND r.arrivalCity = :arrivalCity AND r.date BETWEEN :start AND :end",
				Ride.class);
		query.setParameter("departCity", departCity);
		query.setParameter("arrivalCity", arrivalCity);
		query.setParameter("start", new java.sql.Timestamp(calStart.getTimeInMillis()));
		query.setParameter("end", new java.sql.Timestamp(calEnd.getTimeInMillis()));

		return query.getResultList();
	}

	public boolean rideExists(Driver driver, String departCity, String arrivalCity, Date date) {
		if (driver == null || departCity == null || arrivalCity == null || date == null) {
			return false;
		}

		Calendar calStart = Calendar.getInstance();
		calStart.setTime(date);
		calStart.set(Calendar.HOUR_OF_DAY, 0);
		calStart.set(Calendar.MINUTE, 0);
		calStart.set(Calendar.SECOND, 0);
		calStart.set(Calendar.MILLISECOND, 0);

		Calendar calEnd = Calendar.getInstance();
		calEnd.setTime(date);
		calEnd.set(Calendar.HOUR_OF_DAY, 23);
		calEnd.set(Calendar.MINUTE, 59);
		calEnd.set(Calendar.SECOND, 59);
		calEnd.set(Calendar.MILLISECOND, 999);

		TypedQuery<Ride> query = em.createQuery(
				"FROM Ride r WHERE r.driver = :driver AND r.departCity = :departCity AND r.arrivalCity = :arrivalCity AND r.date BETWEEN :start AND :end",
				Ride.class);
		query.setParameter("driver", driver);
		query.setParameter("departCity", departCity);
		query.setParameter("arrivalCity", arrivalCity);
		query.setParameter("start", new java.sql.Timestamp(calStart.getTimeInMillis()));
		query.setParameter("end", new java.sql.Timestamp(calEnd.getTimeInMillis()));

		return !query.getResultList().isEmpty();
	}

	public List<Ride> getRidesByUser(Driver driver) {
		TypedQuery<Ride> query = em.createQuery("FROM Ride r WHERE r.driver = :driver", Ride.class);
		query.setParameter("driver", driver);
		return query.getResultList();
	}

	public List<Ride> getAllRides(Date date) {
		Calendar calStart = Calendar.getInstance();
		calStart.setTime(date);
		calStart.set(Calendar.HOUR_OF_DAY, 0);
		calStart.set(Calendar.MINUTE, 0);
		calStart.set(Calendar.SECOND, 0);
		calStart.set(Calendar.MILLISECOND, 0);

		Calendar calEnd = Calendar.getInstance();
		calEnd.setTime(date);
		calEnd.set(Calendar.HOUR_OF_DAY, 23);
		calEnd.set(Calendar.MINUTE, 59);
		calEnd.set(Calendar.SECOND, 59);
		calEnd.set(Calendar.MILLISECOND, 999);

		TypedQuery<Ride> query = em.createQuery("FROM Ride r WHERE r.date BETWEEN :start AND :end", Ride.class);
		query.setParameter("start", calStart.getTime());
		query.setParameter("end", calEnd.getTime());

		return query.getResultList();
	}
	
	public List<Ride> getRidesByPrice(float price) {
	    TypedQuery<Ride> query = em.createQuery(
	    		"FROM Ride r WHERE r.price = :price", Ride.class);
	    query.setParameter("price", price);
	    return query.getResultList();
	}

	public List<Ride> getDatakoBidaiak(Date date) {
		if (date == null) {
			return new ArrayList<>();
		}
		java.sql.Date sqlDate = new java.sql.Date(date.getTime());
		TypedQuery<Ride> query = em.createQuery("SELECT r FROM Ride r WHERE r.date = :date",
				Ride.class);
		query.setParameter("date", sqlDate);
		List<Ride> rides = query.getResultList();
		System.out.println("Aurkitutako bidaiak: " + rides.size());
		return rides;
	}





}
