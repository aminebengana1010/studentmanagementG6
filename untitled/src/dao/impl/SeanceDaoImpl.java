package dao.impl;

import Database.ConnectionDB;
import dao.SeanceDao;
import modele.Seance;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeanceDaoImpl implements SeanceDao {
    @Override
    public boolean ajouter(Seance seance) throws SQLException {
        String sql = "INSERT INTO Seance (id_cours, date_seance) VALUES (?, ?)";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, seance.getIdCours());
            statement.setDate(2, Date.valueOf(seance.getDateSeance()));
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Seance seance) throws SQLException {
        String sql = "UPDATE Seance SET id_cours = ?, date_seance = ? WHERE id_seance = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, seance.getIdCours());
            statement.setDate(2, Date.valueOf(seance.getDateSeance()));
            statement.setInt(3, seance.getIdSeance());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM Seance WHERE id_seance = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Seance trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM Seance WHERE id_seance = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    @Override
    public List<Seance> lister() throws SQLException {
        List<Seance> seances = new ArrayList<>();
        String sql = "SELECT * FROM Seance";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet rs = statement.executeQuery()) {
            while (rs.next()) seances.add(mapper(rs));
        }
        return seances;
    }

    private Seance mapper(ResultSet rs) throws SQLException {
        return new Seance(rs.getInt("id_seance"), rs.getInt("id_cours"), rs.getDate("date_seance").toLocalDate());
    }
}
