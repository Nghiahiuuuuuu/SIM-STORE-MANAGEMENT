package simstore;

import simstore.controller.AuthController;
import simstore.model.Staff;

public class Main {
    public static void main(String[] args) {
        AuthController auth = new AuthController();

        Staff a = auth.login("admin", "admin123");
        System.out.println(a != null);                 // expect true
        System.out.println(a.getRole() + " " + a.isAdmin());   // expect ADMIN true

        Staff s = auth.login("staff1", "staff123");
        System.out.println(s.getRole() + " " + s.isAdmin());   // expect STAFF false

        System.out.println(auth.login("admin", "wrong"));      // expect null
        System.out.println(auth.login("nobody", "admin123"));  // expect null

        System.out.println(auth.getCurrentUser().getUsername()); // expect staff1 (the last SUCCESSFUL login)
    }
}
