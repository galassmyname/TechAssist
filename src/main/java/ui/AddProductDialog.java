package ui;

import dao.ProduitDao;
import model.Produit;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class AddProductDialog extends JDialog {
    private JTextField refField = new JTextField(20);
    private JTextField nomField = new JTextField(20);
    private JTextField paField = new JTextField(10);
    private JTextField pvField = new JTextField(10);
    private JTextField qField = new JTextField(5);
    private ProduitDao Dao;

    public AddProductDialog(Window owner, Produit p, ProduitDao Dao) {
        super(owner, "Produit", ModalityType.APPLICATION_MODAL);
        this.Dao = Dao;
        setLayout(new GridLayout(6,2,5,5));
        add(new JLabel("Réf:")); add(refField);
        add(new JLabel("Nom:")); add(nomField);
        add(new JLabel("Prix achat:")); add(paField);
        add(new JLabel("Prix vente:")); add(pvField);
        add(new JLabel("Quantité:")); add(qField);

        JButton save = new JButton("Enregistrer");
        JButton cancel = new JButton("Annuler");
        add(save); add(cancel);
        pack();
        setLocationRelativeTo(owner);

        if (p != null) {
            refField.setText(p.getRef());
            refField.setEnabled(false); 
            nomField.setText(p.getNom());
            paField.setText(String.valueOf(p.getPrixAchat()));
            pvField.setText(String.valueOf(p.getPrixVente()));
            qField.setText(String.valueOf(p.getQuantite()));
        }
     else {
        // Pour un nouveau produit, la référence est modifiable
        refField.setEnabled(true);
    }

        save.addActionListener(e -> {
            try {
                String ref = refField.getText().trim();
                String nom = nomField.getText().trim();
                double pa = Double.parseDouble(paField.getText().trim());
                double pv = Double.parseDouble(pvField.getText().trim());
                int q = Integer.parseInt(qField.getText().trim());

                // Validation de la référence
                if (ref.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "La référence ne peut pas être vide");
                    return;
                }

                Produit prod;
                if (p == null) { // Nouveau produit
                    // Vérifie si la référence existe déjà
                    if (Dao.referenceExists(ref)) {
                        JOptionPane.showMessageDialog(this, "Cette référence existe déjà");
                        return;
                    }
                    prod = new Produit(ref, nom, pa, pv, q);
                    Dao.addProduit(prod);
                } else { // Modification de produit existant
                    prod = new Produit(p.getId(), ref, nom, pa, pv, q, p.getDateCreation(), null);
                    Dao.updateProduit(prod);
                }
                dispose();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur DB: " + ex.getMessage());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Vérifiez les nombres");
            }
        });

        cancel.addActionListener(e -> dispose());
    }
}
