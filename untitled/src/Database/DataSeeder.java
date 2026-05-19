package Database;

import dao.impl.*;
import modele.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DataSeeder {
    public static void seedData() throws SQLException {
        ClasseDaoImpl classeDao = new ClasseDaoImpl();
        // Pas de seed supplémentaire - utilise les données existantes
        System.out.println("[SEED] Database ready. Existing data:");

        List<Classe> classes = classeDao.lister();
        System.out.println("  Classes: " + classes.size());

        EtudiantDaoImpl etudiantDao = new EtudiantDaoImpl();
        System.out.println("  Etudiants: " + etudiantDao.lister().size());

        ProfesseurDaoImpl profDao = new ProfesseurDaoImpl();
        System.out.println("  Professeurs: " + profDao.lister().size());

        CoursDaoImpl coursDao = new CoursDaoImpl();
        System.out.println("  Cours: " + coursDao.lister().size());

        SeanceDaoImpl seanceDao = new SeanceDaoImpl();
        System.out.println("  Seances: " + seanceDao.lister().size());

        PresenceDaoImpl presenceDao = new PresenceDaoImpl();
        System.out.println("  Presences: " + presenceDao.lister().size());

        NotificationDaoImpl notifDao = new NotificationDaoImpl();
        System.out.println("  Notifications: " + notifDao.lister().size());
    }
}
