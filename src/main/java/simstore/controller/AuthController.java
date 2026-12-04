package simstore.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import simstore.database.StaffDAO;
import simstore.model.Staff;

public class AuthController {
    private final StaffDAO staffDao = new StaffDAO();
    private Staff currentUser;

    public static String hashPassword(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    public Staff login(String username, String password) {
        if (username == null || password == null || username.isBlank()) {
            return null;                                   // nothing to check
        }
        Staff staff = staffDao.findByUsername(username.trim());
        if (staff == null) {
            return null;                                   // unknown username
        }
        String hashed = hashPassword(password);
        if (hashed.equals(staff.getPasswordHash())) {
            currentUser = staff;                           // remember who is logged in
            return staff;
        }
        return null;                                       // wrong password
    }

    public void logout() {
        currentUser = null;
    }

    public Staff getCurrentUser() {
        return currentUser;
    }
}