package bean;

import dataAccess.DriverDAO;
import dataAccess.TravelerDAO;
import dataAccess.UserDAO;
import domain.Driver;
import domain.Traveler;
import domain.User;
import eredua.JPAUtil;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

@Named
@RequestScoped
public class RegisterBean {

    private String izena;
    private String email;
    private String pasahitza;
    private String pasahitza2;

    public String getIzena() { return izena; }
    public void setIzena(String izena) { this.izena = izena; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasahitza() { return pasahitza; }
    public void setPasahitza(String pasahitza) { this.pasahitza = pasahitza; }
    public String getPasahitza2() { return pasahitza2; }
    public void setPasahitza2(String pasahitza2) { this.pasahitza2 = pasahitza2; }

    public String erregistratu() {
        FacesContext context = FacesContext.getCurrentInstance();

        if (!pasahitza.equals(pasahitza2)) {
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Pasahitzak ez dira berdinak", null));
            return null;
        }

        EntityManager em = JPAUtil.getEntityManager();
        UserDAO userDAO = new UserDAO(em);
        DriverDAO driverDAO = new DriverDAO(em);
        TravelerDAO travelerDAO = new TravelerDAO(em);
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            User existingUser = userDAO.getUserByEmail(email);
            if (existingUser != null) {
                context.addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email-a dagoeneko erregistratuta dago", null));
                tx.rollback();
                return null;
            }

            // Crear y persistir entidades
            User user = new User(izena, email, pasahitza);
            userDAO.save(user);

            Driver driver = new Driver(izena, email, user);
            driverDAO.save(driver);

            Traveler traveler = new Traveler(user);
            travelerDAO.save(traveler);

            tx.commit();

            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Erabiltzailea sortu da!", null));
            FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);

            return "main?faces-redirect=true";

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea erabiltzailea sortzerakoan: " + e.getMessage(), null));
            return null;
        } finally {
            if (em.isOpen()) em.close();
        }
    }
    
    public void prepareRegister() {
	    this.izena = "";
	    this.email = "";
	    this.pasahitza = "";
	    this.pasahitza2 = "";
	}


    public String close() {
    	prepareRegister();
        return "index?faces-redirect=true";
    }
}
