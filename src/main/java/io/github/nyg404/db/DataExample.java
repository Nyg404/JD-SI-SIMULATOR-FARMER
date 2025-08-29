package io.github.nyg404.db;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DataExample {

    public static void createTables() {
        try (Connection conn = DataConnection.getInstance().getDataSource().getConnection();
             Statement stmt = conn.createStatement()) {

            String tableUser = """
                CREATE TABLE IF NOT EXISTS users (
                    id BIGINT PRIMARY KEY,
                    level INT DEFAULT 1,
                    current_xp INT DEFAULT 0,
                    required_xp INT DEFAULT 100
                );
                """;
            stmt.execute(tableUser);

            String tableFarm = """
                CREATE TABLE IF NOT EXISTS farms (
                    id UUID PRIMARY KEY,
                    modules JSONB DEFAULT '{}'
                );
                """;
            stmt.execute(tableFarm);

            String tableOwnerFarms = """
                CREATE TABLE IF NOT EXISTS ownerfarms (
                    user_id BIGINT REFERENCES users(id),
                    farm_id UUID REFERENCES farms(id),
                    chat_id TEXT NOT NULL,
                    PRIMARY KEY (user_id, farm_id, chat_id)
                );
                """;
            stmt.execute(tableOwnerFarms);

            String tableFarmMembers = """
                CREATE TABLE IF NOT EXISTS farm_members (
                    farm_id UUID REFERENCES farms(id),
                    user_id BIGINT REFERENCES users(id),
                    role TEXT NOT NULL DEFAULT 'member',
                    PRIMARY KEY (farm_id, user_id)
                );
                """;
            stmt.execute(tableFarmMembers);

            System.out.println("Все таблицы созданы или уже существуют!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}