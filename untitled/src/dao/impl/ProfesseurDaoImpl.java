package dao.impl;

import Database.ConnectionDB;
import dao.ProfesseurDao;
import modele.Professeur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProfesseurDaoImpl implements ProfesseurDao {
    @Override
    public boolean ajouter(Professeur professeur) throws SQLException {
        String sql = "INSERT INTO Professeur (nom, prenom, email, mot_de_passe, est_admin) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, professeur.getNom());
            statement.setString(2, professeur.getPrenom());
            statement.setString(3, professeur.getEmail());
            statement.setString(4, professeur.getMotDePasse());
            statement.setBoolean(5, professeur.isEstAdmin());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Professeur professeur) throws SQLException {
        String sql = "UPDATE Professeur SET nom = ?, prenom = ?, email = ?, mot_de_passe = ?, est_admin = ? WHERE id_professeur = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, professeur.getNom());
            statement.setString(2, professeur.getPrenom());
            statement.setString(3, professeur.getEmail());
            statement.setString(4, professeur.getMotDePasse());
            statement.setBoolean(5, professeur.isEstAdmin());
            statement.setInt(6, professeur.getIdProfesseur());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM Professeur WHERE id_professeur = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Professeur trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM Professeur WHERE id_professeur = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    @Override
    public List<Professeur> lister() throws SQLException {
        List<Professeur> professeurs = new ArrayList<>();
        String sql = "SELECT * FROM Professeur";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet rs = statement.executeQuery()) {
            while (rs.next()) professeurs.add(mapper(rs));
        }
        return professeurs;
    }

    private Professeur mapper(ResultSet rs) throws SQLException {
        return new Professeur(rs.getInt("id_professeur"), rs.getString("nom"), rs.getString("prenom"), rs.getString("email"), rs.getString("mot_de_passe"), rs.getBoolean("est_admin"));
    }
}
