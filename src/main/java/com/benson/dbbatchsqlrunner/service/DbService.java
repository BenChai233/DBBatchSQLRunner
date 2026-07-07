package com.benson.dbbatchsqlrunner.service;

import com.benson.dbbatchsqlrunner.config.DbConfig;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class DbService {
    private final SqlScriptParser parser = new SqlScriptParser();

    public List<String> listDatabases(DbConfig config) throws SQLException {
        String baseUrl = UrlUtils.normalizeBaseUrl(config.getDbUrl());
        try (Connection conn = DriverManager.getConnection(baseUrl, config.getUsername(), config.getPassword());
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW DATABASES")) {
            List<String> databases = new ArrayList<>();
            while (rs.next()) {
                databases.add(rs.getString(1));
            }
            return databases;
        }
    }

    public List<String> filterByPrefix(List<String> databases, String prefix) {
        List<String> filtered = new ArrayList<>();
        for (String db : databases) {
            if (db.startsWith(prefix)) {
                filtered.add(db);
            }
        }
        return filtered;
    }

    public void executeForDatabases(DbConfig config, List<String> databases, Path sqlFile,
                                    Consumer<String> logger) throws IOException {
        List<String> statements = parser.parse(sqlFile);
        String baseUrl = UrlUtils.normalizeBaseUrl(config.getDbUrl());

        for (String db : databases) {
            String url = UrlUtils.buildDbUrl(baseUrl, db);
            logger.accept("==> Database: " + db);
            try (Connection conn = DriverManager.getConnection(url, config.getUsername(), config.getPassword());
                 Statement stmt = conn.createStatement()) {
                for (String sql : statements) {
                    stmt.execute(sql);
                }
                logger.accept("OK: " + db + " (" + statements.size() + " statements)");
            } catch (SQLException ex) {
                logger.accept("FAILED: " + db + " - " + ex.getMessage());
            }
        }
    }
}
