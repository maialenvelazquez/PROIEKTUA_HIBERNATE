package bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import org.primefaces.event.SelectEvent;

import businessLogic.BLFacade;
import exceptions.RideAlreadyExistException;
import exceptions.RideMustBeLaterThanTodayException;

@Named("createRideBean")
@SessionScoped
public class CreateRideBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String departCity;
    private String arrivalCity;
    private Date rideDate;
    private int seats;
    private float price;
    private String driverEmail;

    BLFacade bl = FacadeBean.getBusinessLogic();

    public CreateRideBean() {
        this.seats = 1;
    }

    public String getDepartCity() {
        return departCity;
    }

    public void setDepartCity(String departCity) {
        this.departCity = departCity;
    }

    public String getArrivalCity() {
        return arrivalCity;
    }

    public void setArrivalCity(String arrivalCity) {
        this.arrivalCity = arrivalCity;
    }

    public Date getRideDate() {
        return rideDate;
    }

    public void setRideDate(Date rideDate) {
        this.rideDate = rideDate;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public String getDriverEmail() {
        return driverEmail;
    }

    public void setDriverEmail(String driverEmail) {
        this.driverEmail = driverEmail;
    }

    public String createRide() {
        FacesContext facesContext = FacesContext.getCurrentInstance();

        if (departCity == null || departCity.isEmpty() ||
            arrivalCity == null || arrivalCity.isEmpty() ||
            rideDate == null ||
            driverEmail == null || driverEmail.isEmpty() ||
            seats <= 0 ||
            price == 0.0) {

            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Datu guztiak bete behar dira eta balio egokiak izan behar dute.", null));
            return null;
        }

        try {
            bl.createRide(departCity, arrivalCity, rideDate, seats, price, driverEmail);
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Bidaia ongi sortu da!", null));
            FacesContext.getCurrentInstance()
                        .getExternalContext()
                        .getFlash()
                        .setKeepMessages(true);
            return "createRide?faces-redirect=true";

        } catch (RideMustBeLaterThanTodayException e) {
            facesContext.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Data gaur baino beranduago izan behar da.", null));

        } catch (RideAlreadyExistException e) {
            facesContext.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Bidaia hori existitzen da.", null));

        } catch (RuntimeException e) {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }

        return null;
    }

    public void onDateSelect(SelectEvent event) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Data aukeratua: " + event.getObject()));
    }

    public void prepareCreate() {
	    this.departCity = "";
	    this.arrivalCity = "";
	    this.driverEmail = "";
	    this.rideDate = null;
	    this.seats = 1;
	    this.price = 0.0f;
	}

    
    public String close() {
        bl.close();
        prepareCreate();
        return "main?faces-redirect=true";
    }
}
