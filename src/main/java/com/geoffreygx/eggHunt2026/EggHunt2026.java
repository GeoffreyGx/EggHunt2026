package com.geoffreygx.eggHunt2026;

import com.geoffreygx.eggHunt2026.Commands.EggCommand;
import com.geoffreygx.eggHunt2026.Database.DatabaseManager;
import com.geoffreygx.eggHunt2026.Listeners.EggListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class EggHunt2026 extends JavaPlugin {
    private static EggHunt2026 instance;
    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {
        instance = this;
        this.databaseManager = new DatabaseManager(this);

        getCommand("egg").setExecutor(new EggCommand());
        getCommand("egg").setTabCompleter(new EggCommand());

        getServer().getPluginManager().registerEvents(new EggListener(), this);

        getLogger().info("The hunt has begun!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("The hunt is finished...");
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public static EggHunt2026 getInstance() {
        return instance;
    }
}
