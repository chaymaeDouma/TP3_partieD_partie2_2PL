package distributed;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseClient {

    public static Connection connA;
    public static Connection connB;

    public static void connect() throws SQLException {
        connA = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/replica_A", "root", "Lil__shy__e12");
        connB = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/replica_B", "root", "Lil__shy__e12");
        System.out.println("Connecté à replica_A et replica_B");
    }
}