package pl.ronaldking.blocklogger.database;

import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Logger;

public class DatabaseManager {

    private Connection connection;
    private final String host, database, username, password;
    private final int port;
    private final Logger logger;

    public DatabaseManager(String host, int port, String database, String username, String password, Logger logger) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
        this.logger = logger;
    }

    public void connect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return;
        }

        synchronized (this) {
            if (connection != null && !connection.isClosed()) {
                return;
            }
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                this.connection = DriverManager.getConnection("jdbc:mysql://" +
                                this.host + ":" + this.port + "/" + this.database + "?useSSL=false",
                        this.username, this.password);
                logger.info("[BlockLogger] Połączono z bazą danych!");
            } catch (ClassNotFoundException e) {
                logger.severe("[BlockLogger] Nie znaleziono MySQL JDBC Driver!");
            }
        }
    }

    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("[BlockLogger] Rozłączono z bazą danych!");
            } catch (SQLException e) {
                logger.severe("[BlockLogger] Błąd podczas próby połączenia z bazą danych: " + e.getMessage());
            }
        }
    }

    public void createTable() {
        String query = "CREATE TABLE IF NOT EXISTS broken_blocks (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "player_uuid VARCHAR(36) NOT NULL," + // UUID ma dokładnie 36 znaków (32 cyfry i 4 myślniki)
                "player_name VARCHAR(16) NOT NULL," +
                "block_type VARCHAR(50) NOT NULL," +
                "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ");";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.execute();
            logger.info("[BlockLogger] Tabela 'broken_blocks' stworzona albo już istnieje.");
        } catch (SQLException e) {
            logger.severe("[BlockLogger] Nie udało sie stworzyć tabeli: " + e.getMessage());
        }
    }

    public void logBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        String blockType = event.getBlock().getType().toString();

        String query = "INSERT INTO broken_blocks (player_uuid, player_name, block_type) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, player.getUniqueId().toString());
            statement.setString(2, player.getName());
            statement.setString(3, blockType);
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.severe("[BlockLogger] Nie udało sie zarejestrowac próby zniszczenia bloku na graczu '" + player.getName() + "': " + e.getMessage());
        }
    }

    public Connection getConnection() {
        return connection;
    }
}