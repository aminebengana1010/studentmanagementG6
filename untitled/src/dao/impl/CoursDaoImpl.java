package dao.impl;

import Database.ConnectionDB;
import dao.CoursDao;
import modele.Cours;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursDaoImpl implements CoursDao {
    @Override
    public boolean ajouter(Cours cours) throws SQLException {
        String sql = "INSERT INTO Cours (nom, jour, heure, id_classe, id_professeur) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cours.getNom());
            statement.setString(2, cours.getJour());
            statement.setString(3, cours.getHeure());
            statement.setInt(4, cours.getIdClasse());
            statement.setInt(5, cours.getIdProfesseur());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Cours cours) throws SQLException {
        String sql = "UPDATE Cours SET nom = ?, jour = ?, heure = ?, id_classe = ?, id_professeur = ? WHERE id_cours = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cours.getNom());
            statement.setString(2, cours.getJour());
            statement.setString(3, cours.getHeure());
            statement.setInt(4, cours.getIdClasse());
            statement.setInt(5, cours.getIdProfesseur());
            statement.setInt(6, cours.getIdCours());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM Cours WHERE id_cours = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Cours trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM Cours WHERE id_cours = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    @Override
    public List<Cours> lister() throws SQLException {
        List<Cours> cours = new ArrayList<>();
        String sql = "SELECT * FROM Cours";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet rs = statement.executeQuery()) {
            while (rs.next()) cours.add(mapper(rs));
        }
        return cours;
    }

    private Cours mapper(ResultSet rs) throws SQLException {
        return new Cours(rs.getInt("id_cours"), rs.getString("nom"), rs.getString("jour"), rs.getString("heure"), rs.getInt("id_classe"), rs.getInt("id_professeur"));
    }
}
