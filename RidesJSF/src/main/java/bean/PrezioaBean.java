package bean;

import domain.Ride;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import businessLogic.BLFacade;

@Named("prezioaBean")
@SessionScoped
public class PrezioaBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private float prezioa;
    private List<Ride> filteredRides = new ArrayList<>();

    BLFacade bl = FacadeBean.getBusinessLogic();

    
    public float getPrezioa() {
        return prezioa;
    }

    public void setPrezioa(float prezioa) {
        this.prezioa = prezioa;
    }

    public List<Ride> getFilteredRides() {
        return filteredRides;
    }

 
    public String filterRidesByPrice() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        if (prezioa <= 0) {
            ctx.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN,
                        "Sartu prezio egoki bat.", null));
            return null; 
        }

        try {
            filteredRides = bl.getRidesByPrice(prezioa);

            if (filteredRides == null || filteredRides.isEmpty()) {
                ctx.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO,
                        "Ez da bidaia aurkitu prezio honekin.", null));
            } else {
                ctx.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO,
                        "Bidaia hauek prezioarekin: " + prezioa + " €", null));
            }

           
            ctx.getExternalContext().getFlash().setKeepMessages(true);

            return "preziobidaiak?faces-redirect=true";

        } catch (Exception e) {
            ctx.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Errorea bilaketan: " + e.getMessage(), null));
            return null;
        }
    }

    
    public String close() {
        return "main?faces-redirect=true";
    }
}
