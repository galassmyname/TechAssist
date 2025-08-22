package app;

import db.DBHelper;
import dao.VenteDao;
import dao.AchatDao;
import dao.ProduitDao;
import ui.AchatDialog;
import ui.ComptabilitePanel;
import ui.ProductPanel;
import ui.StockPanel;
import ui.VenteDialog;
import ui.VentePanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {
    private JTabbedPane tabs;
    private ProductPanel productPanel;
    private StockPanel stockPanel;
    private ComptabilitePanel comptaPanel;
    private VentePanel ventePanel; 
    private JPanel accueil;
    
    // DAOs pour les statistiques
    private VenteDao venteDao = new VenteDao();
    private AchatDao achatDao = new AchatDao();
    private ProduitDao produitDao = new ProduitDao();
    
    // Composants pour les statistiques
    private JLabel totalVentesLabel;
    private JLabel totalAchatsLabel;
    private JLabel beneficeLabel;
    private JLabel stockValueLabel;
    private JLabel dateLabel;

    public MainFrame() {
        super("Gestion de Vente - Tech Assist ");
        initializeFrame();
        createMenuBar();
        createToolBar();
        createTabbedPane();
        createStatusBar();
        setupEventHandlers();
        
        // Chargement initial des données
        SwingUtilities.invokeLater(this::updateStatistics);
    }

    private void initializeFrame() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Icône de l'application (optionnel)
        try {
            // setIconImage(Toolkit.getDefaultToolkit().getImage("icon.png"));
        } catch (Exception e) {
            // Ignorer si pas d'icône
        }
        
        // Look and Feel moderne
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            System.err.println("Impossible de définir le Look and Feel: " + e.getMessage());
        }
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        // Menu Fichier
        JMenu fichierMenu = new JMenu("Fichier");
        fichierMenu.setMnemonic('F');
        
        JMenuItem nouvelAchat = new JMenuItem("Nouvel Achat");
        nouvelAchat.setAccelerator(KeyStroke.getKeyStroke("ctrl A"));
        nouvelAchat.setIcon(createColorIcon(Color.GREEN, 16, 16));
        
        JMenuItem nouvelleVente = new JMenuItem("Nouvelle Vente");
        nouvelleVente.setAccelerator(KeyStroke.getKeyStroke("ctrl V"));
        nouvelleVente.setIcon(createColorIcon(Color.BLUE, 16, 16));
        
        JMenuItem exporterDonnees = new JMenuItem("Exporter Données");
        exporterDonnees.setIcon(createColorIcon(Color.ORANGE, 16, 16));
        
        JMenuItem quitter = new JMenuItem("Quitter");
        quitter.setAccelerator(KeyStroke.getKeyStroke("ctrl Q"));
        quitter.setIcon(createColorIcon(Color.RED, 16, 16));
        
        fichierMenu.add(nouvelAchat);
        fichierMenu.add(nouvelleVente);
        fichierMenu.addSeparator();
        fichierMenu.add(exporterDonnees);
        fichierMenu.addSeparator();
        fichierMenu.add(quitter);
        
        // Menu Affichage
        JMenu affichageMenu = new JMenu("Affichage");
        affichageMenu.setMnemonic('A');
        
        JMenuItem actualiser = new JMenuItem("Actualiser");
        actualiser.setAccelerator(KeyStroke.getKeyStroke("F5"));
        actualiser.setIcon(createColorIcon(Color.CYAN, 16, 16));
        
        JMenuItem pleinEcran = new JMenuItem("Mode Plein Écran");
        pleinEcran.setAccelerator(KeyStroke.getKeyStroke("F11"));
        
        affichageMenu.add(actualiser);
        affichageMenu.add(pleinEcran);
        
        // Menu Aide
        JMenu aideMenu = new JMenu("Aide");
        aideMenu.setMnemonic('H');
        
        JMenuItem apropos = new JMenuItem("À Propos");
        JMenuItem aide = new JMenuItem("Aide");
        
        aideMenu.add(aide);
        aideMenu.addSeparator();
        aideMenu.add(apropos);
        
        menuBar.add(fichierMenu);
        menuBar.add(affichageMenu);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(aideMenu);
        
        // Actions
        nouvelAchat.addActionListener(e -> openAchatDialog());
        nouvelleVente.addActionListener(e -> openVenteDialog());
        exporterDonnees.addActionListener(e -> exportData());
        quitter.addActionListener(e -> confirmExit());
        actualiser.addActionListener(e -> refreshAllPanels());
        pleinEcran.addActionListener(e -> toggleFullScreen());
        apropos.addActionListener(e -> showAbout());
        aide.addActionListener(e -> showHelp());
        
        setJMenuBar(menuBar);
    }

    private void createToolBar() {
        JToolBar toolBar = new JToolBar("Outils Principal");
        toolBar.setRollover(true);
        toolBar.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        // Boutons avec icônes colorées
        JButton btnAchat = createStyledButton("Nouvel Achat", Color.GREEN);
        JButton btnVente = createStyledButton("Nouvelle Vente", Color.BLUE);
        JButton btnRefresh = createStyledButton("Actualiser", Color.CYAN);
        JButton btnStats = createStyledButton("Statistiques", Color.MAGENTA);
        
        toolBar.add(btnAchat);
        toolBar.add(btnVente);
        toolBar.addSeparator();
        toolBar.add(btnRefresh);
        toolBar.add(btnStats);
        toolBar.addSeparator();
        
        // Indicateurs en temps réel
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        statsPanel.setOpaque(false);
        
        totalVentesLabel = new JLabel("Ventes: 0 FCFA");
        totalAchatsLabel = new JLabel("Achats: 0 FCFA");
        beneficeLabel = new JLabel("Bénéfice: 0 FCFA");
        stockValueLabel = new JLabel("Stock: 0 FCFA");
        
        // Style des labels
        Font labelFont = new Font(Font.SANS_SERIF, Font.BOLD, 12);
        totalVentesLabel.setFont(labelFont);
        totalVentesLabel.setForeground(new Color(0, 150, 0));
        totalAchatsLabel.setFont(labelFont);
        totalAchatsLabel.setForeground(new Color(200, 100, 0));
        beneficeLabel.setFont(labelFont);
        beneficeLabel.setForeground(new Color(0, 100, 200));
        stockValueLabel.setFont(labelFont);
        stockValueLabel.setForeground(new Color(150, 0, 150));
        
        statsPanel.add(totalVentesLabel);
        statsPanel.add(new JSeparator(JSeparator.VERTICAL));
        statsPanel.add(totalAchatsLabel);
        statsPanel.add(new JSeparator(JSeparator.VERTICAL));
        statsPanel.add(beneficeLabel);
        statsPanel.add(new JSeparator(JSeparator.VERTICAL));
        statsPanel.add(stockValueLabel);
        
        toolBar.add(Box.createHorizontalGlue());
        toolBar.add(statsPanel);
        
        // Actions
        btnAchat.addActionListener(e -> openAchatDialog());
        btnVente.addActionListener(e -> openVenteDialog());
        btnRefresh.addActionListener(e -> refreshAllPanels());
        btnStats.addActionListener(e -> showDetailedStats());
        
        add(toolBar, BorderLayout.NORTH);
    }

    private void createTabbedPane() {
        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        tabs.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        refreshAllPanels();
        add(tabs, BorderLayout.CENTER);
    }

    private void createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedBevelBorder(),
            new EmptyBorder(5, 10, 5, 10)
        ));
        statusBar.setBackground(new Color(240, 240, 240));
        
        JLabel statusLabel = new JLabel("Prêt");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        
        dateLabel = new JLabel();
        dateLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        updateDateTime();
        
        // Timer pour mettre à jour l'heure
        Timer timeTimer = new Timer(1000, e -> updateDateTime());
        timeTimer.start();
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(dateLabel, BorderLayout.EAST);
        
        add(statusBar, BorderLayout.SOUTH);
    }

    private void refreshAllPanels() {
        tabs.removeAll();
        
        // Recréer les panels
        productPanel = new ProductPanel();
        stockPanel = new StockPanel();
        comptaPanel = new ComptabilitePanel();
        ventePanel = new VentePanel();

        // Panel d'accueil amélioré
        if (accueil == null) {
            accueil = createWelcomePanel();
        }

        // Ajouter les onglets avec icônes
        tabs.addTab("🏠 Accueil", accueil);
        tabs.addTab("📦 Produits", productPanel);
        tabs.addTab("⚠️ Stock Faible", stockPanel);
        tabs.addTab("💰 Ventes", ventePanel);
        tabs.addTab("📊 Comptabilité", comptaPanel);
        
        // Sélectionner l'accueil par défaut
        tabs.setSelectedIndex(0);
        
        // Mettre à jour les statistiques
        updateStatistics();
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Titre de bienvenue
        JLabel titleLabel = new JLabel("Bienvenue Abdou", SwingConstants.CENTER);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 100, 200));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        // Panel des raccourcis
        JPanel shortcutsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        shortcutsPanel.setBorder(BorderFactory.createTitledBorder("Raccourcis"));
        
        JButton quickSaleBtn = createQuickActionButton("Nouvelle Vente", "💰", Color.BLUE);
        JButton quickPurchaseBtn = createQuickActionButton("Nouvel Achat", "🛒", Color.BLUE);
        JButton productsBtn = createQuickActionButton("Gérer Produits", "📦", Color.BLUE);
        JButton stockBtn = createQuickActionButton("Stock Faible", "⚠️", Color.BLUE);
        JButton reportsBtn = createQuickActionButton("Rapports", "📊", Color.BLUE);

        
        shortcutsPanel.add(quickSaleBtn);
        shortcutsPanel.add(quickPurchaseBtn);
        shortcutsPanel.add(productsBtn);
        shortcutsPanel.add(stockBtn);
        shortcutsPanel.add(reportsBtn);
     
        
        // Panel des informations
        JPanel infoPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        infoPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        // Résumé rapide
        JTextArea quickSummary = new JTextArea();
        quickSummary.setEditable(false);
        quickSummary.setBackground(new Color(250, 250, 250));
        quickSummary.setBorder(BorderFactory.createTitledBorder("Résumé Rapide"));
        quickSummary.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        // Conseils
        JTextArea tipsArea = new JTextArea();
        tipsArea.setEditable(false);
        tipsArea.setBackground(new Color(240, 255, 240));
        tipsArea.setBorder(BorderFactory.createTitledBorder("Conseils du Jour"));
        tipsArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        tipsArea.setText(getTipOfTheDay());
        
        infoPanel.add(new JScrollPane(quickSummary));
        infoPanel.add(new JScrollPane(tipsArea));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(shortcutsPanel, BorderLayout.CENTER);
        panel.add(infoPanel, BorderLayout.SOUTH);
        
        // Actions des raccourcis
        quickSaleBtn.addActionListener(e -> openVenteDialog());
        quickPurchaseBtn.addActionListener(e -> openAchatDialog());
        productsBtn.addActionListener(e -> tabs.setSelectedIndex(1));
        stockBtn.addActionListener(e -> tabs.setSelectedIndex(2));
        reportsBtn.addActionListener(e -> tabs.setSelectedIndex(4));
    
        
        return panel;
    }

    // Méthodes utilitaires pour l'interface
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setIcon(createColorIcon(color, 16, 16)); // Icône plus petite
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.BLACK); // Texte noir pour plus de contraste
        button.setBackground(Color.WHITE); // Fond blanc
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(130, 35));
        return button;
    }


    private JButton createQuickActionButton(String text, String emoji, Color color) {
        JButton button = new JButton("<html><center>" + emoji + "<br><b>" + text + "</b></center></html>");
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setBackground(Color.WHITE);
        button.setForeground(color.darker().darker()); // Texte plus foncé
        button.setPreferredSize(new Dimension(150, 80));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedBevelBorder(),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        button.setFocusPainted(false);
        button.setOpaque(true);
        return button;
    }
    private Icon createColorIcon(Color color, int width, int height) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(color);
                g.fillOval(x, y, width, height);
                g.setColor(color.darker());
                g.drawOval(x, y, width, height);
            }
            public int getIconWidth() { return width; }
            public int getIconHeight() { return height; }
        };
    }

    private void setupEventHandlers() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
        
        // Timer pour mettre à jour les statistiques périodiquement
        Timer statsTimer = new Timer(30000, e -> updateStatistics()); // Toutes les 30 secondes
        statsTimer.start();
    }

    private void updateStatistics() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            double totalVentes, totalAchats, valeurStock;
            
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    totalVentes = venteDao.totalRecettesGlobal();
                    totalAchats = achatDao.totalDepensesGlobal();
                    valeurStock = produitDao.getValeurStockTotal();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                return null;
            }
            
            @Override
            protected void done() {
                double benefice = totalVentes - totalAchats;
                
                totalVentesLabel.setText(String.format("Ventes: %,d FCFA", (int)totalVentes));
                totalAchatsLabel.setText(String.format("Achats: %,d FCFA", (int)totalAchats));
                beneficeLabel.setText(String.format("Bénéfice: %,d FCFA", (int)benefice));
                stockValueLabel.setText(String.format("Stock: %,d FCFA", (int)valeurStock));
                
                // Couleur du bénéfice selon le résultat
                if (benefice > 0) {
                    beneficeLabel.setForeground(new Color(0, 150, 0));
                } else if (benefice < 0) {
                    beneficeLabel.setForeground(Color.RED);
                } else {
                    beneficeLabel.setForeground(Color.GRAY);
                }
            }
        };
        worker.execute();
    }

    private void updateDateTime() {
        if (dateLabel != null) {
            String dateTime = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
            );
            dateLabel.setText(dateTime);
        }
    }

    private String getTipOfTheDay() {
        String[] tips = {
            "💡 Surveillez régulièrement votre stock pour éviter les ruptures.",
            "📈 Analysez vos ventes mensuelles dans l'onglet Comptabilité.",
            "🎯 Concentrez-vous sur les produits les plus rentables.",
            "📊 Exportez vos données régulièrement pour les sauvegarder.",
            "⚡ Utilisez les raccourcis clavier pour aller plus vite.",
            "🔄 Actualisez les données avec F5 après chaque transaction.",
            "📋 Tenez un registre des fournisseurs fiables.",
            "💰 Optimisez vos marges en négociant les prix d'achat."
        };
        
        int randomIndex = (int) (Math.random() * tips.length);
        return tips[randomIndex];
    }

    // Méthodes d'action
    private void openAchatDialog() {
        AchatDialog dlg = new AchatDialog(this);
        dlg.setVisible(true);
        refreshAllPanels();
    }

    private void openVenteDialog() {
        VenteDialog dlg = new VenteDialog(this);
        dlg.setVisible(true);
        refreshAllPanels();
    }

    private void exportData() {
        JOptionPane.showMessageDialog(this, 
            "Fonctionnalité d'export à implémenter\n" +
            "Formats possibles: Excel, PDF, CSV",
            "Export de Données", JOptionPane.INFORMATION_MESSAGE);
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Êtes-vous sûr de vouloir quitter ?",
            "Confirmation de Sortie",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void toggleFullScreen() {
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (device.getFullScreenWindow() == null) {
            device.setFullScreenWindow(this);
        } else {
            device.setFullScreenWindow(null);
        }
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "Tech Assist Pro v2.0\n" +
            "Système de Gestion de Vente\n\n" +
            "Développé avec Java Swing\n" +
            "Base de données SQLite\n\n" +
            "© 2024 - Tous droits réservés",
            "À Propos",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void showHelp() {
        JOptionPane.showMessageDialog(this,
            "Guide d'utilisation rapide:\n\n" +
            "• Ctrl+A : Nouvel achat\n" +
            "• Ctrl+V : Nouvelle vente\n" +
            "• F5 : Actualiser\n" +
            "• F11 : Mode plein écran\n\n" +
            "Utilisez les onglets pour naviguer\n" +
            "entre les différentes sections.",
            "Aide",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDetailedStats() {
        tabs.setSelectedIndex(4); // Aller à l'onglet Comptabilité
    }

    private void showSettings() {
        JOptionPane.showMessageDialog(this,
            "Paramètres à implémenter:\n" +
            "• Seuils d'alerte stock\n" +
            "• Préférences d'affichage\n" +
            "• Configuration imprimante\n" +
            "• Sauvegarde automatique",
            "Paramètres",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        // Configuration pour de meilleures performances
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        
        // Initialiser la base de données
        DBHelper.initialize();

        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame mf = new MainFrame();
                mf.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Erreur lors du démarrage: " + e.getMessage(),
                    "Erreur Critique", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}