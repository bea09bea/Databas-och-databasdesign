package org.example.dao;

import org.example.database.LibraryDatabase;
import org.example.model.Reservation;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReservationDAO {

    public ReservationDAO() {
        // tom konstruktor
    }

    public void expiredOldReservation() {
        String sql = "UPDATE Reservation SET active = 0 WHERE expiresAt < NOW() AND active = 1";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    public boolean isReservedByOtherUser(Long userId, Long mediaId) {
        String sql = "SELECT COUNT(*) FROM Reservation WHERE mediaId = ? AND userId !=? AND active = 1 AND expiresAt > now()";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mediaId);
            ps.setLong(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return false;
    }

    public boolean isReservedByUser(Long userId, Long mediaId) {
        String sql = "SELECT COUNT(*) FROM Reservation WHERE userId = ? AND mediaId = ? AND active = 1 AND expiresAt > NOW()";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, mediaId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return false;
    }

    public void removeReservation(Long mediaId) {
        String sql = "UPDATE Reservation SET active = 0 WHERE mediaId = ?";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mediaId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    public boolean loaned(Long mediaId) {
        String sql = "SELECT COUNT(*) FROM UserMedia WHERE mediaId = ? AND activeLoan = 1";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mediaId);

            try (ResultSet rs = ps.executeQuery()) {

                //om activeLoan är NULL (matchar inte villkoret) -> COUNT blir 0 -> false
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return false;
    }

    public boolean isMediaReserved(Long mediaId) {
        String sql = "SELECT COUNT(*) FROM Reservation WHERE mediaId = ? AND active = 1";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mediaId);

            try (ResultSet rs = ps.executeQuery()) {

                //om activeLoan är NULL (matchar inte villkoret) -> COUNT blir 0 -> false
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return false;
    }

    //Reservera
    public void save(Reservation reservation) {
        String sql = "INSERT INTO Reservation(userId, mediaId, reservedAt, expiresAt, active) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, reservation.getUserId());
            ps.setLong(2, reservation.getMediaId());
            ps.setTimestamp(3, reservation.getReservedAt());
            ps.setTimestamp(4, reservation.getExpiresAt());
            ps.setBoolean(5, reservation.isActive());

            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }
}
