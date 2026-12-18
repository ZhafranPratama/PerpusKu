package com.perpusku.util;

import javax.servlet.ServletContext;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utilitas koneksi JDBC untuk database MySQL db_perpustakaan.
 */
public class DBConnection {

    private static String url = "jdbc:mysql://localhost:3306/db_perpustakaan?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static String user = "root";
    private static String password = "ADMIN";
    private static boolean initialized = false;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver tidak ditemukan di classpath.", e);
        }
    }

    public static synchronized void init(ServletContext context) {
        if (initialized || context == null) {
            return;
        }
        try (InputStream is = context.getResourceAsStream("/WEB-INF/db.properties")) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                url = props.getProperty("db.url", url).trim();
                user = props.getProperty("db.user", user).trim();
                password = props.getProperty("db.password", password);
                initialized = true;
            }
        } catch (IOException ignored) {
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Membuat ID berikutnya dengan format PREFIX + 3 digit (mis. TRX-015).
     * Nama tabel/kolom hanya berasal dari konstanta internal DAO.
     */
    public static String nextId(Connection conn, String table, String column, String prefix) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(" + column + ", " + (prefix.length() + 1) + ") AS UNSIGNED)), 0) "
                + "FROM " + table + " WHERE " + column + " LIKE ?";
        try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                long last = rs.next() ? rs.getLong(1) : 0;
                return String.format("%s%03d", prefix, last + 1);
            }
        }
    }

    public static String getUrl() {
        return url;
    }
}
