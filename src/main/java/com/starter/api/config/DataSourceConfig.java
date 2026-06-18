package com.starter.api.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Value("${db.driver:mysql}")
    private String driver;

    @Value("${db.host:127.0.0.1}")
    private String host;

    @Value("${db.port:3306}")
    private String port;

    @Value("${db.name:starter_db}")
    private String dbName;

    @Value("${db.user:root}")
    private String user;

    @Value("${db.pass:}")
    private String pass;

    @Value("${db.sslmode:disable}")
    private String sslMode;

    @Bean
    @Primary
    public DataSource dataSource() {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(buildUrl());
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setDriverClassName(driverClass());
        cfg.setMaximumPoolSize(10);
        cfg.setMinimumIdle(2);
        return new HikariDataSource(cfg);
    }

    private String buildUrl() {
        return switch (driver) {
            case "postgres" -> String.format(
                "jdbc:postgresql://%s:%s/%s?sslmode=%s", host, port, dbName, sslMode);
            case "sqlserver" -> String.format(
                "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=false", host, port, dbName);
            case "sqlite" -> String.format("jdbc:sqlite:%s.db", dbName);
            default -> String.format(
                "jdbc:mysql://%s:%s/%s?characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false",
                host, port, dbName);
        };
    }

    private String driverClass() {
        return switch (driver) {
            case "postgres"  -> "org.postgresql.Driver";
            case "sqlserver" -> "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            case "sqlite"    -> "org.sqlite.JDBC";
            default          -> "com.mysql.cj.jdbc.Driver";
        };
    }
}
