package ui;

import dao.ProduitDao;
import model.Produit;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProductPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private ProduitDao Dao = new ProduitDao();
    private NumberFormat numberFormat;

    public ProductPanel() {
        // Initialiser le format de nombre pour les milliers
        numberFormat = NumberFormat.getInstance(Locale.FRENCH);
        
        setLayout(new BorderLayout());
        
        // Réorganiser les colonnes : Réf, Désignation, Quantité, Prix achat, Prix vente
        model = new DefaultTableModel(new Object[]{"Réf", "Désignation", "Quantité", "Prix achat", "Prix vente"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        table = new JTable(model);
        table.setRowHeight(25); // Augmenter la hauteur des lignes pour plus de lisibilité
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12)); // Police plus lisible
        
        // Ajuster la largeur des colonnes
        table.getColumnModel().getColumn(0).setPreferredWidth(80);  // Réf
        table.getColumnModel().getColumn(1).setPreferredWidth(200); // Désignation
        table.getColumnModel().getColumn(2).setPreferredWidth(80);  // Quantité
        table.getColumnModel().getColumn(3).setPreferredWidth(120); // Prix achat
        table.getColumnModel().getColumn(4).setPreferredWidth(120); // Prix vente
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JButton addBtn = createStyledButton("Ajouter Produit", new Color(34, 139, 34));
        JButton editBtn = createStyledButton("Modifier", new Color(255, 140, 0));
        JButton delBtn = createStyledButton("Supprimer", new Color(220, 20, 60));
        
        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLoweredBevelBorder(),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        JButton searchBtn = createStyledButton("Rechercher", new Color(30, 144, 255));

        top.add(addBtn);
        top.add(editBtn);
        top.add(delBtn);
        top.add(new JSeparator(JSeparator.VERTICAL));
        top.add(new JLabel("Recherche:"));
        top.add(searchField);
        top.add(searchBtn);
        add(top, BorderLayout.NORTH);

        loadProducts();

        addBtn.addActionListener(e -> {
            AddProductDialog dlg = new AddProductDialog(SwingUtilities.getWindowAncestor(this), null, Dao);
            dlg.setVisible(true);
            loadProducts();
        });

        editBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) { 
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit à modifier", 
                    "Aucune sélection", JOptionPane.WARNING_MESSAGE); 
                return; 
            }
            String ref = (String)model.getValueAt(r, 0);
            try {
                Produit p = Dao.findByRef(ref);
                AddProductDialog dlg = new AddProductDialog(SwingUtilities.getWindowAncestor(this), p, Dao);
                dlg.setVisible(true);
                loadProducts();
            } catch (SQLException ex) { 
                ex.printStackTrace(); 
                JOptionPane.showMessageDialog(this, "Erreur lors de la modification: " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        delBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) { 
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit à supprimer", 
                    "Aucune sélection", JOptionPane.WARNING_MESSAGE); 
                return; 
            }
            String ref = (String)model.getValueAt(r, 0);
            String nom = (String)model.getValueAt(r, 1);
            
            int conf = JOptionPane.showConfirmDialog(this, 
                "Êtes-vous sûr de vouloir supprimer le produit :\n" + 
                "Référence: " + ref + "\n" + 
                "Nom: " + nom + " ?", 
                "Confirmation de suppression", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
                
            if (conf == JOptionPane.YES_OPTION) {
                try { 
                    Dao.deleteProduit(ref); 
                    loadProducts(); 
                    JOptionPane.showMessageDialog(this, "Produit supprimé avec succès", 
                        "Suppression réussie", JOptionPane.INFORMATION_MESSAGE);
                } catch (SQLException ex) { 
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Erreur lors de la suppression: " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        searchBtn.addActionListener(e -> {
            String k = searchField.getText().trim();
            if (k.isEmpty()) {
                loadProducts();
            } else {
                search(k);
            }
        });
        
        // Recherche en temps réel
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String k = searchField.getText().trim();
                if (k.isEmpty()) {
                    loadProducts();
                } else {
                    search(k);
                }
            }
        });
    }
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13)); // Police plus lisible
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createRaisedBevelBorder()); // Bordure plus visible
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true); // Assure l'opacité
        button.setPreferredSize(new Dimension(120, 35)); // Taille minimum
        return button;
    }
    
    private void loadProducts() {
        model.setRowCount(0);
        try {
            List<Produit> list = Dao.getAll();
            for (Produit p : list) {
                model.addRow(new Object[]{
                    p.getRef(), 
                    p.getNom(),  // Désignation en 2ème position
                    p.getQuantite(), 
                    formatPrice(p.getPrixAchat()) + " FCFA", // Prix avec séparateur de milliers
                    formatPrice(p.getPrixVente()) + " FCFA"  // Prix avec séparateur de milliers
                });
            }
        } catch (SQLException e) { 
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des produits: " + e.getMessage(),
                "Erreur de chargement", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void search(String k) {
        model.setRowCount(0);
        try {
            List<Produit> list = Dao.search(k);
            for (Produit p : list) {
                model.addRow(new Object[]{
                    p.getRef(), 
                    p.getNom(),  // Désignation en 2ème position
                    p.getQuantite(), 
                    formatPrice(p.getPrixAchat()) + " FCFA", // Prix avec séparateur de milliers
                    formatPrice(p.getPrixVente()) + " FCFA"  // Prix avec séparateur de milliers
                });
            }
        } catch (SQLException e) { 
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors de la recherche: " + e.getMessage(),
                "Erreur de recherche", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Méthode pour formater les prix avec séparateur de milliers
    private String formatPrice(double price) {
        return numberFormat.format((int)price);
    }
}