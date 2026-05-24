package me.ltommi.ashenMenus.utils;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.Bukkit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {

    private HikariDataSource dataSource;

    public void connect() {

        Logger hikariLogger = Logger.getLogger("com.zaxxer.hikari");
        hikariLogger.setLevel(Level.WARNING);

        HikariConfig config = new HikariConfig();

        config.setJdbcUrl("jdbc:mysql://localhost:3306/ashen_mc");
        config.setUsername("ashen_admin");
        config.setPassword("AaQr7]OqO-OKm]tqns!qRKGp18!");

        // pool settings
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setIdleTimeout(30000);
        config.setMaxLifetime(1800000);
        config.setConnectionTimeout(10000);

        // mysql optimizations
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.addDataSourceProperty("useServerPrepStmts", "true");

        dataSource = new HikariDataSource(config);

        createTables();

        Bukkit.getLogger().info("Connected to database!");
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    private void createTables() {

        String sqlCraft = """
            
            CREATE TABLE IF NOT EXISTS ashenMenus_craft_log (
                id INT AUTO_INCREMENT PRIMARY KEY,
                player_name VARCHAR(16) NOT NULL,
                result_item VARCHAR(100) NOT NULL,
                created_at TIMESTAMP NOT NULL
              );
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sqlCraft)) {

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }

        String sqlShop = """
            
            CREATE TABLE IF NOT EXISTS ashenMenus_shop_log (
                id INT AUTO_INCREMENT PRIMARY KEY,
                player_name VARCHAR(16) NOT NULL,
                purchased_item VARCHAR(100) NOT NULL,
                created_at TIMESTAMP NOT NULL
              );
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sqlShop)) {

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }

    public void disconnect() {

        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }

        Bukkit.getLogger().info("Disconnected database!");
    }

    public void insertCraftLog(String playerName, String itemName) {

        String sql = """
            INSERT INTO ashenMenus_craft_log (player_name, result_item, created_at)
            VALUES (?, ?, ?)
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, playerName);
            statement.setString(2, itemName);
            statement.setTimestamp(3, new Timestamp(System.currentTimeMillis()));

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }

    public void insertShopLog(String playerName, String itemName) {

        String sql = """
            INSERT INTO ashenMenus_craft_log (player_name, purchased_item, created_at)
            VALUES (?, ?, ?)
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, playerName);
            statement.setString(2, itemName);
            statement.setTimestamp(3, new Timestamp(System.currentTimeMillis()));

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }
}
