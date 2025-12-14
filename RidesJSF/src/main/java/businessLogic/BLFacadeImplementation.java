package businessLogic;


import java.util.Date;

import java.util.List;
import java.util.ResourceBundle;

//import configuration.ConfigXML;
import dataAccess.HibernateDataAccess;
import domain.Ride;
import domain.User;
import domain.Driver;
import exceptions.RideMustBeLaterThanTodayException;
import exceptions.UserAlreadyExistsException;
import exceptions.RideAlreadyExistException;

/**
 * It implements the business logic as a web service.
 */

public class BLFacadeImplementation implements BLFacade {
	HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		System.out.println("Creating BLFacadeImplementation instance");

		dbManager = new HibernateDataAccess();

		// dbManager.close();

	}

	public BLFacadeImplementation(HibernateDataAccess da) {

		System.out.println("Creating BLFacadeImplementation instance with DataAccess parameter");
		// ConfigXML c=ConfigXML.getInstance();

		dbManager = da;
	}

	
	@Override
	public boolean rideExists(Driver driver, String from, String to, Date date) {
		dbManager.openEntityManager();
		boolean exists = dbManager.rideExists(driver, from, to, date);
		dbManager.closeEntityManager();
		return exists;
	}

	@Override
	public List<Ride> getRides(String from, String to, Date date) {
		dbManager.openEntityManager();
		List<Ride> rides = dbManager.getRides(from, to, date);
		dbManager.closeEntityManager();
		return rides;
	}

	@Override
	public List<Ride> getAllRides(Date date) {
		dbManager.openEntityManager();
		List<Ride> rides = dbManager.getAllRides(date);
		dbManager.closeEntityManager();
		return rides;
	}

	@Override
	public Ride createRide(String from, String to, Date date, int nPlaces, float price, String driverEmail)
			throws RideMustBeLaterThanTodayException, RideAlreadyExistException {

		dbManager.openEntityManager();

		try {
			Date today = new Date();
			if (!date.after(today)) {
				throw new RideMustBeLaterThanTodayException();
			}

			Driver driver = dbManager.getDriverByEmail(driverEmail);
			if (driver == null) {
				throw new RuntimeException("No se encontró el conductor con ese email");
			}

			if (dbManager.rideExists(driver, from, to, date)) {
				throw new RideAlreadyExistException();
			}

			Ride ride = new Ride(from, to, date, nPlaces, price, driver);
			dbManager.save(ride);

			return ride;

		} finally {
			dbManager.closeEntityManager();
		}
	}

	/**
	 * {@inheritDoc}
	 */

	public List<Date> getThisMonthDatesWithRides(String from, String to, Date date) {
		dbManager.openEntityManager();
		List<Date> dates = dbManager.getThisMonthDatesWithRides(from, to, date);
		dbManager.closeEntityManager();
		return dates;
	}

	@Override
	public void registerUser(String name, String email, String password) throws UserAlreadyExistsException {

		dbManager.openEntityManager();

		try {
			if (dbManager.getUserByEmail(email) != null) {
				throw new UserAlreadyExistsException("Ese email ya existe");
			}

			dbManager.createUser(name, email, password);

		} finally {
			dbManager.closeEntityManager();
		}
	}

	public User getUserByEmail(String Email) {
		return dbManager.getUserByEmail(Email);
	}
	
	@Override
	public List<String> getDepartCities() {
		return dbManager.getDepartCities();
	}

	@Override
	public List<String> getDestinationCities(String from) {
		return dbManager.getArrivalCities(from);
	}

	@Override
	public Driver getDriverByEmail(String email) {
		return dbManager.getDriverByEmail(email);
	}

	public void close() {
		HibernateDataAccess dB4oManager = new HibernateDataAccess();

		dB4oManager.closeEntityManager();

	}

	/**
	 * {@inheritDoc}
	 */

	public void initializeBD() {
		dbManager.openEntityManager();
		dbManager.initializeDB();
		dbManager.closeEntityManager();
	}

	@Override
	public List<Ride> getRidesByPrice(float price) {
		return dbManager.getRidesByPrice(price);
	}

	@Override
	public List<Ride> getDatakoBidaiak(Date data) {
		return dbManager.getDatakoBidaiak(data);
	}


}
