package dto;

public class Dechet {

    private int id;
    private String nom;
    private int pointsPerKilo;

    
    public Dechet(int id, String nom, int pointsPerKilo) {
        this.id = id;
        this.nom = nom;
        this.pointsPerKilo = pointsPerKilo;
    }

    public Dechet(String nom, int pointsPerKilo) {
        this.nom = nom;
        this.pointsPerKilo = pointsPerKilo;
    }
    
    public Dechet() {}

    
    public String getNom() {return nom;}
    public void setNom(String nom) {this.nom = nom;}
    public int getPointsPerKilo() {return pointsPerKilo;}
    public void setPointsPerKilo(int pointsPerKilo) {this.pointsPerKilo = pointsPerKilo;}
    public int getId() {return id;}
    public void setId(int id) {this.id = id;}
    
}
