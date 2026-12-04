package simstore;

import java.sql.Connection;

import simstore.controller.AuthController;
import simstore.database.DatabaseManager;

public class Main {
    public static void main(String[] args) throws Exception {
        DatabaseManager a = DatabaseManager.getInstance();
        DatabaseManager b = DatabaseManager.getInstance();
        System.out.println(a == b);                          // expect true

        Connection con = a.getConnection();
        System.out.println(con != null && !con.isClosed());  // expect true

        System.out.println(AuthController.hashPassword("admin123"));
    }
}
