package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class DBHelper {
    private static final String URL = "jdbc:sqlite:gestionvente.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            showError("Driver SQLite non trouvé", e);
            System.exit(1);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initialize() {
        // SUPPRIMÉ : ne plus supprimer la base à chaque démarrage
        // deleteDatabaseFile(); // CETTE LIGNE SUPPRIMÉE
        
        try (Connection c = getConnection(); 
             Statement s = c.createStatement()) {
            
            // 1. Activer les fonctionnalités SQLite
            s.execute("PRAGMA foreign_keys = ON;");
            s.execute("PRAGMA journal_mode = WAL;");

            // 2. Créer les tables avec les bonnes colonnes
            createTables(s);

            // 3. Créer les index SEULEMENT après les tables
            createIndexes(s);

            System.out.println("Base de données initialisée avec succès!");

        } catch (SQLException e) {
            showError("Échec de l'initialisation de la base", e);
            System.exit(1);
        }
    }

    private static void createTables(Statement s) throws SQLException {
        // Table produits avec référence textuelle
        s.execute("CREATE TABLE IF NOT EXISTS produits (" +
                 "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                 "reference TEXT NOT NULL UNIQUE, " + // AJOUTÉ : référence textuelle
                 "nom TEXT NOT NULL, " +
                 "prix_achat REAL NOT NULL, " +
                 "prix_vente REAL NOT NULL, " +
                 "quantite INTEGER DEFAULT 0, " +
                 "date_creation TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                 "date_modification TEXT)");

        // Table achats
        s.execute("CREATE TABLE IF NOT EXISTS achats (" +
                 "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                 "produit_id INTEGER NOT NULL, " +
                 "quantite INTEGER NOT NULL, " +
                 "prix_unitaire REAL NOT NULL, " +
                 "montant_total REAL NOT NULL, " + // AJOUTÉ : montant total
                 "date_achat TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                 "fournisseur TEXT, " +
                 "numero_facture TEXT, " +
                 "FOREIGN KEY(produit_id) REFERENCES produits(id) ON DELETE CASCADE)");

        // Table ventes
        s.execute("CREATE TABLE IF NOT EXISTS ventes (" +
                 "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                 "produit_id INTEGER NOT NULL, " +
                 "quantite INTEGER NOT NULL, " +
                 "prix_unitaire REAL NOT NULL, " +
                 "montant_total REAL NOT NULL, " + // AJOUTÉ : montant total
                 "date_vente TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                 "client TEXT, " +
                 "numero_facture TEXT, " +
                 "FOREIGN KEY(produit_id) REFERENCES produits(id) ON DELETE CASCADE)");
    }

    private static void createIndexes(Statement s) throws SQLException {
        // Index pour les références produits
        s.execute("CREATE INDEX IF NOT EXISTS idx_produits_reference ON produits(reference)");
        
        // Index pour la table achats
        s.execute("CREATE INDEX IF NOT EXISTS idx_achats_date ON achats(date_achat)");
        
        // Index pour la table ventes
        s.execute("CREATE INDEX IF NOT EXISTS idx_ventes_date ON ventes(date_vente)");
        
        // Index pour les relations
        s.execute("CREATE INDEX IF NOT EXISTS idx_achats_produit ON achats(produit_id)");
        s.execute("CREATE INDEX IF NOT EXISTS idx_ventes_produit ON ventes(produit_id)");
        
        // Index pour la table produits
        s.execute("CREATE INDEX IF NOT EXISTS idx_produits_nom ON produits(nom)");
    }

    // Cette méthode n'est plus utilisée automatiquement
    public static void resetDatabase() {
        deleteDatabaseFile();
        initialize();
    }

    private static void deleteDatabaseFile() {
        java.io.File dbFile = new java.io.File("gestionvente.db");
        if (dbFile.exists()) {
            if (!dbFile.delete()) {
                showError("Impossible de supprimer l'ancienne base de données", 
                         new Exception("Le fichier est peut-être verrouillé"));
            }
        }
    }

    private static void showError(String message, Exception e) {
        String fullMessage = message + "\nDétail: " + e.getMessage();
        JOptionPane.showMessageDialog(null, 
            fullMessage, 
            "Erreur Critique", 
            JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}