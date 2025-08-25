package models;

public class Article {
    private int id;
    private String designationSuccincte;
    private String nomenclature;
    private String uniteDistribution;

    // Constructor including all fields
    public Article(int id, String designationSuccincte, String nomenclature, String uniteDistribution) {
        this.id = id;
        this.designationSuccincte = designationSuccincte;
        this.nomenclature = nomenclature;
        this.uniteDistribution = uniteDistribution;
    }

    // Constructor without nomenclature (optional)
    public Article(int id, String designationSuccincte, String uniteDistribution) {
        this(id, designationSuccincte, null, uniteDistribution);
    }

    // Getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDesignationSuccincte() {
        return designationSuccincte;
    }

    public void setDesignationSuccincte(String designationSuccincte) {
        this.designationSuccincte = designationSuccincte;
    }

    public String getNomenclature() {
        return nomenclature;
    }

    public void setNomenclature(String nomenclature) {
        this.nomenclature = nomenclature;
    }

    public String getUniteDistribution() {
        return uniteDistribution;
    }

    public void setUniteDistribution(String uniteDistribution) {
        this.uniteDistribution = uniteDistribution;
    }

    @Override
    public String toString() {
        return "Article{" +
                "id=" + id +
                ", designationSuccincte='" + designationSuccincte + '\'' +
                ", nomenclature='" + nomenclature + '\'' +
                ", uniteDistribution='" + uniteDistribution + '\'' +
                '}';
    }
}
