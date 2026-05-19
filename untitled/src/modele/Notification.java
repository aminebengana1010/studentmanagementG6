package modele;

public class Notification {
    private int idNotification;
    private int idEtudiant;
    private String message;

    public Notification() {}

    public Notification(int idNotification, int idEtudiant, String message) {
        this.idNotification = idNotification;
        this.idEtudiant = idEtudiant;
        this.message = message;
    }

    public int getIdNotification() { return idNotification; }
    public void setIdNotification(int idNotification) { this.idNotification = idNotification; }

    public int getIdEtudiant() { return idEtudiant; }
    public void setIdEtudiant(int idEtudiant) { this.idEtudiant = idEtudiant; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    @Override
    public String toString() {
        return "Notification #" + idNotification + " -> Etudiant #" + idEtudiant + " : " + message;
    }
}
