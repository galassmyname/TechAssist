package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Produit {
    private Long id;
    private String reference; // AJOUTÉ : référence textuelle
    private String nom;
    private double prixAchat;
    private double prixVente;
    private int quantite;
    private String dateCreation;
    private String dateModification;

    // Constructeur pour nouveau produit (sans ID)
    public Produit(String nom, double prixAchat, double prixVente, int quantite) {
        this.reference = reference; // AJOUTÉ : génération automatique
        this.nom = nom;
        this.prixAchat = prixAchat;
        this.prixVente = prixVente;
        this.quantite = quantite;
        this.dateCreation = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    // Constructeur avec référence personnalisée
    public Produit(String reference, String nom, double prixAchat, double prixVente, int quantite) {
        this.reference = reference;
        this.nom = nom;
        this.prixAchat = prixAchat;
        this.prixVente = prixVente;
        this.quantite = quantite;
        this.dateCreation = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    // Constructeur complet (avec ID, pour lecture depuis DB)
    public Produit(Long id, String reference, String nom, double prixAchat, double prixVente, int quantite, 
                   String dateCreation, String dateModification) {
        this.id = id;
        this.reference = reference;
        this.nom = nom;
        this.prixAchat = prixAchat;
        this.prixVente = prixVente;
        this.quantite = quantite;
        this.dateCreation = dateCreation;
        this.dateModification = dateModification;
    }

    // Génère une référence automatique (PRD + 6 chiffres aléatoires)
    private String generateReference() {
        Random random = new Random();
        int number = 100000 + random.nextInt(900000); // 6 chiffres
        return "PRD" + number;
    }

    // Getters et setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    // MODIFIÉ : getRef() retourne maintenant la référence textuelle
    public String getRef() { 
        return this.reference; 
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { 
        this.nom = nom;
        updateModificationDate();
    }

    public double getPrixAchat() { return prixAchat; }
    public void setPrixAchat(double prixAchat) { 
        this.prixAchat = prixAchat;
        updateModificationDate();
    }

    public double getPrixVente() { return prixVente; }
    public void setPrixVente(double prixVente) { 
        this.prixVente = prixVente;
        updateModificationDate();
    }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { 
        this.quantite = quantite;
        updateModificationDate();
    }

    public String getDateCreation() { return dateCreation; }
    public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }

    public String getDateModification() { return dateModification; }
    public void setDateModification(String dateModification) { this.dateModification = dateModification; }

    // Méthodes utilitaires
    private void updateModificationDate() {
        this.dateModification = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    public double getMarge() {
        return prixVente - prixAchat;
    }

    public double getPourcentageMarge() {
        return prixAchat != 0 ? (getMarge() / prixAchat) * 100 : 0;
    }

    public double getValeurStock() {
        return quantite * prixAchat;
    }

    public boolean isStockFaible(int seuil) {
        return quantite < seuil;
    }

    // Validation des données
    public boolean isValid() {
        return nom != null && !nom.trim().isEmpty() && 
               reference != null && !reference.trim().isEmpty() &&
               prixAchat >= 0 && prixVente >= 0 && 
               quantite >= 0;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (Stock: %d, Prix vente: %FCFA)", reference, nom, quantite, prixVente);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Produit produit = (Produit) obj;
        return reference != null ? reference.equals(produit.reference) : 
               (id != null ? id.equals(produit.id) : nom.equals(produit.nom));
    }

    @Override
    public int hashCode() {
        return reference != null ? reference.hashCode() : 
               (id != null ? id.hashCode() : nom.hashCode());
    }
}