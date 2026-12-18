package com.perpusku.controller;

import com.perpusku.util.DBConnection;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Menginisialisasi konfigurasi koneksi JDBC saat aplikasi web dimulai oleh Tomcat.
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        DBConnection.init(sce.getServletContext());
    }
}
