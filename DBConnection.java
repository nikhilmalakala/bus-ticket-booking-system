import java.sql.*;

public class DBConnection {

    // Database settings come from environment variables so credentials are
    // never committed to source control. See README "Configure the database
    // connection" for how to set DB_URL, DB_USER, and DB_PASSWORD.
    static final String URL = envOrDefault("DB_URL", "jdbc:mysql://localhost:3306/busbooking");
    static final String USER = envOrDefault("DB_USER", "root");
    static final String PASSWORD = envOrDefault("DB_PASSWORD", "");

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return (value == null || value.isEmpty()) ? defaultValue : value;
    }

    public static Connection getConnection() {

        Connection con = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(URL, USER, PASSWORD);

        } catch(Exception e) {
            System.out.println(e);
        }

        return con;
    }
}
