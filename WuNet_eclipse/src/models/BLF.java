package models;

public class BLF {
    private String numeroBLF;
    private String dateBLF;
    private String remiseCT;
    private String numeroReception;
    private String commande;
    private String numeroOL;

    public BLF(String numeroBLF, String dateBLF, String remiseCT, String numeroReception, String commande, String numeroOL) {
        this.numeroBLF = numeroBLF;
        this.dateBLF = dateBLF;
        this.remiseCT = remiseCT;
        this.numeroReception = numeroReception;
        this.commande = commande;
        this.numeroOL = numeroOL;
    }

    public String getNumeroBLF() {
        return numeroBLF;
    }

    public void setNumeroBLF(String numeroBLF) {
        this.numeroBLF = numeroBLF;
    }

    public String getDateBLF() {
        return dateBLF;
    }

    public void setDateBLF(String dateBLF) {
        this.dateBLF = dateBLF;
    }

    public String getRemiseCT() {
        return remiseCT;
    }

    public void setRemiseCT(String remiseCT) {
        this.remiseCT = remiseCT;
    }

    public String getNumeroReception() {
        return numeroReception;
    }

    public void setNumeroReception(String numeroReception) {
        this.numeroReception = numeroReception;
    }

    public String getCommande() {
        return commande;
    }

    public void setCommande(String commande) {
        this.commande = commande;
    }

    public String getNumeroOL() {
        return numeroOL;
    }

    public void setNumeroOL(String numeroOL) {
        this.numeroOL = numeroOL;
    }
}
