package org.example.dao;
import org.example.model.Join;
import org.example.model.UserMedia;
import org.example.database.LibraryDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserMediaDAO {
    public UserMediaDAO() {
        // tom konstruktor
    }

    //Används för att användare inte ska kunna returnera media som den inte lånar
    //om activeLoan är NULL -> return false
    public boolean active(Long userId, Long mediaId) {
        String sql = "SELECT COUNT(*) FROM UserMedia WHERE userId = ? AND mediaId = ? AND activeLoan IS NOT NULL";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, mediaId);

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

    //Används för feedback "Unavailable, borrow something else"
    public boolean isMediaAvailable(Long mediaId) {
        //returnDate är NULL = inte ledig ("Unavailable")

        String sql = "SELECT 1 FROM UserMedia WHERE mediaId = ? AND returnDate IS NULL";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mediaId);

            try (ResultSet rs = ps.executeQuery()) {
                return !rs.next();
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    //hämta data för användarens historik
    public List<Join> history(Long userId) {
        String sql = "SELECT m.id,m.title,um.borrowDate,um.returnDate,um.deadline FROM Media m LEFT JOIN UserMedia um ON m.id = um.mediaId WHERE um.userId = ? AND um.returnDate IS NOT NULL";
        List<Join> mediaList = new ArrayList<>();

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    mediaList.add(new Join(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getDate("borrowDate"),
                            rs.getDate("returnDate"),
                            rs.getDate("deadline")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mediaList;
    }

    //uppdaterar returnDate i UserMedia med dagens datum vid återlämning av media
    public void returnDate(Long mediaId) {
        String sql = "UPDATE UserMedia SET returnDate = CURDATE() WHERE mediaId = ? AND returnDate IS NULL";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, mediaId);
                ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    //Uppdaterar deadline i UserMedia med dagens datum inkluderat intervall beroende på antalet dagar
    public void deadline(Long mediaId, int days) {
        String sql = "UPDATE UserMedia SET deadline = DATE_ADD(CURDATE(), INTERVAL ? DAY) WHERE mediaId = ?";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            ps.setLong(2, mediaId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    //låna bok - uppdaterar UserMedia
    public UserMedia borrow(Long userId, Long mediaId) {
        String sql = "INSERT INTO UserMedia (userId, mediaId, borrowDate) VALUES (?,?,NOW())";

        try (Connection conn = LibraryDatabase.getConnection()) {
            //inget sparas automatiskt än - transaktion
            conn.setAutoCommit(false);

             try(PreparedStatement ps = conn.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                 ps.setLong(1, userId);
                 ps.setLong(2, mediaId);

                 //skapar ny rad i tabell UserMedia
                 ps.executeUpdate();

                 try(ResultSet rs = ps.getGeneratedKeys()) {
                     if (rs.next()) {
                         long id = rs.getLong(1);

                         //spara allt som gjorts i transaktionen
                         conn.commit();

                         //fyller värde i tabell
                         UserMedia update = new UserMedia();
                         update.setId(id);
                         update.setUserId(userId);
                         update.setMediaId(mediaId);
                         return update;
                     }
                 }
             } catch (SQLException ex) {
                 //Om något går fel -> återställ allt som gjorts i transaktionen
                 conn.rollback();
                 throw ex;
             }
        } catch (SQLException e) {
            if (e.getMessage().toLowerCase().contains("ux_media_active_loan")) {
                throw new IllegalStateException("Multiple users can not borrow same media");
            }
            throw new RuntimeException(e);
        }
        return null;
    }
}
