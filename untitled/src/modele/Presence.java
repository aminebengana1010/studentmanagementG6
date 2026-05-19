package modele;

public class Presence {
    private int idPresence;
    private int idEtudiant;
    private int idSeance;
    private String statut; // Present | Absent | Retard | Justifie

    public Presence() {}

    public Presence(int idPresence, int idEtudiant, int idSeance, String statut) {
        this.idPresence = idPresence;
        this.idEtudiant = idEtudiant;
        this.idSeance = idSeance;
        this.statut = statut;
    }

    public int getIdPresence() { return idPresence; }
    public void setIdPresence(int idPresence) { this.idPresence = idPresence; }

    public int getIdEtudiant() { return idEtudiant; }
    public void setIdEtudiant(int idEtudiant) { this.idEtudiant = idEtudiant; }

    public int getIdSeance() { return idSeance; }
    public void setIdSeance(int idSeance) { this.idSeance = idSeance; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String toString() {
        return "Etudiant #" + idEtudiant + " - Séance #" + idSeance + " : " + statut;
    }
}
