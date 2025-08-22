package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Vente {
    private Long id;
    private Long produitId;
    private int quantite;
    private double prixUnitaire;
    private String dateVente;
    private String client;
    private String numeroFacture;
    private String nomProduit; // Pour affichage dans les vues

    // Constructeurs
    public Vente(Long produitId, int quantite, double prixUnitaire, String dateVente) {
        this.produitId = produitId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.dateVente = dateVente != null ? dateVente : 
                        LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public Vente(Long produitId, int quantite, double prixUnitaire, String dateVente, 
                 String client, String numeroFacture) {
        this(produitId, quantite, prixUnitaire, dateVente);
        this.client = client;
        this.numeroFacture = numeroFacture;
    }

    public Vente(Long id, Long produitId, int quantite, double prixUnitaire, String dateVente,
                 String client, String numeroFacture) {
        this.id = id;
        this.produitId = produitId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.dateVente = dateVente;
        this.client = client;
        this.numeroFacture = numeroFacture;
    }

    // Getters et setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProduitId() { return produitId; }
    public void setProduitId(Long produitId) { this.produitId = produitId; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public String getDateVente() { return dateVente; }
    public void setDateVente(String dateVente) { this.dateVente = dateVente; }

    public String getClient() { return client; }
    public void setClient(String client) { this.client = client; }

    public String getNumeroFacture() { return numeroFacture; }
    public void setNumeroFacture(String numeroFacture) { this.numeroFacture = numeroFacture; }

    public String getNomProduit() { return nomProduit; }
    public void setNomProduit(String nomProduit) { this.nomProduit = nomProduit; }

    // Calcul du montant total
    public double getMontantTotal() {
        return quantite * prixUnitaire;
    }
}