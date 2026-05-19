package modele;

public class Professeur {
    private int idProfesseur;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private boolean estAdmin;

    public Professeur() {}

    public Professeur(int idProfesseur, String nom, String prenom, String email, String motDePasse, boolean estAdmin) {
        this.idProfesseur = idProfesseur;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.estAdmin = estAdmin;
    }

    public int getIdProfesseur() { return idProfesseur; }
    public void setIdProfesseur(int idProfesseur) { this.idProfesseur = idProfesseur; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public boolean isEstAdmin() { return estAdmin; }
    public void setEstAdmin(boolean estAdmin) { this.estAdmin = estAdmin; }

    @Override
    public String toString() {
        return prenom + " " + nom + " (" + email + ")";
    }
}
