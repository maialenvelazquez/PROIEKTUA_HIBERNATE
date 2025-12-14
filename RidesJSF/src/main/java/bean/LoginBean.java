package bean;

import java.io.Serializable;

import org.primefaces.event.SelectEvent;

import businessLogic.BLFacade;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import domain.User;

@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String email;
	private String pasahitza;

	BLFacade bl = FacadeBean.getBusinessLogic();

	public LoginBean() {
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPasahitza() {
		return pasahitza;
	}

	public void setPasahitza(String pasahitza) {
		this.pasahitza = pasahitza;
	}
	
	public void onDateSelect(SelectEvent event) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Data aukeratua: " + event.getObject()));
	}

	public String sartu() {
		FacesContext facesContext = FacesContext.getCurrentInstance();

		if (email == null || email.isEmpty() || pasahitza == null || pasahitza.isEmpty()) {
			facesContext.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Email eta pasahitza bete behar dira.", null));
			return null;
		}

		try {
			User user = bl.getUserByEmail(email);

			if (user != null && user.getPasahitza().equals(pasahitza)) {
				facesContext.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Login ondo burutu da!", null));
						FacesContext.getCurrentInstance()
									.getExternalContext()
									.getFlash()
									.setKeepMessages(true);
				return "main?faces-redirect=true";
			} else {
				facesContext.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email-a edo pasahitza okerra", null));
				return null;
			}
		} catch (Exception e) {
			facesContext.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea login egitean: " + e.getMessage(), null));
			return null;
		}
	}
	
	public void prepareLogin() {
	    this.email = "";
	    this.pasahitza = "";
	}


	public String close() {
		bl.close();
		prepareLogin();
		return "index?faces-redirect=true";
	}
}