package ui;

import dao.AchatDao;
import dao.VenteDao;
import dao.ProduitDao;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class ComptabilitePanel extends JPanel {
    private AchatDao achatDao = new AchatDao();
    private VenteDao venteDao = new VenteDao();
    private ProduitDao produitDao = new ProduitDao();
    private JTabbedPane tabsCompta;
    
    // Références directes aux composants pour éviter les problèmes de cast
    private JTable resumeTable;
    private DefaultTableModel resumeModel;
    private JComboBox<String> periodeCombo;

    public ComptabilitePanel() {
        setLayout(new BorderLayout());
        
        // Barre d'outils
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("Actualiser");
        JButton exportBtn = new JButton("Exporter PDF");
        periodeCombo = new JComboBox<>(new String[]{
            "Mois courant", "6 derniers mois", "12 derniers mois", "Année courante", "Toutes données"
        });
        
        toolbar.add(new JLabel("Période:"));
        toolbar.add(periodeCombo);
        toolbar.add(refreshBtn);
        toolbar.add(exportBtn);
        add(toolbar, BorderLayout.NORTH);

        // Onglets de comptabilité
        tabsCompta = new JTabbedPane();
        
        // Onglet Résumé
        tabsCompta.addTab("Résumé", createResumePanel());
        
        // Onglet Évolution mensuelle
        tabsCompta.addTab("Évolution", createEvolutionPanel());
        
        // Onglet Analyse produits
        tabsCompta.addTab("Produits", createAnalyseProduitsPanel());
        
        // Onglet Bénéfices
        tabsCompta.addTab("Bénéfices", createBeneficesPanel());
        
        add(tabsCompta, BorderLayout.CENTER);

        // Actions
        refreshBtn.addActionListener(e -> refreshAllData());
        exportBtn.addActionListener(e -> exportToPDF());
        periodeCombo.addActionListener(e -> refreshAllData());
        
        // Chargement initial
        refreshAllData();
    }

    private JPanel createResumePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Tableau de résumé - créer les références directement
        resumeModel = new DefaultTableModel(
            new String[]{"Indicateur", "Valeur", "Évolution"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        resumeTable = new JTable(resumeModel);
        JScrollPane tableScrollPane = new JScrollPane(resumeTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Tableau de bord"));
        
        // Panel des graphiques
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2));
        chartsPanel.setBorder(BorderFactory.createTitledBorder("Répartition"));
        
        // Ajout avec des noms de contraintes
        panel.add(tableScrollPane, BorderLayout.CENTER);
        panel.add(chartsPanel, BorderLayout.SOUTH);
      
        return panel;
    }

    private JPanel createEvolutionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        JFreeChart chart = ChartFactory.createLineChart(
            "Évolution Recettes vs Dépenses",
            "Mois",
            "Montant (FCFA)",
            dataset
        );
        
        // Personnalisation du graphique
        // Personnalisation avancée du graphique
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        
        // Rotation des étiquettes de l'axe des abscisses (mois)
        plot.getDomainAxis().setCategoryLabelPositions(
            CategoryLabelPositions.UP_45 // Rotation à 45 degrés
        );
        plot.getDomainAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 10));
        plot.getRangeAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 10));
        
        ChartPanel chartPanel = new ChartPanel(chart) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(800, 400);
            }
        };
        
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createAnalyseProduitsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Tableau des produits les plus vendus/rentables
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Produit", "Qté Vendue", "CA", "Marge", "Rentabilité %"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Analyse par produit"));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createBeneficesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        JFreeChart chart = ChartFactory.createBarChart(
            "Bénéfices Mensuels",
            "Mois",
            "Bénéfice (FCFA)",
            dataset
        );
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        
        // Rotation des étiquettes de l'axe des abscisses (mois)
        plot.getDomainAxis().setCategoryLabelPositions(
            CategoryLabelPositions.UP_45 // Rotation à 45 degrés
        );
        
        
        plot.getDomainAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 10));
        plot.getRangeAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 10));
        
        ChartPanel chartPanel = new ChartPanel(chart) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(800, 400);
            }
        };
        
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private void refreshAllData() {
        try {
            updateResumeData();
            updateEvolutionData();
            updateAnalyseProduitsData();
            updateBeneficesData();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Erreur lors du chargement des données: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateResumeData() throws SQLException {
        resumeModel.setRowCount(0);
        
        double totalRecettes = venteDao.totalRecettesGlobal();
        double totalDepenses = achatDao.totalDepensesGlobal();
        double benefice = totalRecettes - totalDepenses;
        double margeGlobale = totalRecettes > 0 ? (benefice / totalRecettes) * 100 : 0;
        double valeurStock = produitDao.getValeurStockTotal();
        int nbProduits = produitDao.getTotalProduits();
        
        String moisCourant = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        double recettesMoisCourant = venteDao.totalRecettesParMois(moisCourant);
        double depensesMoisCourant = achatDao.totalDepensesParMois(moisCourant);
        
        // Modification des formats ici
        resumeModel.addRow(new Object[]{"Recettes totales", String.format("%,d FCFA", (int)totalRecettes), ""});
        resumeModel.addRow(new Object[]{"Dépenses totales", String.format("%,d FCFA", (int)totalDepenses), ""});
        resumeModel.addRow(new Object[]{"Bénéfice total", String.format("%,d FCFA", (int)benefice), ""});
        resumeModel.addRow(new Object[]{"Marge globale", String.format("%.1f %%", margeGlobale), ""});
        resumeModel.addRow(new Object[]{"Valeur du stock", String.format("%,d FCFA", (int)valeurStock), ""});
        resumeModel.addRow(new Object[]{"Nombre de produits", String.valueOf(nbProduits), ""});
        resumeModel.addRow(new Object[]{"CA mois courant", String.format("%,d FCFA", (int)recettesMoisCourant), ""});
        resumeModel.addRow(new Object[]{"Dépenses mois courant", String.format("%,d FCFA", (int)depensesMoisCourant), ""});
    }

    private void updateEvolutionData() throws SQLException {
        JPanel evolutionPanel = (JPanel) tabsCompta.getComponentAt(1);
        ChartPanel chartPanel = (ChartPanel) evolutionPanel.getComponent(0);
        JFreeChart chart = chartPanel.getChart();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        // Déterminer le nombre de mois à afficher selon la sélection
        int nbMois = 12; // Par défaut 12 mois
        String periode = (String) periodeCombo.getSelectedItem();
        
        if (periode.equals("Mois courant")) {
            nbMois = 1;
        } else if (periode.equals("6 derniers mois")) {
            nbMois = 6;
        } else if (periode.equals("Année courante")) {
            nbMois = LocalDate.now().getMonthValue();
        } else if (periode.equals("Toutes données")) {
            nbMois = 60; // 5 ans
        }
        
        // Données des n derniers mois
        LocalDate now = LocalDate.now();
        for (int i = nbMois-1; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            String yearMonth = date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            String displayMonth = date.format(DateTimeFormatter.ofPattern("MM/yyyy"));
            
            double recettes = venteDao.totalRecettesParMois(yearMonth);
            double depenses = achatDao.totalDepensesParMois(yearMonth);
            
            dataset.addValue(recettes, "Recettes", displayMonth);
            dataset.addValue(depenses, "Dépenses", displayMonth);
        }
        
        chart.getCategoryPlot().setDataset(dataset);
    }

    private void updateAnalyseProduitsData() throws SQLException {
        // À implémenter selon vos besoins spécifiques
        // Nécessiterait des méthodes supplémentaires dans les DAO
    }

    private void updateBeneficesData() throws SQLException {
        JPanel beneficesPanel = (JPanel) tabsCompta.getComponentAt(3);
        ChartPanel chartPanel = (ChartPanel) beneficesPanel.getComponent(0);
        JFreeChart chart = chartPanel.getChart();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        // Déterminer le nombre de mois à afficher selon la sélection
        int nbMois = 12; // Par défaut 12 mois
        String periode = (String) periodeCombo.getSelectedItem();
        
        if (periode.equals("Mois courant")) {
            nbMois = 1;
        } else if (periode.equals("6 derniers mois")) {
            nbMois = 6;
        } else if (periode.equals("Année courante")) {
            nbMois = LocalDate.now().getMonthValue();
        } else if (periode.equals("Toutes données")) {
            nbMois = 60; // 5 ans
        }
        
        // Bénéfices des n derniers mois
        LocalDate now = LocalDate.now();
        for (int i = nbMois-1; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            String yearMonth = date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            String displayMonth = date.format(DateTimeFormatter.ofPattern("MM/yyyy"));
            
            double recettes = venteDao.totalRecettesParMois(yearMonth);
            double depenses = achatDao.totalDepensesParMois(yearMonth);
            double benefice = recettes - depenses;
            
            dataset.addValue(benefice, "Bénéfice", displayMonth);
        }
        
        chart.getCategoryPlot().setDataset(dataset);
    }

    private void exportToPDF() {
        JOptionPane.showMessageDialog(this, 
            "Fonctionnalité d'export PDF à implémenter avec iText ou Apache PDFBox",
            "Export PDF", JOptionPane.INFORMATION_MESSAGE);
    }
}