# Explication des packages `Database`, `modele`, `dao`

Had README ghadi yشرح projet b **darija** m3a **mots-clés en français** bach tfhem structure dyal code mzyan.

---

## 1. Package `Database`

Had package kayهتم b **connexion à la base de données** w **initialisation**.

### Fichier: `src/Database/ConnectionDB.java`

```java
package Database;
```
- hna kayt3araf **package** smitou `Database`.
- `package` = dossier logique li kayjma3 classes 3andhom nafs rôle.

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
```
- `import` = kanjibou classes men library khra bach نستعملوهم.
- `Connection` = objet dyal **connexion** m3a base de données.
- `DriverManager` = kayفتح **connexion JDBC**.
- `SQLException` = **exception SQL** ila wa93 chi mochkil f base.

```java
public class ConnectionDB {
```
- hadi **class** smitha `ConnectionDB`.
- rôle dyalha: t3ti l projet connexion m3a SQL Server.

```java
    private static String URL  = "jdbc:sqlserver://localhost:1433;databaseName=schoolmanagement;Encrypt=True;TrustServerCertificate=True;";
```
- `private` = variable khass ghir dakhel class.
- `static` = variable mchaarka bin ga3 les objets.
- `URL` = **adresse de connexion** l SQL Server.
- `localhost:1433` = serveur local f port 1433.
- `databaseName=schoolmanagement` = smit base de données.
- `Encrypt=True` = connexion chiffrée.
- `TrustServerCertificate=True` = kayقبل certificat local bla verification m3a autorité externe.

```java
    private static String USER = "sa";
    private static String PASSWORD = "sa";
```
- `USER` = **nom d'utilisateur**.
- `PASSWORD` = **mot de passe**.
- hado credentials dyal accès l base.

```java
    public static Connection getConnection() throws SQLException {
```
- `public` = méthode ممكن تتنادى men classes khra.
- `static` = ma7tajinch ncreyiw objet bach نستعملوها.
- `Connection` = type li ghadi ترجع.
- `getConnection()` = méthode bash njibou connexion.
- `throws SQLException` = ila wa93 error SQL, méthode ghadi ترمي exception.

```java
        return DriverManager.getConnection(URL, USER, PASSWORD);
```
- hna kayt7ell **connexion JDBC** b URL + user + password.
- `return` = katrj3 l connexion l li 3ayat 3liha.

```java
    }
    public void closeConnection(Connection connection) throws SQLException {
```
- hadi méthode bash tsed **connexion**.
- maشي `static`, yani khas objet men `ConnectionDB` ila bghina نستعملوها.

```java
        if(connection != null) connection.close();
```
- `if(connection != null)` = kayتأكد belli connexion kayna.
- `close()` = kayسد connexion bach maيبقاش resource ma7bous.

```java
    }
}
```
- sdalna méthode w class.

### Fichier: `src/Database/DataSeeder.java`

```java
package Database;
```
- had file ta howa dakhel package `Database`.

```java
import dao.impl.*;
import modele.*;
```
- kayimporti ga3 classes men `dao.impl` w `modele`.
- `dao.impl` = **implémentation DAO**.
- `modele` = **entités métier**.

```java
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
```
- `SQLException` = gestion erreurs SQL.
- `LocalDate` = type date.
- `List` = collection dyal éléments.
- mola7ada: `LocalDate` مستورد walakin hna ma baynach مستعمل f had file.

```java
public class DataSeeder {
```
- class smitha `DataSeeder`.
- b normalement `seeder` kayعni kay3amer DB b données de test/initiales.

```java
    public static void seedData() throws SQLException {
```
- méthode statique smitha `seedData`.
- `void` = ma katرجع walo.
- hiya li katsift logique dyal initialisation.

```java
        ClasseDaoImpl classeDao = new ClasseDaoImpl();
```
- hna kayn **objet DAO** dyal `Classe`.
- DAO = couche li كتتعامل m3a base de données.

```java
        // Pas de seed supplémentaire - utilise les données existantes
```
- commentaire kaygol ma kayn ta remplissage jdid.
- projet kayستعمل données li déjà kaynin.

```java
        System.out.println("[SEED] Database ready. Existing data:");
```
- affiche message f console.
- kayبين belli DB wajda.

```java
        List<Classe> classes = classeDao.lister();
```
- kayجيب **liste des classes** men DB.
- `lister()` = méthode CRUD bach nعرضو ga3 records.

```java
        System.out.println("  Classes: " + classes.size());
```
- kayaffichi ch7al men classe kayna.
- `size()` = nombre d'éléments.

```java
        EtudiantDaoImpl etudiantDao = new EtudiantDaoImpl();
        System.out.println("  Etudiants: " + etudiantDao.lister().size());
```
- kaycreyi DAO dyal étudiants.
- kayحسب nombre dyal étudiants.

```java
        ProfesseurDaoImpl profDao = new ProfesseurDaoImpl();
        System.out.println("  Professeurs: " + profDao.lister().size());
```
- nafs lfikra dyal professeurs.

```java
        CoursDaoImpl coursDao = new CoursDaoImpl();
        System.out.println("  Cours: " + coursDao.lister().size());
```
- nafs lfikra dyal cours.

```java
        SeanceDaoImpl seanceDao = new SeanceDaoImpl();
        System.out.println("  Seances: " + seanceDao.lister().size());
```
- nafs lfikra dyal séances.

```java
        PresenceDaoImpl presenceDao = new PresenceDaoImpl();
        System.out.println("  Presences: " + presenceDao.lister().size());
```
- nafs lfikra dyal présences.

```java
        NotificationDaoImpl notifDao = new NotificationDaoImpl();
        System.out.println("  Notifications: " + notifDao.lister().size());
```
- nafs lfikra dyal notifications.

```java
    }
}
```
- méthode salat, class salat.

### Khoulassa `Database`
- `ConnectionDB` = kayفتح/sed **connexion**.
- `DataSeeder` = kayفحص données existantes w kayaffichi stats.

---

## 2. Package `modele`

Had package فيه **les entités métier**. Y3ni kol class katمثل table wela objet مهم f système.

### `src/modele/Classe.java`

```java
package modele;
```
- class dakhel package `modele`.

```java
public class Classe {
```
- entité `Classe` = katمثل classe f établissement.

```java
    private int idClasse;
    private String nom;
    private String filiere;
```
- `idClasse` = **identifiant** unique.
- `nom` = smit classe.
- `filiere` = spécialité / branche.

```java
    public Classe() {}
```
- **constructeur vide**.
- kayخلي Java tcreyi objet bla données au début.

```java
    public Classe(int idClasse, String nom, String filiere) {
```
- **constructeur paramétré**.
- kayعمر objet b données mn lawel.

```java
        this.idClasse = idClasse;
        this.nom = nom;
        this.filiere = filiere;
```
- `this` = kayشير l attribut dyal objet الحالي.

```java
    public int getIdClasse() { return idClasse; }
    public void setIdClasse(int idClasse) { this.idClasse = idClasse; }
```
- `getter` = kayرجع valeur.
- `setter` = kayبدل valeur.
- nafs chi l باقي attributs.

```java
    @Override
    public String toString() {
        return nom + " - " + filiere;
    }
```
- `toString()` = représentation texte dyal objet.
- ila tprintat `Classe`, ghadi تبان `nom - filiere`.

### `src/modele/Etudiant.java`
- `idEtudiant` = identifiant étudiant.
- `nom`, `prenom`, `email` = infos personnelles.
- `codeEtudiant` = code unique dyal étudiant.
- `idClasse` = **clé étrangère** vers `Classe`.
- `toString()` katرجع: `codeEtudiant - prenom nom`.

### `src/modele/Professeur.java`
- `idProfesseur` = identifiant professeur.
- `nom`, `prenom`, `email` = infos professeur.
- `motDePasse` = **authentification**.
- `estAdmin` = واش professeur admin ولا لا.
- `isEstAdmin()` = getter dyal boolean.
- `toString()` katرجع: `prenom nom (email)`.

### `src/modele/Cours.java`
- `idCours` = identifiant cours.
- `nom` = smit cours.
- `jour` = nhar dyal cours.
- `heure` = wa9t dyal cours.
- `idClasse` = classe li تابع ليها had cours.
- `idProfesseur` = professeur li kay9ari had cours.
- `toString()` katرجع format: `nom (jour heure)`.

### `src/modele/Seance.java`
- kayimporti `java.time.LocalDate` bach ykhddem b date.
- `idSeance` = identifiant séance.
- `idCours` = clé étrangère vers cours.
- `dateSeance` = date dyal séance.
- `toString()` katرجع: `Séance du date (cours #idCours)`.

### `src/modele/Presence.java`
- `idPresence` = identifiant présence.
- `idEtudiant` = étudiant concerné.
- `idSeance` = séance concernée.
- `statut` = état présence.
- commentaire kayوضح القيم الممكنة: `Present | Absent | Retard | Justifie`.
- `toString()` katبين étudiant + séance + statut.

### `src/modele/Notification.java`
- `idNotification` = identifiant notification.
- `idEtudiant` = étudiant li ghadi توصلو notification.
- `message` = contenu dyal notification.
- `toString()` katرجع texte فيه id notification + id étudiant + message.

### Khoulassa `modele`
- had package هو **représentation objet** dyal tables.
- kol class فيها:
  - attributs
  - constructeur vide
  - constructeur paramétré
  - getters/setters
  - `toString()`

---

## 3. Package `dao`

`dao` = **Data Access Object**.
Had couche هي لي كتدوز بين application w base de données.
Y3ni `modele` kayمثل données, w `dao` kayدير **CRUD** 3lihom.

CRUD =
- **Create** = ajouter
- **Read** = lire / trouver / lister
- **Update** = modifier
- **Delete** = supprimer

### Fichier: `src/dao/Dao.java`

```java
package dao;
```
- package `dao`.

```java
import java.sql.SQLException;
import java.util.List;
```
- `SQLException` = exceptions SQL.
- `List` = liste dyal résultats.

```java
public interface Dao<T> {
```
- `interface` = contrat, maشي implémentation.
- `T` = **générique**; yani nafs interface t9der tkhddem m3a ay type.

```java
    boolean ajouter(T objet) throws SQLException;
```
- méthode pour **ajout**.
- katرجع `true/false` 7sab واش نجحات.

```java
    boolean modifier(T objet) throws SQLException;
```
- méthode pour **mise à jour**.

```java
    boolean supprimer(int id) throws SQLException;
```
- méthode pour **suppression** b id.

```java
    T trouverParId(int id) throws SQLException;
```
- méthode katقلب 3la objet b id.
- katرجع objet mn type `T`.

```java
    List<T> lister() throws SQLException;
```
- méthode katرجع ga3 objets f liste.

```java
}
```
- sdat interface.

### Interfaces spécialisées

Had interfaces kamlin kayورثو men `Dao<T>`:

#### `src/dao/ClasseDao.java`
```java
public interface ClasseDao extends Dao<Classe> {
}
```
- DAO خاص b `Classe`.
- `extends` = kaywrat méthodes men interface générale.

#### `src/dao/EtudiantDao.java`
```java
public interface EtudiantDao extends Dao<Etudiant> {
}
```
- DAO خاص b `Etudiant`.

#### `src/dao/ProfesseurDao.java`
- DAO خاص b `Professeur`.

#### `src/dao/CoursDao.java`
- DAO خاص b `Cours`.

#### `src/dao/SeanceDao.java`
- DAO خاص b `Seance`.

#### `src/dao/PresenceDao.java`
- DAO خاص b `Presence`.

#### `src/dao/NotificationDao.java`
- DAO spécial b `Notification`.

هاد interfaces daba خاويين, walakin عندهم faida kbira:
- kayوضحو type bdda9a
- y9dro yzido méthodes spécifiques mn b3d
- kayفصلو **contrat** 3la **implémentation**

---

## 4. Package `dao.impl`

Had package فيه **implémentation réelle** dyal DAO, يعني hna fin kayn SQL vrai.

### Exemple détaillé: `src/dao/impl/ClasseDaoImpl.java`

```java
package dao.impl;
```
- package dyal implémentations.

```java
import Database.ConnectionDB;
import dao.ClasseDao;
import modele.Classe;
```
- kayحتاج connexion DB.
- kayطبق interface `ClasseDao`.
- kayخدم b objet `Classe`.

```java
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
```
- `java.sql.*` = tools JDBC.
- `ArrayList` / `List` = stockage résultats.

```java
public class ClasseDaoImpl implements ClasseDao {
```
- class tatطبق interface `ClasseDao`.
- `implements` = khasها توفر ga3 méthodes li f interface.

```java
    @Override
    public boolean ajouter(Classe classe) throws SQLException {
```
- implémentation méthode ajout.

```java
        String sql = "INSERT INTO Classe (nom, filiere) VALUES (?, ?)";
```
- requête **SQL INSERT**.
- `?` = paramètres dyal `PreparedStatement`.

```java
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
```
- kayفتح connexion.
- kayوجد **PreparedStatement**.
- `try (...)` = fermeture automatique des ressources.

```java
            statement.setString(1, classe.getNom());
            statement.setString(2, classe.getFiliere());
```
- kayعمر paramètres 1 و 2.
- 1 = nom, 2 = filiere.

```java
            return statement.executeUpdate() > 0;
```
- `executeUpdate()` = kayنفذ INSERT/UPDATE/DELETE.
- ila عدد lignes > 0 alors العملية نجحات.

### Méthode `modifier`
```java
String sql = "UPDATE Classe SET nom = ?, filiere = ? WHERE id_classe = ?";
```
- requête **UPDATE**.
- kayبدل nom w filiere selon id.

### Méthode `supprimer`
```java
String sql = "DELETE FROM Classe WHERE id_classe = ?";
```
- requête **DELETE** b id.

### Méthode `trouverParId`
```java
String sql = "SELECT * FROM Classe WHERE id_classe = ?";
```
- requête **SELECT** bach nجيب record wa7ed.

```java
try (ResultSet rs = statement.executeQuery()) {
    return rs.next() ? mapper(rs) : null;
}
```
- `ResultSet` = résultat dyal SELECT.
- `rs.next()` = واش كاين résultat.
- ila kayn → `mapper(rs)`.
- ila makaynch → `null`.

### Méthode `lister`
```java
List<Classe> classes = new ArrayList<>();
String sql = "SELECT * FROM Classe";
```
- kayوجد liste khawya.
- kayجيب ga3 classes.

```java
while (rs.next()) classes.add(mapper(rs));
```
- boucle 3la ga3 lignes.
- kol ligne katتحول l objet `Classe` w katزاد l liste.

### Méthode `mapper`
```java
private Classe mapper(ResultSet rs) throws SQLException {
    return new Classe(rs.getInt("id_classe"), rs.getString("nom"), rs.getString("filiere"));
}
```
- `mapper` = katحول ligne SQL l objet Java.
- hadi étape مهمة بزاف f DAO pattern.

### Exemple: `src/dao/impl/EtudiantDaoImpl.java`

Had class nafs pattern, walakin m3a table `Etudiant`:
- `INSERT INTO Etudiant ...`
- `UPDATE Etudiant ... WHERE id_etudiant = ?`
- `DELETE FROM Etudiant WHERE id_etudiant = ?`
- `SELECT * FROM Etudiant`
- `mapper(rs)` kaybni objet `Etudiant`

```java
return new Etudiant(rs.getInt("id_etudiant"), rs.getString("nom"), rs.getString("prenom"), rs.getString("email"), rs.getString("code_etudiant"), rs.getInt("id_classe"));
```
- hna kol colonne men DB katمشي l champ correspondant f objet.

### Nafs logique f باقي DAO Impl
- `ProfesseurDaoImpl` = CRUD dyal professeurs.
- `CoursDaoImpl` = CRUD dyal cours.
- `SeanceDaoImpl` = CRUD dyal séances.
- `PresenceDaoImpl` = CRUD dyal présences.
- `NotificationDaoImpl` = CRUD dyal notifications.

---

## 5. Relation bin `Database`, `modele`, `dao`

### Flow simple
1. `modele` = kayحدد **structure objet**.
2. `dao` = kayحدد **contrat CRUD**.
3. `dao.impl` = kayكتب **SQL réel**.
4. `Database.ConnectionDB` = kayعطي connexion.
5. app/API/UI kayستعمل DAO bach يتعامل m3a DB.

### Exemple concret
- bghina nzido étudiant:
  - kancreyiw objet `Etudiant`
  - kansiftou l `EtudiantDaoImpl.ajouter(...)`
  - DAO kayفتح connexion men `ConnectionDB`
  - kayنفذ `INSERT`
  - DB كتسجل données

---

## 6. Mots-clés importants

- **package** = dossier logique
- **class** = blueprint / modèle dyal objet
- **interface** = contrat
- **implémentation** = التطبيق الحقيقي
- **attribut** = propriété
- **constructeur** = méthode de création d'objet
- **getter / setter** = lecture / modification d'attribut
- **DAO** = Data Access Object
- **CRUD** = Create Read Update Delete
- **connexion** = rabt m3a base de données
- **requête SQL** = instruction SQL
- **PreparedStatement** = requête paramétrée
- **ResultSet** = résultat dyal SELECT
- **mapper** = conversion SQL → objet Java
- **clé étrangère** = relation bin tables
- **exception** = erreur قابلة للمعالجة

---

## 7. Résumé final

Had projet m9ssem b tariqa mzyana:
- `Database` → gestion dyal **connexion** w état dyal DB
- `modele` → **entités métier**
- `dao` → **contrats d’accès aux données**
- `dao.impl` → **SQL opérationnel**

Ila bghiti, n9der nzid lik f README:
- **schéma relationnel** des tables
- **explication package `api`**
- **explication package `UI`**
- **README ligne par ligne** l b9iyat fichiers ta homa
