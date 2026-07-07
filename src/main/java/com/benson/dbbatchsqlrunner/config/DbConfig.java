package com.benson.dbbatchsqlrunner.config;

public class DbConfig {
    private final String envName;
    private final String dbUrl;
    private final String username;
    private final String password;

    public DbConfig(String envName, String dbUrl, String username, String password) {
        this.envName = envName;
        this.dbUrl = dbUrl;
        this.username = username;
        this.password = password;
    }

    public String getEnvName() {
        return envName;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
