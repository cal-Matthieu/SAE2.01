package dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.sql.Date;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL) // affiche en json seulement les éléments non null car par defaut json affiche tout les éléments avec un getter

public class Deposit {
    private int id;
    private Integer userid;
    private Integer pointid;
    private Integer wastetypeid;
    private String adresse;
    private String nameDechet;
    private double poids;
    private Date datedepot;
    private Boolean collecte;

    public Deposit() {}

    // --- Getters et Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getUserid() { return userid; }
    public void setUserid(Integer userid) { this.userid = userid; }

    public Integer getPointid() { return pointid; }
    public void setPointid(Integer pointid) { this.pointid = pointid; }

    public Integer getWastetypeid() { return wastetypeid; }
    public void setWastetypeid(Integer wastetypeid) { this.wastetypeid = wastetypeid; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getNameDechet() { return nameDechet; }
    public void setNameDechet(String nameDechet) { this.nameDechet = nameDechet; }

    public Date getDatedepot() {return datedepot;}
    public void setDatedepot(Date datedepot) {this.datedepot = datedepot;}

    public Boolean getCollecte() {return collecte;}
    public void setCollecte(Boolean collecte) {this.collecte = collecte;}

    public double getPoids() { return poids; }
    public void setPoids(double poids) { this.poids = poids; }

    public void setDateDepot(java.util.Date dateDepot) {
    }
}