package models;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class CommandeArticle {
    private final IntegerProperty id;
    private final IntegerProperty commandeId;
    private final IntegerProperty articleId;
    private final IntegerProperty quantite;

    public CommandeArticle(int id, int commandeId, int articleId, int quantite) {
        this.id = new SimpleIntegerProperty(id);
        this.commandeId = new SimpleIntegerProperty(commandeId);
        this.articleId = new SimpleIntegerProperty(articleId);
        this.quantite = new SimpleIntegerProperty(quantite);
    }

    // --- ID ---
    public int getId() {
        return id.get();
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public IntegerProperty idProperty() {
        return id;
    }

    // --- Commande ID ---
    public int getCommandeId() {
        return commandeId.get();
    }

    public void setCommandeId(int commandeId) {
        this.commandeId.set(commandeId);
    }

    public IntegerProperty commandeIdProperty() {
        return commandeId;
    }

    // --- Article ID ---
    public int getArticleId() {
        return articleId.get();
    }

    public void setArticleId(int articleId) {
        this.articleId.set(articleId);
    }

    public IntegerProperty articleIdProperty() {
        return articleId;
    }

    // --- Quantité ---
    public int getQuantite() {
        return quantite.get();
    }

    public void setQuantite(int quantite) {
        this.quantite.set(quantite);
    }

    public IntegerProperty quantiteProperty() {
        return quantite;
    }
}
