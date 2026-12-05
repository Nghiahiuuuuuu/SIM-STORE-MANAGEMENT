package simstore.controller;

import java.util.List;

import simstore.database.StaffDAO;
import simstore.model.Staff;

public class StaffController {
    private final StaffDAO staffDao = new StaffDAO();

    public List<Staff> getAllStaff(){
        return staffDao.findAll();
    }

    public boolean addStaff(Staff staff, String rawPassword) {
        // false if staff == null, full name or username blank,
        if(staff == null || staff.getFullName() == null || staff.getFullName().isBlank() || staff.getUsername() == null || staff.getUsername().isBlank()) {
            return false;
        }
        //       rawPassword null or shorter than 6 characters,
        if(rawPassword == null || rawPassword.length() < 6) {
            return false;
        }
        // role is not "STAFF" or "ADMIN", phone (if given) invalid,
        if(staff.getRole() == null || (!staff.getRole().equals("STAFF") && !staff.getRole().equals("ADMIN"))) {
            return false;
        }
        //       or username already exists (staffDao.findByUsername(...) != null)
        if(staffDao.findByUsername(staff.getUsername()) != null) {
            return false;
        }
        staff.setPasswordHash(AuthController.hashPassword(rawPassword));
        return staffDao.insert(staff);
    }

    public boolean updateStaff(Staff staff) {
        //same checks except the password; allow the SAME staff to keep their username
        if(staff == null || staff.getStaffId() <= 0 || staff.getFullName() == null || staff.getFullName().isBlank() || staff.getUsername() == null || staff.getUsername().isBlank() || (staffDao.findByUsername(staff.getUsername()) != null && staffDao.findByUsername(staff.getUsername()).getStaffId() != staff.getStaffId()) || staff.getRole() == null || (!staff.getRole().equals("STAFF") && !staff.getRole().equals("ADMIN"))) {
            return false;
        }
        return staffDao.update(staff);
    }


    public boolean changePassword(int staffId, String newPassword) {
        //find the staff by id, validate length, set the NEW HASH, staffDao.update
        if(newPassword == null || newPassword.trim().length() < 6){
            return false;
        }
        Staff staff = staffDao.findById(staffId);
        if(staff == null){
            return false;
        }
        String hashedPassword = AuthController.hashPassword(newPassword);
        staff.setPasswordHash(hashedPassword);
        return staffDao.update(staff);
        
    }
    public boolean deleteStaff(int staffId) {
        //staffDao.delete (the database refuses when the staff already has orders)
        return staffDao.delete(staffId);
    }
}
