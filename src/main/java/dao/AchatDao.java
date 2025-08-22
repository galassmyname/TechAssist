package dao;

import db.DBHelper;
import model.Achat;
import model.Produit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AchatDao {

	// Modifier la méthode addAchat pour inclure montant_total
	public void addAchat(Achat a) throws SQLException {
	    String sql = "INSERT INTO achats(produit_id, quantite, prix_unitaire, montant_total, date_achat, fournisseur, numero_facture) " +
	                 "VALUES (?, ?, ?, ?, ?, ?, ?)";
	    try (Connection c = DBHelper.getConnection();
	         PreparedStatement ps = c.prepareStatement(sql)) {
	        ps.setLong(1, a.getProduitId());
	        ps.setInt(2, a.getQuantite());
	        ps.setDouble(3, a.getPrixUnitaire());
	        ps.setDouble(4, a.getQuantite() * a.getPrixUnitaire()); // Calcul du montant total
	        ps.setString(5, a.getDateAchat());
	        ps.setString(6, a.getFournisseur());
	        ps.setString(7, a.getNumeroFacture());
	        ps.executeUpdate();
	    }
	}

	// Ajouter une méthode pour récupérer le montant total des achats par produit
	public Map<String, Double> getTotalAchatsParProduit() throws SQLException {
	    Map<String, Double> totaux = new LinkedHashMap<>();
	    String sql = "SELECT p.nom, SUM(a.montant_total) as total " +
	                "FROM achats a " +
	                "JOIN produits p ON a.produit_id = p.id " +
	                "GROUP BY p.id, p.nom " +
	                "ORDER BY total DESC";
	    
	    try (Connection c = DBHelper.getConnection();
	         Statement s = c.createStatement();
	         ResultSet rs = s.executeQuery(sql)) {
	        while (rs.next()) {
	            totaux.put(rs.getString("nom"), rs.getDouble("total"));
	        }
	    }
	    return totaux;
	}
    public List<Achat> getAll() throws SQLException {
        List<Achat> list = new ArrayList<>();
        String sql = "SELECT a.*, p.nom as nom_produit FROM achats a " +
                    "JOIN produits p ON a.produit_id = p.id " +
                    "ORDER BY a.date_achat DESC";
        try (Connection c = DBHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Achat achat = new Achat(
                        rs.getLong("id"),
                        rs.getLong("produit_id"),
                        rs.getInt("quantite"),
                        rs.getDouble("prix_unitaire"),
                        rs.getString("date_achat"),
                        rs.getString("fournisseur"),
                        rs.getString("numero_facture")
                );
                achat.setNomProduit(rs.getString("nom_produit"));
                list.add(achat);
            }
        }
        return list;
    }

    public List<Achat> getAchatsByPeriode(String dateDebut, String dateFin) throws SQLException {
        List<Achat> list = new ArrayList<>();
        String sql = "SELECT a.*, p.nom as nom_produit FROM achats a " +
                    "JOIN produits p ON a.produit_id = p.id " +
                    "WHERE a.date_achat BETWEEN ? AND ? " +
                    "ORDER BY a.date_achat DESC";
        try (Connection c = DBHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, dateDebut);
            ps.setString(2, dateFin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Achat achat = new Achat(
                            rs.getLong("id"),
                            rs.getLong("produit_id"),
                            rs.getInt("quantite"),
                            rs.getDouble("prix_unitaire"),
                            rs.getString("date_achat"),
                            rs.getString("fournisseur"),
                            rs.getString("numero_facture")
                    );
                    achat.setNomProduit(rs.getString("nom_produit"));
                    list.add(achat);
                }
            }
        }
        return list;
    }

    public List<Achat> getAchatsByProduit(Long produitId) throws SQLException {
        List<Achat> list = new ArrayList<>();
        String sql = "SELECT a.*, p.nom as nom_produit FROM achats a " +
                    "JOIN produits p ON a.produit_id = p.id " +
                    "WHERE a.produit_id = ? " +
                    "ORDER BY a.date_achat DESC";
        try (Connection c = DBHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Achat achat = new Achat(
                            rs.getLong("id"),
                            rs.getLong("produit_id"),
                            rs.getInt("quantite"),
                            rs.getDouble("prix_unitaire"),
                            rs.getString("date_achat"),
                            rs.getString("fournisseur"),
                            rs.getString("numero_facture")
                    );
                    achat.setNomProduit(rs.getString("nom_produit"));
                    list.add(achat);
                }
            }
        }
        return list;
    }

    // Total des dépenses pour un mois donné 'YYYY-MM'
    public double totalDepensesParMois(String yearMonth) throws SQLException {
        String sql = "SELECT SUM(quantite * prix_unitaire) as total FROM achats WHERE strftime('%Y-%m', date_achat) = ?";
        try (Connection c = DBHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, yearMonth);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("total") : 0.0;
            }
        }
    }

    // Total des dépenses globales
    public double totalDepensesGlobal() throws SQLException {
        String sql = "SELECT SUM(quantite * prix_unitaire) as total FROM achats";
        try (Connection c = DBHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getDouble("total") : 0.0;
        }
    }

    // Dépenses des 12 derniers mois avec détail par mois
    public Map<String, Double> getDepensesParMois12DerniersMois() throws SQLException {
        Map<String, Double> depenses = new LinkedHashMap<>();
        String sql = "SELECT strftime('%Y-%m', date_achat) as mois, " +
                    "SUM(quantite * prix_unitaire) as total " +
                    "FROM achats " +
                    "WHERE date_achat >= date('now', '-12 months') " +
                    "GROUP BY strftime('%Y-%m', date_achat) " +
                    "ORDER BY mois";
        
        try (Connection c = DBHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                depenses.put(rs.getString("mois"), rs.getDouble("total"));
            }
        }
        return depenses;
    }

    // Statistiques par fournisseur
    public Map<String, Double> getTotalParFournisseur() throws SQLException {
        Map<String, Double> totaux = new LinkedHashMap<>();
        String sql = "SELECT fournisseur, SUM(quantite * prix_unitaire) as total " +
                    "FROM achats " +
                    "WHERE fournisseur IS NOT NULL AND fournisseur != '' " +
                    "GROUP BY fournisseur " +
                    "ORDER BY total DESC";
        
        try (Connection c = DBHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                totaux.put(rs.getString("fournisseur"), rs.getDouble("total"));
            }
        }
        return totaux;
    }

    // Quantité totale achetée par produit
    public Map<String, Integer> getQuantiteAcheteeParProduit() throws SQLException {
        Map<String, Integer> quantites = new LinkedHashMap<>();
        String sql = "SELECT p.nom, SUM(a.quantite) as total_quantite " +
                    "FROM achats a " +
                    "JOIN produits p ON a.produit_id = p.id " +
                    "GROUP BY p.id, p.nom " +
                    "ORDER BY total_quantite DESC";
        
        try (Connection c = DBHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                quantites.put(rs.getString("nom"), rs.getInt("total_quantite"));
            }
        }
        return quantites;
    }

    // Prix moyen d'achat par produit
    public Map<String, Double> getPrixMoyenAchatParProduit() throws SQLException {
        Map<String, Double> prixMoyens = new LinkedHashMap<>();
        String sql = "SELECT p.nom, AVG(a.prix_unitaire) as prix_moyen " +
                    "FROM achats a " +
                    "JOIN produits p ON a.produit_id = p.id " +
                    "GROUP BY p.id, p.nom " +
                    "ORDER BY prix_moyen DESC";
        
        try (Connection c = DBHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                prixMoyens.put(rs.getString("nom"), rs.getDouble("prix_moyen"));
            }
        }
        return prixMoyens;
    }

    // Nombre total d'achats
    public int getTotalAchats() throws SQLException {
        String sql = "SELECT COUNT(*) FROM achats";
        try (Connection c = DBHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Dernier achat par produit
    public Map<String, String> getDernierAchatParProduit() throws SQLException {
        Map<String, String> derniersAchats = new LinkedHashMap<>();
        String sql = "SELECT p.nom, MAX(a.date_achat) as derniere_date " +
                    "FROM achats a " +
                    "JOIN produits p ON a.produit_id = p.id " +
                    "GROUP BY p.id, p.nom " +
                    "ORDER BY derniere_date DESC";
        
        try (Connection c = DBHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                derniersAchats.put(rs.getString("nom"), rs.getString("derniere_date"));
            }
        }
        return derniersAchats;
    }

    // Supprimer un achat
    public void deleteAchat(Long id) throws SQLException {
        String sql = "DELETE FROM achats WHERE id = ?";
        try (Connection c = DBHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    // Modifier un achat
    public void updateAchat(Achat achat) throws SQLException {
        String sql = "UPDATE achats SET produit_id=?, quantite=?, prix_unitaire=?, " +
                    "date_achat=?, fournisseur=?, numero_facture=? WHERE id=?";
        try (Connection c = DBHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, achat.getProduitId());
            ps.setInt(2, achat.getQuantite());
            ps.setDouble(3, achat.getPrixUnitaire());
            ps.setString(4, achat.getDateAchat());
            ps.setString(5, achat.getFournisseur());
            ps.setString(6, achat.getNumeroFacture());
            ps.setLong(7, achat.getId());
            ps.executeUpdate();
        }
    }
}