package dao.impl;

import Database.ConnectionDB;
import dao.NotificationDao;
import modele.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDaoImpl implements NotificationDao {
    @Override
    public boolean ajouter(Notification notification) throws SQLException {
        String sql = "INSERT INTO Notification (id_etudiant, message) VALUES (?, ?)";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, notification.getIdEtudiant());
            statement.setString(2, notification.getMessage());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Notification notification) throws SQLException {
        String sql = "UPDATE Notification SET id_etudiant = ?, message = ? WHERE id_notification = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, notification.getIdEtudiant());
            statement.setString(2, notification.getMessage());
            statement.setInt(3, notification.getIdNotification());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        String sql = "DELETE FROM Notification WHERE id_notification = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public Notification trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM Notification WHERE id_notification = ?";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    @Override
    public List<Notification> lister() throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM Notification";
        try (Connection connection = ConnectionDB.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet rs = statement.executeQuery()) {
            while (rs.next()) notifications.add(mapper(rs));
        }
        return notifications;
    }

    private Notification mapper(ResultSet rs) throws SQLException {
        return new Notification(rs.getInt("id_notification"), rs.getInt("id_etudiant"), rs.getString("message"));
    }
}
