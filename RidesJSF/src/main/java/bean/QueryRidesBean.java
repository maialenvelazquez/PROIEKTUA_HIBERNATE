package bean;

import jakarta.annotation.PostConstruct;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import org.primefaces.event.SelectEvent;

import businessLogic.BLFacade;
import domain.Ride;

@Named("queryRideBean")
@SessionScoped
public class QueryRidesBean implements Serializable {
	private static final long serialVersionUID = 1L;

	BLFacade bl = FacadeBean.getBusinessLogic();

	private String departCity;
	private String arrivalCity;
	private Date data;

	private List<Ride> results = new ArrayList<>();
	private List<String> departCities = new ArrayList<>();
	private List<String> destinationCities = new ArrayList<>();

	@PostConstruct
	public void init() {
		loadDepartCities();
		loadDestinationCities();
		if (!departCities.isEmpty()) {
			departCity = departCities.get(0); 
			loadDestinationCities();
			arrivalCity = destinationCities.get(0);
		}
	}

	public String getDepartCity() {
		return departCity;
	}

	public void setDepartCity(String departCity) {
		this.departCity = departCity;
		updateArrivalCities();
	}

	public String getArrivalCity() {
		return arrivalCity;
	}

	public void setArrivalCity(String arrivalCity) {
		this.arrivalCity = arrivalCity;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public List<Ride> getResults() {
		return results;
	}

	public List<String> getDepartCities() {
		return departCities;
	}

	public List<String> getDestinationCities() {
		return destinationCities;
	}

	
	public void loadDepartCities() {
		try {
			List<String> cities = bl.getDepartCities();
			departCities = (cities != null) ? cities : new ArrayList<>();
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea hiriak kargatzean", e.getMessage()));
			departCities = new ArrayList<>();
		}
	}

	public void loadDestinationCities() {
		try {
			if (departCity != null && !departCity.isEmpty()) {
				destinationCities = bl.getDestinationCities(departCity);
			} else {
				destinationCities = new ArrayList<>();
			}
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea hiriak kargatzean", e.getMessage()));
			destinationCities = new ArrayList<>();
		}
	}

	public void updateArrivalCities() {
		loadDestinationCities();
		if (!destinationCities.isEmpty()) {
			arrivalCity = destinationCities.get(0); 
		} else {
			arrivalCity = null;
		}
	}

	public void getRides() {
		try {
			if (departCity != null && arrivalCity != null && data != null) {
				results = bl.getRides(departCity, arrivalCity, data);

				if (results == null || results.isEmpty()) {
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_INFO, "Ez da bidaiarik aurkitu.", ""));
				}
			} else {
				results = new ArrayList<>();
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_WARN, "Aukeratu hiria eta data.", ""));
			}
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea bidaiak aurkitzean: " + e.getMessage(), ""));
			e.printStackTrace();
		}
	}

	public void onDateSelect(SelectEvent event) {
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage("Aukeratutako data: " + event.getObject()));
	}
	
	public void prepareQuery() {
	    this.data = null;
	    this.results = new ArrayList<>();
	    this.departCity = null;
	    this.arrivalCity = null;
	}


	public String close() {
		prepareQuery();
		return "main?faces-redirect=true";
	}
}
