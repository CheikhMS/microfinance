package sn.iage.isi.microfinance.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import sn.iage.isi.microfinance.config.DataInitializer;

/**
 * Listener exécuté au démarrage de l'application pour initialiser les données de test.
 */
@WebListener
public class ApplicationStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("Démarrage de l'application MicroBank Manager...");
        DataInitializer.initializeUsers();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Arrêt de l'application MicroBank Manager.");
    }
}
