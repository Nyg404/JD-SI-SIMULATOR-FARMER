package io.github.nyg404.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.cdimascio.dotenv.Dotenv;

import javax.sql.DataSource;

public class DataConnection {
    private static DataConnection instance;

    private static final Dotenv dotenv = Dotenv.load();
    private static final String DB_USER = dotenv.get("DATA_USER");
    private static final String DB_PASSWORD = dotenv.get("DATA_PASSWORD");
    private static final String DB_URL = dotenv.get("DATA_URL"); // пример: jdbc:postgresql://localhost:5432/mydb

    private HikariDataSource dataSource;


    private DataConnection(){
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(DB_URL);
        config.setUsername(DB_USER);
        config.setPassword(DB_PASSWORD);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        dataSource = new HikariDataSource(config);
    }

    public static synchronized DataConnection getInstance(){
        if(instance == null){
            instance = new DataConnection();
        }
        return instance;
    }

    public DataSource getDataSource() {
        return dataSource;
    }
}
