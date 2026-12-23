import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    public static Connection getConnection() throws SQLException {
        Properties settings = new Properties();
        Path file = Path.of("db.properties");
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                settings.load(reader);
            } catch (IOException | IllegalArgumentException error) {
                throw new SQLException("Cannot read db.properties.", "08001", error);
            }
        }

        String url = settings.getProperty("db.url", System.getenv("DB_URL"));
        String user = settings.getProperty("db.user", System.getenv("DB_USER"));
        String password = settings.getProperty("db.password", System.getenv("DB_PASSWORD"));

        if (url == null || url.isBlank()) {
            url = "jdbc:mysql://localhost:3306/studentdb";
        }
        if (user == null || user.isBlank() || password == null) {
            throw new SQLException("Missing database settings.", "08001");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
