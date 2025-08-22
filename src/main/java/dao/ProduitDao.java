package dao;

import db.DBHelper;
import model.Produit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ProduitDao {

    public void addProduit(Produit produit) throws SQLException {
        String sql = "INSERT INTO produits (reference, nom, prix_achat, prix_vente, quantite, date_creation) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            // Vérifier si la référence existe déjà
            if (referenceExists(produit.getRef())) {
                throw new SQLException("Cette référence existe déjà : " + produit.getRef());
            }
            
            stmt.setString(1, produit.getRef());
            stmt.setString(2, produit.getNom());
            stmt.setDouble(3, produit.getPrixAchat());
            stmt.setDouble(4, produit.getPrixVente());
            stmt.setInt(5, produit.getQuantite());
            stmt.setString(6, produit.getDateCreation());
            
            stmt.executeUpdate();
            
            // Récupérer l'ID généré
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    produit.setId(rs.getLong(1));
                }
            }
        }
    }

    public void updateProduit(Produit produit) throws SQLException {
        String sql = "UPDATE produits SET nom = ?, prix_achat = ?, prix_vente = ?, quantite = ?, date_modification = ? WHERE id = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, produit.getNom());
            stmt.setDouble(2, produit.getPrixAchat());
            stmt.setDouble(3, produit.getPrixVente());
            stmt.setInt(4, produit.getQuantite());
            stmt.setString(5, LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            stmt.setLong(6, produit.getId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucun produit trouvé avec l'ID : " + produit.getId());
            }
        }
    }

    public void deleteProduit(String reference) throws SQLException {
        String sql = "DELETE FROM produits WHERE reference = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, reference);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucun produit trouvé avec la référence : " + reference);
            }
        }
    }

    public Produit findByRef(String reference) throws SQLException {
        String sql = "SELECT * FROM produits WHERE reference = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, reference);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return createProduitFromResultSet(rs);
                }
            }
        }
        return null;
    }

    public Produit findById(Long id) throws SQLException {
        String sql = "SELECT * FROM produits WHERE id = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return createProduitFromResultSet(rs);
                }
            }
        }
        return null;
    }

    public List<Produit> getAll() throws SQLException {
        String sql = "SELECT * FROM produits ORDER BY reference";
        List<Produit> produits = new ArrayList<>();
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                produits.add(createProduitFromResultSet(rs));
            }
        }
        
        return produits;
    }

    public List<Produit> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM produits WHERE nom LIKE ? OR reference LIKE ? ORDER BY reference";
        List<Produit> produits = new ArrayList<>();
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produits.add(createProduitFromResultSet(rs));
                }
            }
        }
        
        return produits;
    }

    public List<Produit> getLowStock(int seuil) throws SQLException {
        String sql = "SELECT * FROM produits WHERE quantite < ? ORDER BY quantite ASC";
        List<Produit> produits = new ArrayList<>();
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, seuil);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produits.add(createProduitFromResultSet(rs));
                }
            }
        }
        
        return produits;
    }

    public void changeStock(Long produitId, int quantiteChange) throws SQLException {
        String sql = "UPDATE produits SET quantite = quantite + ?, date_modification = ? WHERE id = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantiteChange);
            stmt.setString(2, LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            stmt.setLong(3, produitId);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucun produit trouvé avec l'ID : " + produitId);
            }
        }
    }

    // Nouvelles méthodes pour la comptabilité
    public double getValeurStockTotal() throws SQLException {
        String sql = "SELECT SUM(quantite * prix_achat) FROM produits";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    public int getTotalProduits() throws SQLException {
        String sql = "SELECT COUNT(*) FROM produits";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // Méthodes utilitaires
    public boolean referenceExists(String reference) throws SQLException {
        String sql = "SELECT COUNT(*) FROM produits WHERE reference = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, reference);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    

    private Produit createProduitFromResultSet(ResultSet rs) throws SQLException {
        return new Produit(
            rs.getLong("id"),
            rs.getString("reference"),
            rs.getString("nom"),
            rs.getDouble("prix_achat"),
            rs.getDouble("prix_vente"),
            rs.getInt("quantite"),
            rs.getString("date_creation"),
            rs.getString("date_modification")
        );
    }
}