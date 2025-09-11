package Database;

import models.CommandeArticle;
import models.Article;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommandeArticleDAO {

    private static final String DB_URL = "jdbc:sqlite:Wunet.db";

    /**
     * Add a CommandeArticle to the database.
     * Returns true if successfully added.
     */
    public static boolean addArticleToCommande(CommandeArticle ca) {
        String sql = "INSERT INTO commande_article (commande_id, article_id, quantite) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, ca.getCommandeId());
            pstmt.setInt(2, ca.getArticleId());
            pstmt.setInt(3, ca.getQuantite());
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                return false;
            }

            // Get generated id and set it in the object
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    ca.setId(keys.getInt(1));
                }
            }

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static List<Article> getArticlesForCommande(String commandeId) throws SQLException {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT a.id, a.designation_succincte, a.unite_distribution " +
                     "FROM articles a " +
                     "JOIN commande_article ca ON a.id = ca.article_id " +
                     "WHERE ca.commande_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, commandeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Article article = new Article(
                        rs.getInt("id"),
                        rs.getString("designation_succincte"),
                        rs.getString("unite_distribution")
                );
                articles.add(article);
            }
        }

        return articles;
    }


    /**
     * Optional: Get all articles linked to a specific commande.
     */
    public static ResultSet getArticlesByCommande(int commandeId) {
        String sql = "SELECT * FROM commandes_articles WHERE commande_id = ?";
        try {
            Connection conn = DriverManager.getConnection(DB_URL);
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, commandeId);
            return pstmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Optional: remove article from a commande
    public static boolean removeArticleFromCommande(int id) {
        String sql = "DELETE FROM commandes_articles WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
