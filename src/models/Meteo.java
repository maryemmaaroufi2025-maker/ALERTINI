package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Meteo {
    public static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private String idMeteo;
    private String idZone;
    private String gouvernorat;
    private String delegation;
    private double temperatureC;
    private String condition;
    private String dateMaj;

    public Meteo(String idMeteo, String idZone, String gouvernorat, String delegation,
                 double temperatureC, String condition, String dateMaj, String reseau) {
        this.idZone = idZone;
        this.idMeteo = idMeteo;
        setGouvernorat(gouvernorat);
        setDelegation(delegation);
        setTemperatureC(temperatureC);
        setCondition(condition);
        setDateMaj(dateMaj);

    }

    public String getIdMeteo() {
        return idMeteo;
    }

    public String getIdZone() {
        return idZone;
    }

    public String getGouvernorat() {
        return gouvernorat;
    }

    public String getDelegation() {
        return delegation;
    }

    public double getTemperatureC() {
        return temperatureC;
    }

    public String getCondition() {
        return condition;
    }

    public String getDateMaj() {
        return dateMaj;
    }


    public void setIdMeteo(String idMeteo) {
        if (idMeteo == null || idMeteo.equals("")) {
            this.idMeteo = "MX";
        } else {
            this.idMeteo = idMeteo;
        }
    }

    public void setIdZone(String idZone) {
        if (idZone == null || idZone.equals("")) {
            this.idZone = "Non Disponible ";
        } else {
            this.idZone = idZone;
        }
    }

    public void setGouvernorat(String gouvernorat) {
        if (gouvernorat == null || gouvernorat.equals("")) {
            this.gouvernorat = "Non Disponible ";
        } else {
            this.gouvernorat = gouvernorat;
        }
    }

    public void setDelegation(String delegation) {
        if (delegation == null || delegation.equals("")) {
            this.delegation = "Non Disponible ";
        } else {
            this.delegation = delegation;
        }
    }

    public void setCondition(String condition) {
        if (condition == null || condition.equals("")) {
            this.condition = "Non Disponible ";
        } else {
            this.condition = condition;
        }
    }

    public void setTemperatureC(double temperatureC) {
        if (temperatureC < -50 || temperatureC > 60) {
            this.temperatureC = 0.0;
        } else {
            this.temperatureC = temperatureC;
        }
    }


    public void setDateMaj(String dateMaj) {
        if (dateMaj == null || dateMaj.equals("")) {
            this.dateMaj = "";
        } else {
            this.dateMaj = dateMaj;
        }
    }


}
