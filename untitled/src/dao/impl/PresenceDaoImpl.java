package dao.impl;

import Database.ConnectionDB;
import dao.PresenceDao;
import modele.Presence;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PresenceDaoImpl implements PresenceDao {
    @Override
    public boolean ajouter(Presence presence) throws SQLException {
        String sql = "INSERT INTO Presence (id_etudiant, id_seance, statut) VALUES (?, ?, ?)";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, presence.getIdEtudiant());
            statement.setInt(2, presence.getIdSeance());
            statement.setString(3, presence.getStatut());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Presence presence) throws SQLException {
        String sql = "UPDATE Presence SET id_etudiant = ?, id_seance = ?, statut = ? WHERE id_presence = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, presence.getIdEtudiant());
            statement.setInt(2, presence.getIdSeance());
            statement.setString(3, presence.getStatut());
            statement.setInt(4, presence.getIdPresence());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM Presence WHERE id_presence = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Presence trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM Presence WHERE id_presence = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    @Override
    public List<Presence> lister() throws SQLException {
        List<Presence> presences = new ArrayList<>();
        String sql = "SELECT * FROM Presence";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet rs = statement.executeQuery()) {
            while (rs.next()) presences.add(mapper(rs));
        }
        return presences;
    }

    private Presence mapper(ResultSet rs) throws SQLException {
        return new Presence(rs.getInt("id_presence"), rs.getInt("id_etudiant"), rs.getInt("id_seance"), rs.getString("statut"));
    }
}
