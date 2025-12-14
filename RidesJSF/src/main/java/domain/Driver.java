package domain;

import java.util.Date;
import java.util.List;
import java.util.Vector;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Driver {

	@Id
	@Column(nullable = false, unique = true)
	private String email; 

	private String name;

	@OneToMany(mappedBy = "driver", cascade = CascadeType.PERSIST)
	private List<Ride> rides = new Vector<>();

	@OneToOne
	@JoinColumn(name = "user_email")
	private User user;

	public Driver() {
	}

	public Driver(String name, String email, User user) {
		this.name = name;
		this.email = email;
		this.user = user;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public List<Ride> getRides() {
		return rides;
	}

	public void setRides(List<Ride> rides) {
		this.rides = rides;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!(obj instanceof Driver))
			return false;
		Driver other = (Driver) obj;
		return email != null && email.equals(other.email);
	}

	@Override
	public int hashCode() {
		return email != null ? email.hashCode() : 0;
	}

	@Override
	public String toString() {
		return "Driver{email='" + email + "', name='" + name + "'}";
	}
}