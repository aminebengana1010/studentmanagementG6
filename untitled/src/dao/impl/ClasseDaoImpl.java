package dao.impl;

import Database.ConnectionDB;
import dao.ClasseDao;
import modele.Classe;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClasseDaoImpl implements ClasseDao {
    @Override
    public boolean ajouter(Classe classe) throws SQLException {
        String sql = "INSERT INTO Classe (nom, filiere) VALUES (?, ?)";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, classe.getNom());
            statement.setString(2, classe.getFiliere());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Classe classe) throws SQLException {
        String sql = "UPDATE Classe SET nom = ?, filiere = ? WHERE id_classe = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, classe.getNom());
            statement.setString(2, classe.getFiliere());
            statement.setInt(3, classe.getIdClasse());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM Classe WHERE id_classe = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Classe trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM Classe WHERE id_classe = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    @Override
    public List<Classe> lister() throws SQLException {
        List<Classe> classes = new ArrayList<>();
        String sql = "SELECT * FROM Classe";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet rs = statement.executeQuery()) {
            while (rs.next()) classes.add(mapper(rs));
        }
        return classes;
    }

    private Classe mapper(ResultSet rs) throws SQLException {
        return new Classe(rs.getInt("id_classe"), rs.getString("nom"), rs.getString("filiere"));
    }
}
