package models;

import java.util.ArrayList;
import java.util.List;

public class Commande {
    private String id;
    private String fournisseur;
    private double montant;
    private String statut;

    private String type;
    private String designation;
    private String uniteAchat;
    private String direction;
    private String delaiPar;
    private String observation;

    private List<LigneCommande> lignes = new ArrayList<>();
    private List<Article> articles = new ArrayList<>();
    private List<OL> ols = new ArrayList<>();

    public Commande(String id, String fournisseur, double montant, String statut,
                    String type, String designation, String uniteAchat,
                    String direction, String delaiPar, String observation) {
        this.id = id;
        this.fournisseur = fournisseur;
        this.montant = montant;
        this.statut = statut;
        this.type = type;
        this.designation = designation;
        this.uniteAchat = uniteAchat;
        this.direction = direction;
        this.delaiPar = delaiPar;
        this.observation = observation;
    }

    public String getId() { return id; }
    public String getFournisseur() { return fournisseur; }
    public double getMontant() { return montant; }
    public String getStatut() { return statut; }
    public String getType() { return type; }
    public String getDesignation() { return designation; }
    public String getUniteAchat() { return uniteAchat; }
    public String getDirection() { return direction; }
    public String getDelaiPar() { return delaiPar; }
    public String getObservation() { return observation; }
    public List<Article> getArticles() { return articles; }
    public List<OL> getOls() { return ols; }


    public List<LigneCommande> getLignes() { return lignes; }
    
    
    
    public void setId(String id) { this.id = id; }
    public void setFournisseur(String fournisseur) { this.fournisseur = fournisseur; }
    public void setMontant(double montant) { this.montant = montant; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setType(String type) { this.type = type; }
    public void setDesignation(String designation) { this.designation = designation; }
    public void setUniteAchat(String uniteAchat) { this.uniteAchat = uniteAchat; }
    public void setDirection(String direction) { this.direction = direction; }
    public void setDelaiPar(String delaiPar) { this.delaiPar = delaiPar; }
    public void setObservation(String observation) { this.observation = observation; }

    
    
    // ✅ Utility methods to add/remove
    public void addArticle(Article article) {
        articles.add(article);
    }

    public void removeArticle(Article article) {
        articles.remove(article);
    }

    public void addOL(OL ol) {
        ols.add(ol);
    }

    public void removeOL(OL ol) {
        ols.remove(ol);
    }
    
}

