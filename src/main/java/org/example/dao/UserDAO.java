package org.example.dao;
import org.example.model.Join;
import org.example.model.Users;
import org.example.database.LibraryDatabase;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public UserDAO() {
        // tom konstruktor
    }

    //uppdaterar profil
    public Users updateProfile(String userName, String password, String mail, Long userId) {
        String sql = "UPDATE Users SET userName = ?, password = ?, mail = ? WHERE id = ?";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userName);

            //hasha lösenord
            String hashedPassword = BCrypt.hashpw(password,BCrypt.gensalt());
            ps.setString(2, hashedPassword);

            ps.setString(3, mail);
            ps.setLong(4, userId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return null;
    }

    //uppdaterar totalBorrowed när ändringar görs i UserMedia
    public long totalBorrowed(Long userId) {
        String sql = "UPDATE Users SET totalBorrowed = (SELECT COUNT(*) FROM UserMedia WHERE userId = ? AND returnDate is NULL) WHERE id = ?";

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

             ps.setLong(1, userId);
             ps.setLong(2, userId);

            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    //Hämta data från Users med id
    public List<Users> getUserInfo(Long userId) {
        String sql = "SELECT id, userName, password, mail, totalBorrowed FROM Users WHERE id = ?";
        List<Users> usersList = new ArrayList<>();

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usersList.add(new Users(
                            rs.getLong("id"),
                            rs.getString("userName"),
                            rs.getString("password"),
                            rs.getString("mail"),
                            rs.getLong("totalBorrowed")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return usersList;
    }

    //kolla om username & password finns i databas
    //annars felmeddelande: ogiltigt input värde, testa igen
    public Users login(String userName, String password) {
        String sql = "SELECT id, userName, password, mail, totalBorrowed FROM Users WHERE userName = ?";

        //Öppnar datatanslutning
        try (Connection conn = LibraryDatabase.getConnection();
             //Skapar ett preparedstatement
             PreparedStatement ps = conn.prepareStatement(sql)) {

            //användarens input skickas som data där ? får input-värdet
            ps.setString(1, userName);

            //Kör SELECT frågan med executeQuery
            //ResultSet returnerar tabell med rader & kolumner
            try (ResultSet rs = ps.executeQuery()) {

                //kontorllera om användaren finns genom att pekaren kollar första raden
                //returnerar true om användaren hittas
                if (rs.next()) {

                    //hämta hashat & saltat lösenord från databas
                    String hashedPassword = rs.getString("password");

                    //kolla om password input och password från databas matchar
                    if (BCrypt.checkpw(password, hashedPassword)) {

                        //returnerar User objekt från databas-värden (användaren som är inloggad)
                        //null för password för säkerhet
                        return new Users(
                                rs.getLong("id"),
                                rs.getString("userName"),
                                null,
                                rs.getString("mail"),
                                rs.getLong("totalBorrowed")
                        );
                    }
                }
            }
        } catch (SQLException e) {
           e.printStackTrace();
        }
        return null;
    }

    //skapar användare
    public int save(Users users) {
        //kontrollera att objekt users skickades in
        if (users == null) {
            throw new IllegalArgumentException("Users cannot be null");
        }

        //om users.getId() inte är null = användare finns i databas -> använd UPDATE
        //om users.getId() är null = ny användare som ska skapas -> använd INSERT
        boolean isUpdate = users.getId() != null;
        String sql;

        if (isUpdate) {
            sql = "UPDATE Users SET userName = ?, password = ?, mail = ? WHERE id = ?";
        } else {
            sql = "INSERT INTO Users(userName, password, mail) VALUES (?, ?, ?)";
        }

        try (Connection conn = LibraryDatabase.getConnection();
             PreparedStatement ps = isUpdate
                     ? conn.prepareStatement(sql)
                     : conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, users.getUserName());

            //hash + salt password
            String hashedPassword = BCrypt.hashpw(users.getPassword(),BCrypt.gensalt());
            ps.setString(2, hashedPassword);

            ps.setString(3, users.getMail());

            if (isUpdate) {
                ps.setLong(4, users.getId());
            }

            int rows = ps.executeUpdate();

            //Om ny användare skapades
            if (rows > 0 && !isUpdate){
                System.out.println("New user created successfully!");
            }

            // Hämta genererat ID vid INSERT
            if (!isUpdate) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        users.setId(rs.getLong(1));
                    }
                }
            }
            return rows;

        } catch (SQLException e) {
            //Om det är dubbletter av userName
            if (e.getMessage().toLowerCase().contains("unique") ||
                    e.getMessage().toLowerCase().contains("duplicate")) {
                System.out.println("Username already exists, please choose another one");
            } else {
                e.printStackTrace();
            }
            return 0;
        }
    }
}
