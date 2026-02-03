package org.example.database;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

//Använd rätt databas med database.properties

public class LibraryDatabase {
    private static Connection db = null;
    private LibraryDatabase() {}

    public static Connection getConnection() {
        if (db != null) {
            try {
                if (!db.isClosed()) return db;
            } catch (SQLException e) {

            }
        }

        String username = "";
        String password = "";
        String host = "";
        String port = "";
        String database = "";

        Properties props = new Properties();
        try (InputStream input = LibraryDatabase.class.getResourceAsStream("/database.properties")) {
            props.load(input);
            username = props.getProperty("db.username");
            password = props.getProperty("db.password");
            host = props.getProperty("db.host");
            port = props.getProperty("db.port");
            database = props.getProperty("db.name");
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }

        try {
            String url = "jdbc:mysql://" + host + (port.isBlank() ? "" : ":" + port);
            url += (database.isBlank() ? "/" : "/" + database + "?useSSL=false");

            db = DriverManager.getConnection(url,username,password);

        } catch (SQLException ex) {
            SQLExceptionPrint(ex, true);
            return null;
        }
        return db;
    }

    static void SQLExceptionPrint(SQLException sqle, Boolean printStackTrace) {
        while (sqle != null) {
            System.out.println("\n---SQLException Caught---\n");
            System.out.println("SQLState: " + (sqle).getSQLState());
            System.out.println("Severity: " + (sqle).getErrorCode());
            System.out.println("Message: " + (sqle).getMessage());
            if(printStackTrace)  sqle.printStackTrace();
            sqle = sqle.getNextException();
        }
    }
}
