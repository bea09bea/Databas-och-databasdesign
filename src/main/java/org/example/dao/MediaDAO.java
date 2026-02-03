package org.example.dao;
import org.example.model.Join;
import org.example.model.Media;
import org.example.database.LibraryDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MediaDAO {
    public MediaDAO() {
        // tom konstruktor
    }

    public void statusReserved(Long mediaId) {
        String sql = "UPDATE Media SET status = 'Reserved' WHERE id = ?";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, mediaId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    //uppdaterar status till unavailable i Media
    public void statusBorrow(Long mediaId) {
        String sql = "UPDATE Media SET status = 'Unavailable' WHERE id = ?";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, mediaId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    //uppdaterar status till available
    public void statusReturn(Long mediaId) {
        String sql = "UPDATE Media m JOIN UserMedia um ON um.mediaId = m.id SET m.status = 'Available' WHERE um.returnDate IS NOT NULL AND m.id = ?";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mediaId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    //hämta info om media som användare nuvarande lånar
    public List<Join> inventory(Long userId) {
        List<Join> mediaList = new ArrayList<>();

        //JOIN data från Media & userMedia
        //om returnDate IS NULL = då lånar användaren den
        //om mediaId har returnDate null -> hämta dess info

        //ORDER BY m.title ASC
        String sql = "SELECT m.id,m.title,m.genre,m.creator,m.mediaType,um.deadline FROM Media m LEFT JOIN UserMedia um ON m.id = um.mediaId WHERE um.userId = ? AND um.returnDate IS NULL ORDER BY m.title ASC";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);


            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mediaList.add(new Join(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("genre"),
                            rs.getString("creator"),
                            rs.getString("mediaType"),
                            rs.getDate("deadline")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mediaList;
    }

    //hämta all data från Media tabellen
    public List<Media> getAllMedia() {
        List<Media> mediaList = new ArrayList<>();
        String sql = "SELECT id, title, genre, creator, status, mediaType FROM Media";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                mediaList.add(new Media(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getString("creator"),
                        rs.getString("status"),
                        rs.getString("mediaType")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mediaList;
    }

    //hämta data om media med id
    public Media getMediaById(Long mediaId) {
        String sql = "SELECT id, title, genre, creator, status, mediaType FROM Media WHERE id = ?";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mediaId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Media(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("genre"),
                            rs.getString("creator"),
                            rs.getString("status"),
                            rs.getString("mediaType")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

