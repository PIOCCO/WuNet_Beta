package Database;

import models.Article;
import models.Commande;

import static app.Main.DB_URL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    // --- Create tables if not exist ---
    static {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            // Commandes table
            String sqlCommande = "CREATE TABLE IF NOT EXISTS commandes (" +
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
            stmt.execute(sqlCommande);

            // Junction table between commande and article
            String sqlLink = "CREATE TABLE IF NOT EXISTS commande_article (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "commande_id TEXT NOT NULL, " +
                    "article_id INTEGER NOT NULL, " +
                    "quantite INTEGER NOT NULL DEFAULT 1, " +
                    "FOREIGN KEY (commande_id) REFERENCES commandes(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE, " +
                    "UNIQUE(commande_id, article_id))";
            stmt.execute(sqlLink);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Save or update a commande ---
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

    // --- Delete commande by ID ---
    public static void delete(String id) throws SQLException {
        String sql = "DELETE FROM commandes WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }

    // --- Get all commandes ---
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

    // --- Add article to commande ---
    public static void addArticleToCommande(int commandeId, int articleId, int quantite) {
        String sql = "INSERT OR IGNORE INTO commande_article (commande_id, article_id, quantite) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, commandeId);
            pstmt.setInt(2, articleId);
            pstmt.setInt(3, quantite);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Remove article from commande ---
    public static void removeArticleFromCommande(int commandeId, int articleId) {
        String sql = "DELETE FROM commande_article WHERE commande_id = ? AND article_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, commandeId);
            pstmt.setInt(2, articleId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Get all articles linked to a commande ---
    public static List<Article> getArticlesForCommande(int commandeId) {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT a.id, a.designationSuccincte, a.nomenclature, a.uniteDistribution, ca.quantite " +
                     "FROM articles a " +
                     "JOIN commande_article ca ON a.id = ca.article_id " +
                     "WHERE ca.commande_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, commandeId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Article article = new Article(
                        rs.getInt("id"),
                        rs.getString("designationSuccincte"),
                        rs.getString("nomenclature"),
                        rs.getString("uniteDistribution")
                );
                // you can extend Article to hold quantite if needed
                articles.add(article);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return articles;
    }
}
