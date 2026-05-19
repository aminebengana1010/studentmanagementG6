package dao.impl;

import Database.ConnectionDB;
import dao.EtudiantDao;
import modele.Etudiant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDaoImpl implements EtudiantDao {
    @Override
    public boolean ajouter(Etudiant etudiant) throws SQLException {
        String sql = "INSERT INTO Etudiant (nom, prenom, email, code_etudiant, id_classe) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, etudiant.getNom());
            statement.setString(2, etudiant.getPrenom());
            statement.setString(3, etudiant.getEmail());
            statement.setString(4, etudiant.getCodeEtudiant());
            statement.setInt(5, etudiant.getIdClasse());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Etudiant etudiant) throws SQLException {
        String sql = "UPDATE Etudiant SET nom = ?, prenom = ?, email = ?, code_etudiant = ?, id_classe = ? WHERE id_etudiant = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, etudiant.getNom());
            statement.setString(2, etudiant.getPrenom());
            statement.setString(3, etudiant.getEmail());
            statement.setString(4, etudiant.getCodeEtudiant());
            statement.setInt(5, etudiant.getIdClasse());
            statement.setInt(6, etudiant.getIdEtudiant());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM Etudiant WHERE id_etudiant = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Etudiant trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM Etudiant WHERE id_etudiant = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    @Override
    public List<Etudiant> lister() throws SQLException {
        List<Etudiant> etudiants = new ArrayList<>();
        String sql = "SELECT * FROM Etudiant";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet rs = statement.executeQuery()) {
            while (rs.next()) etudiants.add(mapper(rs));
        }
        return etudiants;
    }

    private Etudiant mapper(ResultSet rs) throws SQLException {
        return new Etudiant(rs.getInt("id_etudiant"), rs.getString("nom"), rs.getString("prenom"), rs.getString("email"), rs.getString("code_etudiant"), rs.getInt("id_classe"));
    }
}
