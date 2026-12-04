package simstore.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import simstore.model.Staff;

public class StaffDAO implements CrudDao<Staff> {

    private Staff mapRow(ResultSet rs) throws SQLException {
        return new Staff(
            rs.getInt("staff_id"),
            rs.getString("full_name"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("role"));
    }

    public Staff findByUsername(String username) {
        String sql = "SELECT * FROM staff WHERE username = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    //findById, findAll, insert, update, delete (same pattern as SimDAO)
    @Override 
    public Staff findById(int id) {
        String sql = "SELECT * FROM staff WHERE staff_id = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    @Override 
    public List<Staff> findAll() {
        ArrayList<Staff> staffList = new ArrayList<>();
        String sql = "SELECT * FROM staff";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        staffList.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return staffList;
    }
    @Override 
    public boolean insert(Staff staff) {
        String sql = "INSERT INTO staff (full_name, phone, email, username, password_hash, role) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, staff.getFullName());
                ps.setString(2, staff.getPhone());
                ps.setString(3, staff.getEmail());
                ps.setString(4, staff.getUsername());
                ps.setString(5, staff.getPasswordHash());
                ps.setString(6, staff.getRole());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    @Override 
    public boolean update(Staff staff) {    
        String sql = "UPDATE staff SET full_name = ?, phone = ?, email = ?, username = ?, password_hash = ?, role = ? WHERE staff_id = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, staff.getFullName());
                ps.setString(2, staff.getPhone());
                ps.setString(3, staff.getEmail());
                ps.setString(4, staff.getUsername());
                ps.setString(5, staff.getPasswordHash());
                ps.setString(6, staff.getRole());
                ps.setInt(7, staff.getStaffId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    @Override 
    public boolean delete(int id) {
        String sql = "DELETE FROM staff WHERE staff_id = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
