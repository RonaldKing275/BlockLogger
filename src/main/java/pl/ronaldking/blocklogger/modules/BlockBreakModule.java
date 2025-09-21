package pl.ronaldking.blocklogger.modules;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import pl.ronaldking.blocklogger.BlockLoggerPlugin;
import pl.ronaldking.blocklogger.database.DatabaseManager;
import pl.jbwm.modularize.annotation.Listen;
import pl.jbwm.modularize.annotation.Module;
import pl.jbwm.modularize.manager.Initializable;

@Listen
@Module(name = "BlockBreakTracker")
public class BlockBreakModule implements Listener, Initializable {

    private BlockLoggerPlugin plugin;
    private DatabaseManager databaseManager;

    @Override
    public void init() {
        // Moduł sam pobiera instancję z "tablicy ogłoszeń"
        this.plugin = BlockLoggerPlugin.getInstance();

        if (this.plugin != null) {
            this.databaseManager = plugin.getDatabaseManager();
            plugin.getLogger().info("[BlockLogger] BlockBreakModule został zainicjowany!");
        } else {
            System.out.println("[BlockLogger] BŁĄD: Instancja pluginu nie jest dostępna!");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    /*
    Najniższy priorytet - obserwuje ostateczny wynik zdarzenia
    Ignoruj anulowane zdarzenie (przydatne do logowania wszystkiego - nie tylko wykonania, ale i prób)
    */
    public void onBlockBreak(BlockBreakEvent event) {
        if (plugin != null) {
            plugin.getLogger().info("[BlockLogger] BlockBreakEvent wywołany na graczu '" + event.getPlayer().getName() + "' Blok: " + event.getBlock().getType());
        }

        if (databaseManager != null && databaseManager.getConnection() != null) {
            databaseManager.logBlockBreak(event);
        }
    }
}