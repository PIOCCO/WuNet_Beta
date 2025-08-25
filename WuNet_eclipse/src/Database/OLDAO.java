package Database;

import static app.Main.DB_URL;
import models.OL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OLDAO {

    // Initialize OL table in Wunet.db
    public static void initDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS ols (" +
                    "numeroOL TEXT PRIMARY KEY," +
                    "client TEXT," +
                    "dateCommande TEXT," +
                    "etat TEXT" +
                    ")";
            stmt.execute(sql);
            System.out.println("OL table created or already exists.");

        } catch (SQLException e) {
            System.err.println("Failed to create OL table: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Insert or update OL
    public static boolean saveOL(OL ol) {
        String sql = "INSERT OR REPLACE INTO ols(numeroOL, client, dateCommande, etat) VALUES(?,?,?,?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, ol.getNumeroOL());
            pstmt.setString(2, ol.getClient());
            pstmt.setString(3, ol.getDateCommande());
            pstmt.setString(4, ol.getEtat());

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all OLs
    public static List<OL> getAllOLs() {
        List<OL> olList = new ArrayList<>();
        String sql = "SELECT * FROM ols";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                OL ol = new OL(
                        rs.getString("numeroOL"),
                        rs.getString("client"),
                        rs.getString("dateCommande"),
                        rs.getString("etat")
                );
                olList.add(ol);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return olList;
    }

    // Delete OL
    public static boolean deleteOL(String numeroOL) {
        String sql = "DELETE FROM ols WHERE numeroOL=?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, numeroOL);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
