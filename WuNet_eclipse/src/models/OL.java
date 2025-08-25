package models;

public class OL {
    private String numeroOL;
    private String client;
    private String dateCommande;
    private String etat;

    public OL(String numeroOL, String client, String dateCommande, String etat) {
        this.numeroOL = numeroOL;
        this.client = client;
        this.dateCommande = dateCommande;
        this.etat = etat;
    }

    // Getters and setters
    public String getNumeroOL() { return numeroOL; }
    public String getClient() { return client; }
    public String getDateCommande() { return dateCommande; }
    public String getEtat() { return etat; }
    public void setNumeroOL(String numeroOL) { this.numeroOL = numeroOL; }
    public void setClient(String client) { this.client = client; }
    public void setDateCommande(String dateCommande) { this.dateCommande = dateCommande; }
    public void setEtat(String etat) { this.etat = etat; }
}
