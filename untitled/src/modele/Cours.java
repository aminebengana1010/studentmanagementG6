package modele;

public class Cours {
    private int idCours;
    private String nom;
    private String jour;
    private String heure;
    private int idClasse;
    private int idProfesseur;

    public Cours() {}

    public Cours(int idCours, String nom, String jour, String heure, int idClasse, int idProfesseur) {
        this.idCours = idCours;
        this.nom = nom;
        this.jour = jour;
        this.heure = heure;
        this.idClasse = idClasse;
        this.idProfesseur = idProfesseur;
    }

    public int getIdCours() { return idCours; }
    public void setIdCours(int idCours) { this.idCours = idCours; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getJour() { return jour; }
    public void setJour(String jour) { this.jour = jour; }

    public String getHeure() { return heure; }
    public void setHeure(String heure) { this.heure = heure; }

    public int getIdClasse() { return idClasse; }
    public void setIdClasse(int idClasse) { this.idClasse = idClasse; }

    public int getIdProfesseur() { return idProfesseur; }
    public void setIdProfesseur(int idProfesseur) { this.idProfesseur = idProfesseur; }

    @Override
    public String toString() {
        return nom + " (" + jour + " " + heure + ")";
    }
}
