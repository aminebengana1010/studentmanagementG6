package dao;

import java.sql.SQLException;
import java.util.List;

public interface Dao<T> {
    boolean ajouter(T objet) throws SQLException;
    boolean modifier(T objet) throws SQLException;
    boolean supprimer(int id) throws SQLException;
    T trouverParId(int id) throws SQLException;
    List<T> lister() throws SQLException;
}
