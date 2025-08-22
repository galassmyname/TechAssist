package ui;

import dao.ProduitDao;
import model.Produit;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class StockPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private ProduitDao Dao = new ProduitDao();

    public StockPanel() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new Object[]{"Réf","Nom","Quantité"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton acheterBtn = new JButton("Acheter (réapprovisionner)");
        top.add(acheterBtn);
        add(top, BorderLayout.NORTH);

        loadLowStock();

        acheterBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) { JOptionPane.showMessageDialog(this, "Sélectionne un produit"); return; }
            AchatDialog dlg = new AchatDialog(SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            loadLowStock();
        });
    }

    private void loadLowStock() {
        model.setRowCount(0);
        try {
            List<Produit> list = Dao.getLowStock(2);
            for (Produit p : list) {
                model.addRow(new Object[]{p.getRef(), p.getNom(), p.getQuantite()});
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
