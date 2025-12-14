package dataAccess;

import jakarta.persistence.EntityManager;

import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import configuration.UtilDate;
import domain.*;
import eredua.JPAUtil;

import exceptions.RideAlreadyExistException;
import exceptions.RideMustBeLaterThanTodayException;
import exceptions.UserAlreadyExistsException;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HibernateDataAccess {

	private EntityManager em;
	private DriverDAO driverDAO;
	private RideDAO rideDAO;
	private UserDAO userDAO;
	private TravelerDAO travelerDAO;
	

	public HibernateDataAccess() {
		openEntityManager();
		driverDAO = new DriverDAO(em);
		rideDAO = new RideDAO(em);
		userDAO = new UserDAO(em);
		travelerDAO = new TravelerDAO(em);

	}

	public void openEntityManager() {
		em = JPAUtil.getEntityManager();
	}

	public void closeEntityManager() {
		if (em != null && em.isOpen()) {
			em.close();
		}
	}

	public void initializeDB() {
		EntityTransaction tx = em.getTransaction();

		try {
			tx.begin();

			User u1 = new User("Aitor Fernandez", "aitor@gmail.com", "123");
			User u2 = new User("Ane Gaztañaga", "ane@gmail.com", "456");

			userDAO.save(u1);
			userDAO.save(u2);

			driverDAO.save(new Driver(u1.getEmail(), u1.getIzena(), u1));
			driverDAO.save(new Driver(u2.getEmail(), u2.getIzena(), u2));

			travelerDAO.save(new Traveler(u1));
			travelerDAO.save(new Traveler(u2));

			tx.commit();
			System.out.println("DB initialized successfully.");

		} catch (Exception e) {
			if (tx.isActive())
				tx.rollback();
			e.printStackTrace();
		}
	}

	public List<String> getDepartCities() {
		return rideDAO.getDepartCities();
	}

	public List<String> getArrivalCities(String from) {
		return rideDAO.getArrivalCities(from);
	}

	public Ride createRide(String from, String to, Date date, int nPlaces, float price, String driverEmail)
			throws RideAlreadyExistException, RideMustBeLaterThanTodayException {

		if (new Date().after(date))
			throw new RideMustBeLaterThanTodayException("Data ez da egokia.");

		Driver driver = driverDAO.getDriver(driverEmail);
		if (driver == null)
			throw new RuntimeException("Gidaria ez da existitzen.");

		if (rideDAO.rideExists(driver, from, to, date))
			throw new RideAlreadyExistException("Bidai hori existitzen da.");

		Ride ride = new Ride(from, to, date, nPlaces, price, driver);

		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			rideDAO.save(ride);
			tx.commit();
			return ride;

		} catch (Exception e) {
			if (tx.isActive())
				tx.rollback();
			throw e;
		}
	}

	public List<Ride> getRides(String from, String to, Date date) {
		return rideDAO.getRides(from, to, date);
	}

	public boolean userExists(String email) {
		return userDAO.getUserByEmail(email) != null;
	}

	public boolean rideExists(Driver driver, String departCity, String arrivalCity, Date date) {
		return rideDAO.rideExists(driver, departCity, arrivalCity, date);
	}

	public void createUser(String name, String email, String password) throws UserAlreadyExistsException {

		EntityTransaction tx = em.getTransaction();

		try {
			tx.begin();

			if (userDAO.getUserByEmail(email) != null) {
				throw new UserAlreadyExistsException("Dagoeneko existitzen da: " + email);
			}

			User user = new User(name, email, password);
			userDAO.save(user);

			Driver driver = new Driver(name, email, user);
			driverDAO.save(driver);

			Traveler traveler = new Traveler(user);
			travelerDAO.save(traveler);

			tx.commit();

		} catch (Exception e) {
			if (tx.isActive())
				tx.rollback();
			throw e;
		}
	}

	public boolean isValidUser(String email, String password) {
		return userDAO.getUserByEmailAndPassword(email, password) != null;
	}

	public User getUserByEmail(String email) {
		return userDAO.getUserByEmail(email);
	}
	
	public Driver getDriverByEmail(String email) {
		return driverDAO.getDriverByEmail(email);
	}

	public List<Ride> getRidesByUser(User user) {
		Driver driver = driverDAO.getDriverByUser(user);
		return (driver != null) ? rideDAO.getRidesByUser(driver) : null;
	}

	public List<Ride> getAllRides(Date date) {
		return rideDAO.getAllRides(date);
	}

	public List<Date> getThisMonthDatesWithRides(String from, String to, Date date) {
		System.out.println(">> HibernateDataAccess: getThisMonthDatesWithRides");
		List<Date> res = new ArrayList<>();

		Date firstDayMonthDate = UtilDate.firstDayMonth(date);
		Date lastDayMonthDate = UtilDate.lastDayMonth(date);

		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();

			TypedQuery<Date> query = em.createQuery(
					"SELECT DISTINCT r.date FROM Ride r WHERE r.from = :from AND r.to = :to AND r.date BETWEEN :start AND :end",
					Date.class);
			query.setParameter("from", from);
			query.setParameter("to", to);
			query.setParameter("start", firstDayMonthDate);
			query.setParameter("end", lastDayMonthDate);

			res = query.getResultList();

			tx.commit();
		} catch (Exception e) {
			if (tx.isActive())
				tx.rollback();
			e.printStackTrace();
		}

		return res;
	}
	
	public List<Ride> getRidesByPrice(float price) {
	    openEntityManager();
	    try {
	        List<Ride> rides = rideDAO.getRidesByPrice(price);
	        System.out.println("Rides encontrados en DAO: " + rides.size());
	        for (Ride r : rides) {
	            System.out.println(r.getDepartCity() + " -> " + r.getArrivalCity() + " = " + r.getPrice());
	        }
	        return rides;
	    } finally {
	        closeEntityManager();
	    }
	}


	public void save(Ride ride) {
		rideDAO.save(ride);
	}
	
	

}
