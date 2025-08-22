package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Achat {
    private Long id;
    private Long produitId;
    private int quantite;
    private double prixUnitaire;
    private String dateAchat;
    private String fournisseur;
    private String numeroFacture;
    private String nomProduit; // Pour affichage

    // Constructeurs
    public Achat(Long produitId, int quantite, double prixUnitaire, String dateAchat) {
        this.produitId = produitId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.dateAchat = dateAchat;
    }

    public Achat(Long id, Long produitId, int quantite, double prixUnitaire, 
                String dateAchat, String fournisseur, String numeroFacture) {
        this(produitId, quantite, prixUnitaire, dateAchat);
        this.id = id;
        this.fournisseur = fournisseur;
        this.numeroFacture = numeroFacture;
    }

    public Achat(Long id2, int q, double pu, String date, String trim, String trim2) {
		// TODO Auto-generated constructor stub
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
    
    public String getDateAchat() { return dateAchat; }
    public void setDateAchat(String dateAchat) { this.dateAchat = dateAchat; }
    
    public String getFournisseur() { return fournisseur; }
    public void setFournisseur(String fournisseur) { this.fournisseur = fournisseur; }
    
    public String getNumeroFacture() { return numeroFacture; }
    public void setNumeroFacture(String numeroFacture) { this.numeroFacture = numeroFacture; }
    
    public String getNomProduit() { return nomProduit; }
    public void setNomProduit(String nomProduit) { this.nomProduit = nomProduit; }
}