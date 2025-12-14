package bean;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.primefaces.event.SelectEvent;
import businessLogic.BLFacade;
import domain.Ride;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;




@Named("bidaiakBean")
@SessionScoped
public class BidaiakBean implements Serializable {
	private static final long serialVersionUID = 1L;


	BLFacade bl = FacadeBean.getBusinessLogic();


	private String departCity;
	private String arrivalCity;
	private Date date;


	private List<Ride> results = new ArrayList<>();
	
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
	
	public Date getDate() {
	    return date;
	}


	public void setDate(Date date) {
	    this.date = date;
	}	
	
	public List<Ride> getResults() {
	    return results;
	}


	public void setResults(List<Ride> results) {
	    this.results = results;
	}


	
	public void getDatakoBidaiak() {
		try {
			if (date != null) {
				results = bl.getDatakoBidaiak(date);

				if (results == null || results.isEmpty()) {
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_INFO, "Ez da bidaiarik aurkitu.", ""));
				}
			} else {
				results = new ArrayList<>();
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_WARN, "Aukeratu data.", ""));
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


	public String close() {
		return "main?faces-redirect=true";
	}


}
