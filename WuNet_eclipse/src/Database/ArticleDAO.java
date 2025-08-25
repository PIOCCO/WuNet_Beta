package Database;

import models.Article;

import static app.Main.DB_URL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArticleDAO {

    // Ensure table exists automatically when class is loaded
	static {
	    try (Connection conn = DriverManager.getConnection(DB_URL);
	         Statement stmt = conn.createStatement()) {

	        // Create table only if it doesn't exist
	        String sql = "CREATE TABLE IF NOT EXISTS articles (" +
	                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
	                "designationSuccincte TEXT NOT NULL, " +
	                "nomenclature TEXT NOT NULL, " +
	                "uniteDistribution TEXT NOT NULL" +
	                ")";
	        stmt.execute(sql);

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}


	public static boolean saveArticle(Article article) {
	    if (article.getId() == 0) {
	        // INSERT
	        String sql = "INSERT INTO articles(designationSuccincte, nomenclature, uniteDistribution) VALUES(?, ?, ?)";
	        try (Connection conn = DriverManager.getConnection(DB_URL);
	             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

	            pstmt.setString(1, article.getDesignationSuccincte());
	            pstmt.setString(2, article.getNomenclature());
	            pstmt.setString(3, article.getUniteDistribution());
	            pstmt.executeUpdate();

	            ResultSet keys = pstmt.getGeneratedKeys();
	            if (keys.next()) {
	                article.setId(keys.getInt(1));
	            }
	            return true;

	        } catch (SQLException e) {
	            e.printStackTrace();
	            return false;
	        }
	    } else {
	        // UPDATE existing article
	        String sql = "UPDATE articles SET designationSuccincte=?, nomenclature=?, uniteDistribution=? WHERE id=?";
	        try (Connection conn = DriverManager.getConnection(DB_URL);
	             PreparedStatement pstmt = conn.prepareStatement(sql)) {

	            pstmt.setString(1, article.getDesignationSuccincte());
	            pstmt.setString(2, article.getNomenclature());
	            pstmt.setString(3, article.getUniteDistribution());
	            pstmt.setInt(4, article.getId());

	            int affectedRows = pstmt.executeUpdate();
	            return affectedRows > 0;

	        } catch (SQLException e) {
	            e.printStackTrace();
	            return false;
	        }
	    }
	}

    // Fetch all articles
    public static List<Article> getAllArticles() {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM articles";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Article article = new Article(
                        rs.getInt("id"),
                        rs.getString("designationSuccincte"),
                        rs.getString("nomenclature"),
                        rs.getString("uniteDistribution")
                );
                articles.add(article);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return articles;
    }

    // Fetch single article by ID
    public static Article getArticleById(int id) {
        String sql = "SELECT * FROM articles WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Article(
                        rs.getInt("id"),
                        rs.getString("designationSuccincte"),
                        rs.getString("nomenclature"),
                        rs.getString("uniteDistribution")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Delete an article by ID
    public static boolean deleteArticle(int id) {
        String sql = "DELETE FROM articles WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
