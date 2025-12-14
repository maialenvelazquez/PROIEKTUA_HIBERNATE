package domain;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
public class Ride implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer rideNumber;

	@Column(name = "departCity", nullable = false)
	private String departCity;

	@Column(name = "arrivalCity", nullable = false)
	private String arrivalCity;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(nullable = false)
	private Date date;

	@Column(nullable = false)
	private int places;

	@Column(nullable = false)
	private float price;

	@ManyToOne
	@JoinColumn(name = "driver_email", referencedColumnName = "email")
	private Driver driver;

	public Ride() {
	}

	public Ride(Integer rideNumber, String from, String to, Date date, int nPlaces, float price, Driver driver) {
		this.rideNumber = rideNumber;
		this.departCity = from;
		this.arrivalCity = to;
		this.date = date;
		this.places = nPlaces;
		this.price = price;
		this.driver = driver;
	}

	public Ride(String from, String to, Date date, int nPlaces, float price, Driver driver) {
		this.departCity = from;
		this.arrivalCity = to;
		this.date = date;
		this.places = nPlaces;
		this.price = price;
		this.driver = driver;
	}

	
	public Integer getRideNumber() {
		return rideNumber;
	}

	public void setRideNumber(Integer rideNumber) {
		this.rideNumber = rideNumber;
	}

	public String getDepartCity() {
		return departCity;
	}

	public void setDepartCity(String origin) {
		this.departCity = origin;
	}

	public String getArrivalCity() {
		return arrivalCity;
	}

	public void setArrivalCity(String destination) {
		this.arrivalCity = destination;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public int getPlaces() {
		return places;
	}

	public void setPlaces(int nPlaces) {
		this.places = nPlaces;
	}

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
	}

	public Driver getDriver() {
		return driver;
	}

	public void setDriver(Driver driver) {
		this.driver = driver;
	}

	@Override
	public String toString() {
		return rideNumber + ";" + departCity + ";" + arrivalCity + ";" + date;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!(obj instanceof Ride))
			return false;
		Ride other = (Ride) obj;
		return Objects.equals(rideNumber, other.rideNumber);
	}

	@Override
	public int hashCode() {
		return Objects.hash(rideNumber);
	}
}
