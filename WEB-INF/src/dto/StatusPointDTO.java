package dto;

public class StatusPointDTO {
    private Integer id;
    private String adresse;
    private Double remplissage;
    private Boolean full = false;

    public StatusPointDTO(Integer id, String adresse, Double remplissage, Boolean full) {
        this.id = id;
        this.adresse = adresse;
        this.remplissage = remplissage;
        this.full = full;
    }

    public StatusPointDTO() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Double getRemplissage() {
        return remplissage;
    }

    public void setRemplissage(Double remplissage) {
        this.remplissage = remplissage;
    }

    public Boolean getFull() {
        return full;
    }

    public void setFull(Boolean full) {
        this.full = full;
    }
}
