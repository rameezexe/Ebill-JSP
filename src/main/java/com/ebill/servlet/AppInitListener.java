package com.ebill.servlet;

import com.ebill.util.DBConnection;
import com.ebill.util.DatabaseSetup;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Application lifecycle listener that initializes the database
 * when the application starts and cleans up on shutdown.
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("==============================================");
        System.out.println("E-Bill Management Application Starting...");
        System.out.println("==============================================");

        // Initialize database tables and sample data
        DatabaseSetup.initialize();

        System.out.println("==============================================");
        System.out.println("Application initialized successfully!");
        System.out.println("==============================================");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("E-Bill Management Application Shutting Down...");
        DBConnection.closeConnection();
        System.out.println("Database connection closed.");
    }
}
