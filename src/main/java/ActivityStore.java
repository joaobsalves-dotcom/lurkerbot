import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class ActivityStore {

    private final Connection conn;

    public ActivityStore() throws Exception {
        conn = DriverManager.getConnection("jdbc:sqlite:activity.db");

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS active_users (
                    user_id TEXT PRIMARY KEY
                )
            """);
        }
    }

    public void markActive(String userId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR IGNORE INTO active_users(user_id) VALUES (?)")) {
            ps.setString(1, userId);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    public Set<String> getAllActiveUsers() {
        Set<String> set = new HashSet<>();

        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT user_id FROM active_users");

            while (rs.next()) {
                set.add(rs.getString(1));
            }
        } catch (Exception ignored) {}

        return set;
    }
}