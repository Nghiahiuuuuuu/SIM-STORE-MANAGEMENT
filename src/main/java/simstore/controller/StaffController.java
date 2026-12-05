package simstore.controller;

import java.util.List;

import simstore.database.StaffDAO;
import simstore.model.Staff;

public class StaffController {
    private final StaffDAO staffDao = new StaffDAO();

    public List<Staff> getAllStaff() {
        return staffDao.findAll();
    }

    public Staff getStaffById(int staffId) {
        return staffDao.findById(staffId);
    }

    public boolean addStaff(Staff staff, String rawPassword) {
        if (!isValidStaff(staff) || !isValidPassword(rawPassword)) {
            return false;
        }
        if (staffDao.findByUsername(staff.getUsername()) != null) {
<<<<<<< HEAD
            return false;                                   // username already used
=======
            return false;                                   
>>>>>>> 311f12da798c426894c806cbbd795decd98ac989
        }
        staff.setPasswordHash(AuthController.hashPassword(rawPassword));
        return staffDao.insert(staff);
    }

    public boolean updateStaff(Staff staff) {
        if (!isValidStaff(staff) || staff.getStaffId() <= 0) {
            return false;
        }
        Staff existing = staffDao.findById(staff.getStaffId());
        if (existing == null) {
            return false;
        }
        Staff sameUsername = staffDao.findByUsername(staff.getUsername());
        if (sameUsername != null && sameUsername.getStaffId() != staff.getStaffId()) {
<<<<<<< HEAD
            return false;                                   // another person owns this username
        }
        if (existing.isAdmin() && !staff.isAdmin() && countAdmins() <= 1) {
            return false;                                   // never remove the last admin
        }
        staff.setPasswordHash(existing.getPasswordHash()); // update never touches the password
=======
            return false;                                   
        }
        if (existing.isAdmin() && !staff.isAdmin() && countAdmins() <= 1) {
            return false;                                   
        }
        staff.setPasswordHash(existing.getPasswordHash()); 
>>>>>>> 311f12da798c426894c806cbbd795decd98ac989
        return staffDao.update(staff);
    }

    public boolean changePassword(int staffId, String newPassword) {
        if (!isValidPassword(newPassword)) {
            return false;
        }
        Staff staff = staffDao.findById(staffId);
        if (staff == null) {
            return false;
        }
        staff.setPasswordHash(AuthController.hashPassword(newPassword));
        return staffDao.update(staff);
    }

    public boolean deleteStaff(int staffId) {
        Staff existing = staffDao.findById(staffId);
        if (existing == null) {
            return false;
        }
        if (existing.isAdmin() && countAdmins() <= 1) {
<<<<<<< HEAD
            return false;                                   // never delete the last admin
        }
        return staffDao.delete(staffId);                    // the database refuses if the staff has orders
=======
            return false;                                  
        }
        return staffDao.delete(staffId);                    
    }

    private int countAdmins() {
        int count = 0;
        for (Staff s : staffDao.findAll()) {
            if (s.isAdmin()) {
                count++;
            }
        }
        return count;
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    private boolean isValidStaff(Staff s) {
        if (s == null) return false;
        if (s.getFullName() == null || s.getFullName().isBlank()) return false;
        if (s.getUsername() == null || s.getUsername().isBlank()) return false;
        if (s.getRole() == null || (!s.getRole().equals("STAFF") && !s.getRole().equals("ADMIN"))) return false;
        String phone = s.getPhone();
        return phone == null || phone.isBlank() || phone.matches("0\\d{9}");
>>>>>>> 311f12da798c426894c806cbbd795decd98ac989
    }

    private int countAdmins() {
        int count = 0;
        for (Staff s : staffDao.findAll()) {
            if (s.isAdmin()) {
                count++;
            }
        }
        return count;
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    private boolean isValidStaff(Staff s) {
        if (s == null) return false;
        if (s.getFullName() == null || s.getFullName().isBlank()) return false;
        if (s.getUsername() == null || s.getUsername().isBlank()) return false;
        if (s.getRole() == null || (!s.getRole().equals("STAFF") && !s.getRole().equals("ADMIN"))) return false;
        String phone = s.getPhone();
        return phone == null || phone.isBlank() || phone.matches("0\\d{9}");
    }
}