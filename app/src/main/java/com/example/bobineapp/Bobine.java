package com.example.bobineapp;

public class Bobine {
    private String codeBobine;
    private String etage;
    private String couloir;
    private String type;
    private String dateEntree;
    private String dateSortie;

    public Bobine(String codeBobine, String etage, String couloir, String type, String dateEntree, String dateSortie) {
        this.codeBobine = codeBobine;
        this.etage = etage;
        this.couloir = couloir;
        this.type = type;
        this.dateEntree = dateEntree;
        this.dateSortie = dateSortie;
    }

    // Getters
    public String getCodeBobine() { return codeBobine; }
    public String getEtage() { return etage; }
    public String getCouloir() { return couloir; }
    public String getType() { return type; }
    public String getDateEntree() { return dateEntree; }
    public String getDateSortie() { return dateSortie; }

    // Setters
    public void setCodeBobine(String codeBobine) { this.codeBobine = codeBobine; }
    public void setEtage(String etage) { this.etage = etage; }
    public void setCouloir(String couloir) { this.couloir = couloir; }
    public void setType(String type) { this.type = type; }
    public void setDateEntree(String dateEntree) { this.dateEntree = dateEntree; }
    public void setDateSortie(String dateSortie) { this.dateSortie = dateSortie; }

    public boolean isInStock() {
        return dateSortie == null || dateSortie.isEmpty();
    }

    @Override
    public String toString() {
        return "Bobine{" +
                "code='" + codeBobine + '\'' +
                ", etage='" + etage + '\'' +
                ", couloir='" + couloir + '\'' +
                ", type='" + type + '\'' +
                ", entree='" + dateEntree + '\'' +
                ", sortie='" + dateSortie + '\'' +
                '}';
    }
}