package db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    static Connection con;

    public static Connection getConnection() {
        try {
            Class.forName("oracle.jdbc.OracleDriver"); 
            con = DriverManager.getConnection(
                "jdbc:oracle:thin:@//localhost:1521/XEPDB1", // Easy Connec
                "library_user", 
                "library123" 
            );
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
        return con;
    }
}
