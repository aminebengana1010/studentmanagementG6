package modele;

public class Classe {
    private int idClasse;
    private String nom;
    private String filiere;

    public Classe() {}

    public Classe(int idClasse, String nom, String filiere) {
        this.idClasse = idClasse;
        this.nom = nom;
        this.filiere = filiere;
    }

    public int getIdClasse() { return idClasse; }
    public void setIdClasse(int idClasse) { this.idClasse = idClasse; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }

    @Override
    public String toString() {
        return nom + " - " + filiere;
    }
}
