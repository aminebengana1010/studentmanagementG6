package modele;

public class Etudiant {
    private int idEtudiant;
    private String nom;
    private String prenom;
    private String email;
    private String codeEtudiant;
    private int idClasse;

    public Etudiant() {}

    public Etudiant(int idEtudiant, String nom, String prenom, String email, String codeEtudiant, int idClasse) {
        this.idEtudiant = idEtudiant;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.codeEtudiant = codeEtudiant;
        this.idClasse = idClasse;
    }

    public int getIdEtudiant() { return idEtudiant; }
    public void setIdEtudiant(int idEtudiant) { this.idEtudiant = idEtudiant; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCodeEtudiant() { return codeEtudiant; }
    public void setCodeEtudiant(String codeEtudiant) { this.codeEtudiant = codeEtudiant; }

    public int getIdClasse() { return idClasse; }
    public void setIdClasse(int idClasse) { this.idClasse = idClasse; }

    @Override
    public String toString() {
        return codeEtudiant + " - " + prenom + " " + nom;
    }
}
