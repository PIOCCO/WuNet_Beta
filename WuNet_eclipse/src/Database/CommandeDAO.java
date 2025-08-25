package Database;

import models.Commande;

import static app.Main.DB_URL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    // Ensure table exists
    static {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS commandes (" +
                    "id TEXT PRIMARY KEY, " +
                    "fournisseur TEXT, " +
                    "montant REAL, " +
                    "statut TEXT, " +
                    "type TEXT, " +
                    "designation TEXT, " +
                    "uniteAchat TEXT, " +
                    "direction TEXT, " +
                    "delaiPar TEXT, " +
                    "observation TEXT)";
            stmt.execute(sql);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void save(Commande cmd) throws SQLException {
        String sql = "INSERT OR REPLACE INTO commandes " +
                "(id, fournisseur, montant, statut, type, designation, uniteAchat, direction, delaiPar, observation) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cmd.getId());
            pstmt.setString(2, cmd.getFournisseur());
            pstmt.setDouble(3, cmd.getMontant());
            pstmt.setString(4, cmd.getStatut());
            pstmt.setString(5, cmd.getType());
            pstmt.setString(6, cmd.getDesignation());
            pstmt.setString(7, cmd.getUniteAchat());
            pstmt.setString(8, cmd.getDirection());
            pstmt.setString(9, cmd.getDelaiPar());
            pstmt.setString(10, cmd.getObservation());

            pstmt.executeUpdate();
        }
    }

    // Fetch all commandes as List<Commande>
    public static List<Commande> getAllCommandes() throws SQLException {
        List<Commande> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commandes";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Commande cmd = new Commande(
                        rs.getString("id"),
                        rs.getString("fournisseur"),
                        rs.getDouble("montant"),
                        rs.getString("statut"),
                        rs.getString("type"),
                        rs.getString("designation"),
                        rs.getString("uniteAchat"),
                        rs.getString("direction"),
                        rs.getString("delaiPar"),
                        rs.getString("observation")
                );
                commandes.add(cmd);
            }
        }
        return commandes;
    }

    // Delete a commande by ID
    public static void delete(String id) throws SQLException {
        String sql = "DELETE FROM commandes WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }
}
