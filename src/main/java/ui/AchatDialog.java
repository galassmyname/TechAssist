package ui;

import dao.AchatDao;
import dao.ProduitDao;
import model.Achat;
import model.Produit;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AchatDialog extends JDialog {
    private JComboBox<String> produitCombo;
    private JTextField quantField;
    private JTextField prixField;
    private JTextField fournisseurField;
    private JTextField factureField;
    private JLabel calculLabel;
    private ProduitDao produitDao = new ProduitDao();
    private AchatDao achatDao = new AchatDao();

    public AchatDialog(Window owner) {
        super(owner, "Enregistrer un achat de stock", ModalityType.APPLICATION_MODAL);
        
        // Configuration de base de la fenêtre
        setSize(500, 400);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        initializeComponents();
        layoutComponents();
        setupEventListeners();
        loadProducts();
    }
    
    private void initializeComponents() {
        // ComboBox pour les produits
        produitCombo = new JComboBox<>();
        produitCombo.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        produitCombo.setPreferredSize(new Dimension(300, 35));
        
        // Champs de saisie avec une taille plus grande
        quantField = new JTextField();
        quantField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        quantField.setPreferredSize(new Dimension(200, 35));
        
        prixField = new JTextField();
        prixField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        prixField.setPreferredSize(new Dimension(200, 35));
        
        fournisseurField = new JTextField();
        fournisseurField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        fournisseurField.setPreferredSize(new Dimension(300, 35));
        
        factureField = new JTextField();
        factureField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        factureField.setPreferredSize(new Dimension(200, 35));
        
        // Label pour le calcul automatique
        calculLabel = new JLabel("Total: 0 FCFA");
        calculLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        calculLabel.setForeground(new Color(0, 100, 200));
        calculLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLoweredBevelBorder(),
            new EmptyBorder(10, 15, 10, 15)
        ));
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Panel principal avec padding
        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        
        // Titre
        JLabel titleLabel = new JLabel("Enregistrement d'un achat");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel);
        
        // Panel des champs
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Produit
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel produitLabel = new JLabel("Produit à acheter:");
        produitLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(produitLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fieldsPanel.add(produitCombo, gbc);
        
        // Quantité
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel quantLabel = new JLabel("Quantité achetée:");
        quantLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(quantLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fieldsPanel.add(quantField, gbc);
        
        // Prix unitaire
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel prixLabel = new JLabel("Prix unitaire (FCFA):");
        prixLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(prixLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fieldsPanel.add(prixField, gbc);
        
        // Fournisseur
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel fournisseurLabel = new JLabel("Fournisseur:");
        fournisseurLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(fournisseurLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fieldsPanel.add(fournisseurField, gbc);
        
        // Numéro de facture
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel factureLabel = new JLabel("N° Facture:");
        factureLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(factureLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fieldsPanel.add(factureField, gbc);
        
        mainPanel.add(fieldsPanel);
        
        // Panel du calcul
        JPanel calculPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        calculPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        calculPanel.add(calculLabel);
        mainPanel.add(calculPanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Panel des boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBorder(new EmptyBorder(10, 20, 20, 20));
        
     // Bouton "Enregistrer l'achat"
     // CORRECTION POUR AchatDialog.java
     // Remplacer la section des boutons (lignes environ 180-200)

     // Bouton "Enregistrer l'achat" - CORRECTION DÉFINITIVE
     // CORRECTION POUR LES BOUTONS DANS AchatDialog.java
     // Remplacer la section des boutons (lignes environ 180-210) par ce code :

     // Panel des boutons
     JPanel buttonPanel1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
     buttonPanel1.setBorder(new EmptyBorder(10, 20, 20, 20));

     // Bouton "Enregistrer l'achat" - VERSION HAUTE LISIBILITÉ
     JButton saveBtn = new JButton("Enregistrer l'achat");
     saveBtn.setFont(new Font("Arial", Font.BOLD, 16)); // Police plus grande
     saveBtn.setPreferredSize(new Dimension(180, 40));
     // SOLUTION: Fond vert foncé avec texte blanc très contrasté
     saveBtn.setBackground(new Color(27, 94, 32)); // Vert très foncé pour contraste maximum
     saveBtn.setForeground(Color.BLACK);
     saveBtn.setOpaque(true);
     saveBtn.setBorderPainted(true);
     saveBtn.setBorder(BorderFactory.createCompoundBorder(
         BorderFactory.createLineBorder(Color.BLACK, 2), // Bordure noire épaisse
         BorderFactory.createEmptyBorder(3, 10, 3, 10)
     ));
     saveBtn.setFocusPainted(false);
     saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

     // Effet hover pour meilleure lisibilité
     saveBtn.addMouseListener(new java.awt.event.MouseAdapter() {
         public void mouseEntered(java.awt.event.MouseEvent evt) {
             saveBtn.setBackground(new Color(46, 125, 50)); // Vert moins foncé au survol
             saveBtn.setBorder(BorderFactory.createCompoundBorder(
                 BorderFactory.createLineBorder(new Color(139, 195, 74), 3), // Bordure verte claire
                 BorderFactory.createEmptyBorder(3, 10, 3, 10)
             ));
         }
         public void mouseExited(java.awt.event.MouseEvent evt) {
             saveBtn.setBackground(new Color(27, 94, 32)); // Retour au vert foncé
             saveBtn.setBorder(BorderFactory.createCompoundBorder(
                 BorderFactory.createLineBorder(Color.BLACK, 2),
                 BorderFactory.createEmptyBorder(3, 10, 3, 10)
             ));
         }
     });

     // Bouton "Annuler" - VERSION HAUTE LISIBILITÉ
     JButton cancelBtn = new JButton("Annuler");
     cancelBtn.setFont(new Font("Arial", Font.BOLD, 16)); // Police plus grande
     cancelBtn.setPreferredSize(new Dimension(120, 40));
     // SOLUTION: Fond rouge foncé avec texte blanc très contrasté
     cancelBtn.setBackground(new Color(183, 28, 28)); // Rouge très foncé pour contraste maximum
     cancelBtn.setForeground(Color.BLACK);
     cancelBtn.setOpaque(true);
     cancelBtn.setBorderPainted(true);
     cancelBtn.setBorder(BorderFactory.createCompoundBorder(
         BorderFactory.createLineBorder(Color.BLACK, 2), // Bordure noire épaisse
         BorderFactory.createEmptyBorder(3, 10, 3, 10)
     ));
     cancelBtn.setFocusPainted(false);
     cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

     // Effet hover pour meilleure lisibilité
     cancelBtn.addMouseListener(new java.awt.event.MouseAdapter() {
         public void mouseEntered(java.awt.event.MouseEvent evt) {
             cancelBtn.setBackground(new Color(211, 47, 47)); // Rouge moins foncé au survol
             cancelBtn.setBorder(BorderFactory.createCompoundBorder(
                 BorderFactory.createLineBorder(new Color(255, 138, 128), 3), // Bordure rouge claire
                 BorderFactory.createEmptyBorder(3, 10, 3, 10)
             ));
         }
         public void mouseExited(java.awt.event.MouseEvent evt) {
             cancelBtn.setBackground(new Color(183, 28, 28)); // Retour au rouge foncé
             cancelBtn.setBorder(BorderFactory.createCompoundBorder(
                 BorderFactory.createLineBorder(Color.BLACK, 2),
                 BorderFactory.createEmptyBorder(3, 10, 3, 10)
             ));
         }
     });

     buttonPanel1.add(saveBtn);
     buttonPanel1.add(cancelBtn);
     add(buttonPanel1, BorderLayout.SOUTH);

     // Actions des boutons
     saveBtn.addActionListener(e -> saveAchat());
     cancelBtn.addActionListener(e -> dispose());
    }
    
    private void setupEventListeners() {
        // Calcul automatique du total
        quantField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updateTotal();
            }
        });
        
        prixField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updateTotal();
            }
        });
        
        // Validation des champs numériques
        quantField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE) {
                    evt.consume();
                }
            }
        });
        
        prixField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (!Character.isDigit(c) && c != '.' && c != ',' && c != KeyEvent.VK_BACK_SPACE) {
                    evt.consume();
                }
            }
        });
    }
    
    private void updateTotal() {
        try {
            String quantText = quantField.getText().trim();
            String prixText = prixField.getText().trim().replace(",", ".");
            
            if (!quantText.isEmpty() && !prixText.isEmpty()) {
                int quantite = Integer.parseInt(quantText);
                double prix = Double.parseDouble(prixText);
                double total = quantite * prix;
                
                calculLabel.setText(String.format("Total: %,d FCFA", (int)total));
                calculLabel.setForeground(new Color(0, 150, 0));
            } else {
                calculLabel.setText("Total: 0 FCFA");
                calculLabel.setForeground(new Color(0, 100, 200));
            }
        } catch (NumberFormatException e) {
            calculLabel.setText("Total: Erreur de calcul");
            calculLabel.setForeground(Color.RED);
        }
    }
    
    private void saveAchat() {
        try {
            // Validation des champs obligatoires
            if (produitCombo.getSelectedItem() == null) {
                showError("Veuillez sélectionner un produit");
                return;
            }
            
            String quantText = quantField.getText().trim();
            if (quantText.isEmpty()) {
                showError("Veuillez saisir la quantité");
                quantField.requestFocus();
                return;
            }
            
            String prixText = prixField.getText().trim();
            if (prixText.isEmpty()) {
                showError("Veuillez saisir le prix unitaire");
                prixField.requestFocus();
                return;
            }
            
            // Récupération et validation des données
            String selectedItem = (String) produitCombo.getSelectedItem();
            String ref = selectedItem.split(" - ")[0]; // Extraire la référence de "REF - NOM"
            int q = Integer.parseInt(quantText);
            double pu = Double.parseDouble(prixText.replace(",", "."));
            
            if (q <= 0) {
                showError("La quantité doit être supérieure à 0");
                quantField.requestFocus();
                return;
            }
            
            if (pu <= 0) {
                showError("Le prix unitaire doit être supérieur à 0");
                prixField.requestFocus();
                return;
            }
            
            String date = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
            
            // Récupérer l'ID du produit à partir de la référence
            Produit p = produitDao.findByRef(ref);
            if (p == null) {
                showError("Produit introuvable dans la base de données");
                return;
            }
            
            // Créer l'achat avec les informations optionnelles
            Achat a = new Achat(p.getId(), q, pu, date, 
                              fournisseurField.getText().trim(), 
                              factureField.getText().trim());
            
            // Enregistrer l'achat et mettre à jour le stock
            achatDao.addAchat(a);
            produitDao.changeStock(p.getId(), q); // ajoute le stock
            
            // Message de confirmation
            JOptionPane.showMessageDialog(this, 
                String.format("Achat enregistré avec succès!\n\n" +
                            "Produit: %s\n" +
                            "Quantité: %d\n" +
                            "Prix unitaire: %,d FCFA\n" +
                            "Total: %,d FCFA", 
                            p.getNom(), q, (int)pu, (int)(q*pu)),
                "Achat enregistré", 
                JOptionPane.INFORMATION_MESSAGE);
            
            dispose();
            
        } catch (NumberFormatException ex) {
            showError("Veuillez vérifier que les nombres sont correctement saisis");
        } catch (SQLException ex) {
            ex.printStackTrace();
            showError("Erreur de base de données: " + ex.getMessage());
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
    }

    private void loadProducts() {
        try {
            produitCombo.removeAllItems();
            for (Produit p : produitDao.getAll()) {
                produitCombo.addItem(p.getRef() + " - " + p.getNom());
            }
            
            if (produitCombo.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, 
                    "Aucun produit disponible.\nVeuillez d'abord ajouter des produits.",
                    "Aucun produit", JOptionPane.WARNING_MESSAGE);
                dispose();
            }
        } catch (SQLException e) { 
            e.printStackTrace();
            showError("Erreur lors du chargement des produits: " + e.getMessage());
        }
    }
}