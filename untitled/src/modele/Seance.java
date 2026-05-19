package modele;

import java.time.LocalDate;

public class Seance {
    private int idSeance;
    private int idCours;
    private LocalDate dateSeance;

    public Seance() {}

    public Seance(int idSeance, int idCours, LocalDate dateSeance) {
        this.idSeance = idSeance;
        this.idCours = idCours;
        this.dateSeance = dateSeance;
    }

    public int getIdSeance() { return idSeance; }
    public void setIdSeance(int idSeance) { this.idSeance = idSeance; }

    public int getIdCours() { return idCours; }
    public void setIdCours(int idCours) { this.idCours = idCours; }

    public LocalDate getDateSeance() { return dateSeance; }
    public void setDateSeance(LocalDate dateSeance) { this.dateSeance = dateSeance; }

    @Override
    public String toString() {
        return "Séance du " + dateSeance + " (cours #" + idCours + ")";
    }
}
