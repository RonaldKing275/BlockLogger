package pl.ronaldking.blocklogger;

import org.bukkit.plugin.java.JavaPlugin;
import pl.ronaldking.blocklogger.database.DatabaseManager;
import pl.jbwm.modularize.Modularize;
import pl.jbwm.modularize.manager.ModuleManager;
import java.sql.SQLException;
import java.util.Set;

public final class BlockLoggerPlugin extends JavaPlugin {

    private static BlockLoggerPlugin instance;

    private DatabaseManager databaseManager;
    private ModuleManager moduleManager;

    @Override
    public void onEnable() {

        instance = this;

        saveDefaultConfig();

        try {
            databaseManager = new DatabaseManager(
                    getConfig().getString("database.host"),
                    getConfig().getInt("database.port"),
                    getConfig().getString("database.database"),
                    getConfig().getString("database.username"),
                    getConfig().getString("database.password"),
                    getLogger()
            );
            databaseManager.connect();
            databaseManager.createTable();
        } catch (SQLException e) {
            getLogger().severe("[BlockLogger] Błąd w próbie połączenia z bazą danych: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        Set<Class<?>> modularizedClasses = Modularize.scanPackage("pl.ronaldking.blocklogger.modules");
        moduleManager = Modularize.buildManager(this, modularizedClasses);
        moduleManager.registerAll();

        getLogger().info("[BlockLogger] Plugin został włączony!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.disconnect();
        }
        getLogger().info("[BlockLogger] Plugin został wyłączony.");
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public static BlockLoggerPlugin getInstance() {
        return instance;
    }
}