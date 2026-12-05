package simstore.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import simstore.model.Customer;

public class CustomerDAO implements CrudDao<Customer> {
    private Customer mapRow(ResultSet rs) throws SQLException {
        int customerId = rs.getInt("customer_id");
        String fullName = rs.getString("full_name");
        String phone = rs.getString("phone");
        String email = rs.getString("email");
        String idNumber = rs.getString("id_number");
        String address = rs.getString("address");
        return new Customer(customerId, fullName, phone, email, idNumber, address);
    }
    @Override
    public Customer findById(int id) {
        String sql = "SELECT * FROM customer WHERE customer_id = ?";
        try{
            Connection conn = DatabaseManager.getInstance().getConnection();
            try(PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1 , id);
                try (ResultSet rs = ps.executeQuery()) {
                    if(rs.next()){
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    @Override public List<Customer> findAll() {
        ArrayList<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customer";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try(PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        customers.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }
    @Override
    public boolean insert(Customer customer) {
        String sql = "INSERT INTO customer (full_name, phone, email, id_number, address) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, customer.getFullName());
                ps.setString(2, customer.getPhone());
                ps.setString(3, customer.getEmail());
                ps.setString(4, customer.getIdNumber());
                ps.setString(5, customer.getAddress());
                int rowsAffected = ps.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    @Override
    public boolean update(Customer customer) {
        String sql = "UPDATE customer SET full_name = ?, phone = ?, email = ?, id_number = ?, address = ? WHERE customer_id = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, customer.getFullName());
                ps.setString(2, customer.getPhone());
                ps.setString(3, customer.getEmail());
                ps.setString(4, customer.getIdNumber());
                ps.setString(5, customer.getAddress());
                ps.setInt(6, customer.getCustomerId());
                int rowsAffected = ps.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public Customer findByIdNumber(String idNumber) {
        String sql = "SELECT * FROM customer WHERE id_number = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idNumber);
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
    public List<Customer> findByNameAndPhone(String name, String phone) {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customer WHERE full_name LIKE ? AND phone LIKE ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, "%" + name + "%");
                ps.setString(2, "%" + phone + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        customers.add(mapRow(rs));
                    }
                }
            }
        }
        catch (SQLException e) {
        e.printStackTrace();
    }
    return customers;
}
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM customer WHERE customer_id = ?";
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
   
    