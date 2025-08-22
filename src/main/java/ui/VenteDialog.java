package ui;

import dao.ProduitDao;
import dao.VenteDao;
import model.Produit;
import model.Vente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class VenteDialog extends JDialog {
    private JComboBox<String> produitCombo;
    private JTextField quantField;
    private JTextField prixField;
    private JTextField clientField;
    private JTextField factureField;
    private JLabel calculLabel;
    private JLabel stockLabel;
    private ProduitDao produitDao = new ProduitDao();
    private VenteDao venteDao = new VenteDao();

    public VenteDialog(Window owner) {
        super(owner, "Enregistrer une vente", ModalityType.APPLICATION_MODAL);
        
        // Configuration de base de la fenêtre
        setSize(500, 450);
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
        
        clientField = new JTextField();
        clientField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        clientField.setPreferredSize(new Dimension(300, 35));
        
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
        
        // Label pour afficher le stock disponible
        stockLabel = new JLabel("Stock disponible: -");
        stockLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        stockLabel.setForeground(new Color(255, 140, 0));
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Panel principal avec padding
        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        
        // Titre
        JLabel titleLabel = new JLabel("Enregistrement d'une vente");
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
        JLabel produitLabel = new JLabel("Produit à vendre:");
        produitLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(produitLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fieldsPanel.add(produitCombo, gbc);
        
        // Stock disponible
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.gridwidth = 2;
        fieldsPanel.add(stockLabel, gbc);
        
        // Quantité
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 1;
        JLabel quantLabel = new JLabel("Quantité à vendre:");
        quantLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(quantLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fieldsPanel.add(quantField, gbc);
        
        // Prix unitaire
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel prixLabel = new JLabel("Prix unitaire (FCFA):");
        prixLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(prixLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fieldsPanel.add(prixField, gbc);
        
        // Client
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel clientLabel = new JLabel("Client:");
        clientLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(clientLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        fieldsPanel.add(clientField, gbc);
        
        // Numéro de facture
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel factureLabel = new JLabel("N° Facture:");
        factureLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        fieldsPanel.add(factureLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 5;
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
        
     // Bouton "Enregistrer la vente"
     // CORRECTION POUR LES BOUTONS DANS VenteDialog.java
     // Remplacer la section des boutons (lignes environ 200-230) par ce code :

     // Panel des boutons
     JPanel buttonPanel1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
     buttonPanel1.setBorder(new EmptyBorder(10, 20, 20, 20));

     // Bouton "Enregistrer la vente" - VERSION HAUTE LISIBILITÉ
     JButton saveBtn = new JButton("Enregistrer la vente");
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
     saveBtn.addActionListener(e -> saveVente());
     cancelBtn.addActionListener(e -> dispose());
    }
    
    private void setupEventListeners() {
        // Calcul automatique du total et vérification du stock
        quantField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updateTotal();
                checkStock();
            }
        });
        
        prixField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updateTotal();
            }
        });
        
        // Mise à jour du stock disponible lors du changement de produit
        produitCombo.addActionListener(e -> {
            updateStockDisplay();
            updatePrixSuggere();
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
    
    private void updateStockDisplay() {
        try {
            String selectedItem = (String) produitCombo.getSelectedItem();
            if (selectedItem != null) {
                String ref = selectedItem.split(" - ")[0];
                Produit p = produitDao.findByRef(ref);
                if (p != null) {
                    stockLabel.setText(String.format("Stock disponible: %d unités", p.getQuantite()));
                    if (p.getQuantite() <= 0) {
                        stockLabel.setForeground(Color.RED);
                    } else if (p.getQuantite() <= 5) {
                        stockLabel.setForeground(new Color(255, 140, 0));
                    } else {
                        stockLabel.setForeground(new Color(0, 150, 0));
                    }
                }
            }
        } catch (SQLException e) {
            stockLabel.setText("Stock: Erreur de chargement");
            stockLabel.setForeground(Color.RED);
        }
    }
    
    private void updatePrixSuggere() {
        try {
            String selectedItem = (String) produitCombo.getSelectedItem();
            if (selectedItem != null) {
                String ref = selectedItem.split(" - ")[0];
                Produit p = produitDao.findByRef(ref);
                if (p != null) {
                    prixField.setText(String.valueOf((int)p.getPrixVente()));
                    updateTotal();
                }
            }
        } catch (SQLException e) {
            // Ignorer l'erreur, le champ reste vide
        }
    }
    
    private void checkStock() {
        try {
            String quantText = quantField.getText().trim();
            String selectedItem = (String) produitCombo.getSelectedItem();
            
            if (!quantText.isEmpty() && selectedItem != null) {
                int quantiteVoulue = Integer.parseInt(quantText);
                String ref = selectedItem.split(" - ")[0];
                Produit p = produitDao.findByRef(ref);
                
                if (p != null && quantiteVoulue > p.getQuantite()) {
                    quantField.setBackground(new Color(255, 200, 200));
                    stockLabel.setText(String.format("⚠️ Stock insuffisant! Disponible: %d, Demandé: %d", 
                                                    p.getQuantite(), quantiteVoulue));
                    stockLabel.setForeground(Color.RED);
                } else {
                    quantField.setBackground(Color.WHITE);
                    updateStockDisplay();
                }
            } else {
                quantField.setBackground(Color.WHITE);
            }
        } catch (NumberFormatException | SQLException e) {
            // Ignorer les erreurs de format
        }
    }
    
    private void saveVente() {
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
            String ref = selectedItem.split(" - ")[0];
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
            
            // Vérifier le produit et le stock
            Produit p = produitDao.findByRef(ref);
            if (p == null) { 
                showError("Produit introuvable dans la base de données"); 
                return; 
            }
            
            if (p.getQuantite() < q) { 
                showError(String.format("Stock insuffisant!\nStock disponible: %d\nQuantité demandée: %d", 
                                      p.getQuantite(), q));
                quantField.requestFocus();
                return; 
            }
            
            String date = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
            
            // Créer la vente avec les informations optionnelles
            Vente v = new Vente(p.getId(), q, pu, date, 
                              clientField.getText().trim(), 
                              factureField.getText().trim());
            
            // Enregistrer la vente et mettre à jour le stock
            venteDao.addVente(v);
            produitDao.changeStock(p.getId(), -q); // retire le stock
            
            // Message de confirmation
            JOptionPane.showMessageDialog(this, 
                String.format("Vente enregistrée avec succès!\n\n" +
                            "Produit: %s\n" +
                            "Quantité: %d\n" +
                            "Prix unitaire: %,d FCFA\n" +
                            "Total: %,d FCFA\n\n" +
                            "Stock restant: %d", 
                            p.getNom(), q, (int)pu, (int)(q*pu), (p.getQuantite()-q)),
                "Vente enregistrée", 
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
                if (p.getQuantite() > 0) { // Ne montrer que les produits en stock
                    produitCombo.addItem(p.getRef() + " - " + p.getNom());
                }
            }
            
            if (produitCombo.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, 
                    "Aucun produit en stock disponible pour la vente.\nVeuillez d'abord réapprovisionner votre stock.",
                    "Aucun produit en stock", JOptionPane.WARNING_MESSAGE);
                dispose();
            } else {
                updateStockDisplay();
                updatePrixSuggere();
            }
        } catch (SQLException e) { 
            e.printStackTrace();
            showError("Erreur lors du chargement des produits: " + e.getMessage());
        }
    }
}