package com.geoffreygx.eggHunt2026.Database;

import com.geoffreygx.eggHunt2026.EggHunt2026;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class DatabaseManager {
    private final EggHunt2026 plugin;
    private Connection connection;
    private final String url;

    public DatabaseManager(EggHunt2026 plugin) {
        this.plugin = plugin;
        this.url = "jdbc:sqlite:" + plugin.getDataFolder() + "/data.db";
        setupDatabase();
    }

    private void setupDatabase() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        try {
            connection = DriverManager.getConnection(url);
            plugin.getLogger().info("Connected to SQLite database.");
            createTables();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "SQLite connection failed", e);
        }
    }

    private void createTables() {
        try (Statement stmt = connection.createStatement()) {
            String eggsTable = "CREATE TABLE IF NOT EXISTS eggs (" +
                    "coordinates TEXT PRIMARY KEY," +
                    "quote TEXT NOT NULL," +
                    "owner_name TEXT NOT NULL DEFAULT 'Unknown'," +
                    "status INTEGER DEFAULT 0 NOT NULL," +
                    "player_uuid TEXT DEFAULT ''" +
                    ");";
            stmt.execute(eggsTable);

            // Migration: Check if owner_name exists (for existing databases)
            DatabaseMetaData md = connection.getMetaData();
            try (ResultSet rs = md.getColumns(null, null, "eggs", "owner_name")) {
                if (!rs.next()) {
                    stmt.execute("ALTER TABLE eggs ADD COLUMN owner_name TEXT DEFAULT 'Unknown' NOT NULL;");
                }
            }

            plugin.getLogger().info("Database tables initialized.");
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to create tables", e);
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                plugin.getLogger().info("SQLite connection closed.");
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to close SQLite connection", e);
        }
    }

    public void addEgg(Location loc, String quote, String ownerName) {
        String sql = "INSERT OR REPLACE INTO eggs (coordinates, quote, owner_name, status, player_uuid) VALUES (?, ?, ?, 0, '')";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, locationToString(loc));
            pstmt.setString(2, quote);
            pstmt.setString(3, ownerName);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to add egg to database", e);
        }
    }

    public boolean redeemEgg(Location loc, String playerUuid) {
        String sql = "UPDATE eggs SET status = 1, player_uuid = ? WHERE coordinates = ? AND status = 0";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerUuid);
            pstmt.setString(2, locationToString(loc));
            int affected = pstmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to redeem egg", e);
            return false;
        }
    }

    public String getEggQuote(Location loc) {
        String sql = "SELECT quote FROM eggs WHERE coordinates = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, locationToString(loc));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("quote");
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to get egg quote", e);
        }
        return null;
    }

    public List<String[]> getPlayerEggs(String playerUuid) {
        List<String[]> eggs = new ArrayList<>();
        String sql = "SELECT owner_name, quote FROM eggs WHERE player_uuid = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerUuid);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                eggs.add(new String[]{rs.getString("owner_name"), rs.getString("quote")});
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to get player eggs", e);
        }
        return eggs;
    }

    public List<String[]> getTopPlayers(int limit) {
        List<String[]> top = new ArrayList<>();
        String sql = "SELECT player_uuid, COUNT(*) as count FROM eggs WHERE status = 1 GROUP BY player_uuid ORDER BY count DESC LIMIT ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                top.add(new String[]{rs.getString("player_uuid"), String.valueOf(rs.getInt("count"))});
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to get top players", e);
        }
        return top;
    }

    public void removeEgg(Location loc) {
        String sql = "DELETE FROM eggs WHERE coordinates = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, locationToString(loc));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to remove egg from database", e);
        }
    }

    public void resetPlayerData(String playerUuid) {
        String sql = "UPDATE eggs SET status = 0, player_uuid = '' WHERE player_uuid = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerUuid);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to reset player data", e);
        }
    }

    public List<String[]> getAllActiveEggs() {
        List<String[]> eggs = new ArrayList<>();
        String sql = "SELECT coordinates, owner_name, quote FROM eggs WHERE status = 0";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                eggs.add(new String[]{rs.getString("coordinates"), rs.getString("owner_name"), rs.getString("quote")});
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to get all active eggs", e);
        }
        return eggs;
    }

    public void clearDatabase() {
        String sql = "DELETE FROM eggs";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to clear database", e);
        }
    }

    public List<String[]> getAllEggs() {
        List<String[]> eggs = new ArrayList<>();
        String sql = "SELECT coordinates FROM eggs";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                eggs.add(new String[]{rs.getString("coordinates")});
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to get all eggs", e);
        }
        return eggs;
    }

    public Location stringToLocation(String locStr) {
        String[] parts = locStr.split(";");
        if (parts.length != 4) return null;
        return new Location(Bukkit.getWorld(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
    }

    private String locationToString(Location loc) {
        return String.format("%s;%d;%d;%d", loc.getWorld().getName(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
    }

    public Connection getConnection() {
        return connection;
    }
}
