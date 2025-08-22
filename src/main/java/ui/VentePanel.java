package ui;

import dao.VenteDao;
import model.Vente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class VentePanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private VenteDao venteDao = new VenteDao();
    private JLabel totalLabel;
    private NumberFormat numberFormat;

    public VentePanel() {
        // Initialiser le format de nombre pour les milliers
        numberFormat = NumberFormat.getInstance(Locale.FRENCH);
        
        setLayout(new BorderLayout());
        
        // Modèle de tableau avec colonnes supplémentaires
        model = new DefaultTableModel(new Object[]{
            "ID", "Date", "Produit", "Référence", "Quantité", 
            "Prix Unitaire", "Total", "Client", "Facture"
        }, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        table = new JTable(model);
        table.setRowHeight(25); // Améliorer la lisibilité
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        
        // Ajuster la largeur des colonnes
        table.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        table.getColumnModel().getColumn(1).setPreferredWidth(100);  // Date
        table.getColumnModel().getColumn(2).setPreferredWidth(150);  // Produit
        table.getColumnModel().getColumn(3).setPreferredWidth(80);   // Référence
        table.getColumnModel().getColumn(4).setPreferredWidth(80);   // Quantité
        table.getColumnModel().getColumn(5).setPreferredWidth(100);  // Prix Unitaire
        table.getColumnModel().getColumn(6).setPreferredWidth(100);  // Total
        table.getColumnModel().getColumn(7).setPreferredWidth(120);  // Client
        table.getColumnModel().getColumn(8).setPreferredWidth(100);  // Facture
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        
        // Barre d'outils améliorée
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton refreshBtn = createStyledButton("Actualiser", new Color(30, 144, 255));
        JButton deleteBtn = createStyledButton("Supprimer", new Color(220, 20, 60));
        JButton exportBtn = createStyledButton("Exporter", new Color(255, 140, 0));
        
        leftPanel.add(refreshBtn);
        leftPanel.add(deleteBtn);
        leftPanel.add(exportBtn);
        
        // Panel pour le total
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel = new JLabel("Total: 0 FCFA");
        totalLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        totalLabel.setForeground(new Color(0, 100, 200));
        totalLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLoweredBevelBorder(),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        rightPanel.add(totalLabel);
        
        toolbar.add(leftPanel, BorderLayout.WEST);
        toolbar.add(rightPanel, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);
        
        // Chargement initial
        loadVentes();
        
        // Actions
        refreshBtn.addActionListener(e -> loadVentes());
        deleteBtn.addActionListener(e -> deleteVente());
        exportBtn.addActionListener(e -> exportVentes());
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(100, 32));
        return button;
    }
    private void loadVentes() {
        model.setRowCount(0);
        try {
            List<Vente> ventes = venteDao.getAllWithProductNames();
            double total = 0;
            
            for (Vente v : ventes) {
                double montantTotal = v.getQuantite() * v.getPrixUnitaire();
                model.addRow(new Object[]{
                    v.getId(),
                    v.getDateVente(),
                    v.getNomProduit() != null ? v.getNomProduit() : "Produit supprimé",
                    "REF", // À remplacer par la référence du produit si disponible
                    v.getQuantite(),
                    numberFormat.format((int)v.getPrixUnitaire()) + " FCFA",
                    numberFormat.format((int)montantTotal) + " FCFA",
                    v.getClient() != null ? v.getClient() : "-",
                    v.getNumeroFacture() != null ? v.getNumeroFacture() : "-"
                });
                total += montantTotal;
            }
            
            totalLabel.setText("Total: " + numberFormat.format((int)total) + " FCFA");
            
            // Afficher des statistiques dans le titre si des ventes existent
            if (ventes.size() > 0) {
                totalLabel.setToolTipText(String.format("Nombre de ventes: %d | Vente moyenne: %s FCFA", 
                    ventes.size(), numberFormat.format((int)(total / ventes.size()))));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Erreur lors du chargement des ventes: " + e.getMessage(),
                "Erreur de chargement", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteVente() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner une vente à supprimer",
                "Aucune sélection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Long id = (Long) model.getValueAt(row, 0);
        String produit = (String) model.getValueAt(row, 2);
        String date = (String) model.getValueAt(row, 1);
        String total = (String) model.getValueAt(row, 6);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            String.format("Êtes-vous sûr de vouloir supprimer cette vente ?\n\n" +
                        "Date: %s\n" +
                        "Produit: %s\n" +
                        "Total: %s\n\n" +
                        "⚠️ Cette action est irréversible!", 
                        date, produit, total),
            "Confirmation de suppression", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                venteDao.deleteVente(id);
                loadVentes();
                JOptionPane.showMessageDialog(this, 
                    "Vente supprimée avec succès",
                    "Suppression réussie", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la suppression: " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportVentes() {
        JOptionPane.showMessageDialog(this, 
            "Fonctionnalité d'export à implémenter\n" +
            "Formats possibles: Excel, PDF, CSV",
            "Export des ventes", JOptionPane.INFORMATION_MESSAGE);
    }
}