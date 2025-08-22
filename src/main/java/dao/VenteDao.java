package dao;

import db.DBHelper;
import model.Vente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class VenteDao {

    public void addVente(Vente vente) throws SQLException {
        String sql = "INSERT INTO ventes (produit_id, quantite, prix_unitaire, montant_total, date_vente, client, numero_facture) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            double montantTotal = vente.getQuantite() * vente.getPrixUnitaire();
            
            stmt.setLong(1, vente.getProduitId());
            stmt.setInt(2, vente.getQuantite());
            stmt.setDouble(3, vente.getPrixUnitaire());
            stmt.setDouble(4, montantTotal);
            stmt.setString(5, vente.getDateVente());
            stmt.setString(6, vente.getClient());
            stmt.setString(7, vente.getNumeroFacture());
            
            stmt.executeUpdate();
            
            // Récupérer l'ID généré
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    vente.setId(rs.getLong(1));
                }
            }
        }
    }
 // Ajouter une méthode pour obtenir les ventes avec les noms de produits
    public List<Vente> getAllWithProductNames() throws SQLException {
        List<Vente> ventes = new ArrayList<>();
        String sql = "SELECT v.*, p.nom as nom_produit, p.reference as ref_produit " +
                    "FROM ventes v " +
                    "JOIN produits p ON v.produit_id = p.id " +
                    "ORDER BY v.date_vente DESC";
        
        try (Connection c = DBHelper.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Vente vente = createVenteFromResultSet(rs);
                vente.setNomProduit(rs.getString("nom_produit"));
                ventes.add(vente);
            }
        }
        
        return ventes;
    }

    // Ajouter une méthode pour les statistiques détaillées
    public Map<String, Object> getStatsVentes() throws SQLException {
        Map<String, Object> stats = new LinkedHashMap<>();
        
        // Meilleur produit
        String sqlBest = "SELECT p.nom, SUM(v.montant_total) as total " +
                        "FROM ventes v JOIN produits p ON v.produit_id = p.id " +
                        "GROUP BY p.id ORDER BY total DESC LIMIT 1";
        
        // Vente moyenne
        String sqlAvg = "SELECT AVG(montant_total) as moyenne FROM ventes";
        
        try (Connection c = DBHelper.getConnection()) {
            // Meilleur produit
            try (PreparedStatement stmt = c.prepareStatement(sqlBest);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("meilleur_produit", rs.getString("nom"));
                    stats.put("meilleur_produit_ca", rs.getDouble("total"));
                }
            }
            
            // Vente moyenne
            try (PreparedStatement stmt = c.prepareStatement(sqlAvg);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("vente_moyenne", rs.getDouble("moyenne"));
                }
            }
        }
        
        return stats;
    }

    public void updateVente(Vente vente) throws SQLException {
        String sql = "UPDATE ventes SET produit_id = ?, quantite = ?, prix_unitaire = ?, montant_total = ?, date_vente = ?, client = ?, numero_facture = ? WHERE id = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            double montantTotal = vente.getQuantite() * vente.getPrixUnitaire();
            
            stmt.setLong(1, vente.getProduitId());
            stmt.setInt(2, vente.getQuantite());
            stmt.setDouble(3, vente.getPrixUnitaire());
            stmt.setDouble(4, montantTotal);
            stmt.setString(5, vente.getDateVente());
            stmt.setString(6, vente.getClient());
            stmt.setString(7, vente.getNumeroFacture());
            stmt.setLong(8, vente.getId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucune vente trouvée avec l'ID : " + vente.getId());
            }
        }
    }

    public void deleteVente(Long id) throws SQLException {
        String sql = "DELETE FROM ventes WHERE id = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucune vente trouvée avec l'ID : " + id);
            }
        }
    }

    public Vente findById(Long id) throws SQLException {
        String sql = "SELECT * FROM ventes WHERE id = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return createVenteFromResultSet(rs);
                }
            }
        }
        return null;
    }

    public List<Vente> getAll() throws SQLException {
        String sql = "SELECT * FROM ventes ORDER BY date_vente DESC";
        List<Vente> ventes = new ArrayList<>();
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                ventes.add(createVenteFromResultSet(rs));
            }
        }
        
        return ventes;
    }

    public List<Vente> getByDateRange(String dateDebut, String dateFin) throws SQLException {
        String sql = "SELECT * FROM ventes WHERE date_vente BETWEEN ? AND ? ORDER BY date_vente DESC";
        List<Vente> ventes = new ArrayList<>();
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dateDebut);
            stmt.setString(2, dateFin);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ventes.add(createVenteFromResultSet(rs));
                }
            }
        }
        
        return ventes;
    }

    public List<Vente> getByProduit(Long produitId) throws SQLException {
        String sql = "SELECT * FROM ventes WHERE produit_id = ? ORDER BY date_vente DESC";
        List<Vente> ventes = new ArrayList<>();
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, produitId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ventes.add(createVenteFromResultSet(rs));
                }
            }
        }
        
        return ventes;
    }

    // Méthodes pour la comptabilité
    public double totalRecettesGlobal() throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant_total), 0) FROM ventes";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    public double totalRecettesParMois(String anneeMois) throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant_total), 0) FROM ventes WHERE strftime('%Y-%m', date_vente) = ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, anneeMois);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }
        return 0.0;
    }

    public double totalRecettesParPeriode(String dateDebut, String dateFin) throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant_total), 0) FROM ventes WHERE date_vente BETWEEN ? AND ?";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dateDebut);
            stmt.setString(2, dateFin);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }
        return 0.0;
    }

    public Map<String, Double> recettesParMois(int nbMois) throws SQLException {
        String sql = "SELECT strftime('%Y-%m', date_vente) as mois, SUM(montant_total) as total " +
                    "FROM ventes " +
                    "WHERE date_vente >= date('now', '-' || ? || ' months') " +
                    "GROUP BY strftime('%Y-%m', date_vente) " +
                    "ORDER BY mois";
        
        Map<String, Double> recettes = new LinkedHashMap<>();
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, nbMois);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    recettes.put(rs.getString("mois"), rs.getDouble("total"));
                }
            }
        }
        
        return recettes;
    }

    public int getNombreVentesTotales() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ventes";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public double getMoyenneVentesParJour() throws SQLException {
        String sql = "SELECT AVG(total_jour) FROM (" +
                    "SELECT DATE(date_vente) as jour, SUM(montant_total) as total_jour " +
                    "FROM ventes GROUP BY DATE(date_vente))";
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    // Analyse des ventes par produit
    public Map<String, Double> getVentesParProduit() throws SQLException {
        String sql = "SELECT p.nom, SUM(v.montant_total) as total " +
                    "FROM ventes v " +
                    "JOIN produits p ON v.produit_id = p.id " +
                    "GROUP BY p.id, p.nom " +
                    "ORDER BY total DESC";
        
        Map<String, Double> ventesParProduit = new LinkedHashMap<>();
        
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                ventesParProduit.put(rs.getString("nom"), rs.getDouble("total"));
            }
        }
        
        return ventesParProduit;
    }

    // Méthode utilitaire
    private Vente createVenteFromResultSet(ResultSet rs) throws SQLException {
        Vente vente = new Vente(
            rs.getLong("id"),
            rs.getLong("produit_id"),
            rs.getInt("quantite"),
            rs.getDouble("prix_unitaire"),
            rs.getString("date_vente"),
            rs.getString("client"),
            rs.getString("numero_facture")
        );
        return vente;
    }
}