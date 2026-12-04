package simstore;

import java.sql.Connection;
import java.sql.DriverManager;

public class Main {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mysql://localhost:3306/sim_store";   
        try (Connection con = DriverManager.getConnection(url, "simstore", "simstore123")) {
            System.out.println("Connected: " + !con.isClosed());
        }
    }
}
