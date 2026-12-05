package simstore.database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import simstore.model.Customer;
import simstore.model.Order;
import simstore.model.Plan;
import simstore.model.Sim;
import simstore.model.Staff;

public class OrderDAO implements CrudDao<Order> {
    private final CustomerDAO customerDao = new CustomerDAO();
    private final StaffDAO staffDao = new StaffDAO();
    private final SimDAO simDao = new SimDAO();
    private final PlanDAO planDao = new PlanDAO();

    private Order mapRow(ResultSet rs) throws SQLException {
        //read order_id and the four ids (customer_id, staff_id, sim_id, plan_id)
        int orderId = rs.getInt("order_id");
        int customerId = rs.getInt("customer_id");
        int staffId = rs.getInt("staff_id");
        int simId = rs.getInt("sim_id");
        int planId = rs.getInt("plan_id");
        //customer = customerDao.findById(...), staff = staffDao.findById(...), ...
        Customer customer = customerDao.findById(customerId);
        Staff staff = staffDao.findById(staffId);
        Sim sim = simDao.findById(simId);
        Plan plan = planDao.findById(planId);
        LocalDate date = rs.getDate("order_date").toLocalDate();
        double total = rs.getDouble("total_amount");
        return new Order(orderId, customer, staff, sim, plan, date, total);
    }

    @Override public Order findById(int id)    {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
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

    @Override public List<Order> findAll() {
        ArrayList<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC, order_id DESC";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orders.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    @Override public boolean insert(Order o) {
        String sql = "INSERT INTO orders (customer_id, staff_id, sim_id, plan_id, order_date, total_amount) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, o.getCustomer().getCustomerId());
                ps.setInt(2, o.getStaff().getStaffId());
                ps.setInt(3, o.getSim().getSimId());
                ps.setInt(4, o.getPlan().getPlanId());
                ps.setDate(5, Date.valueOf(o.getOrderDate()));
                ps.setDouble(6, o.getTotalAmount());
                int rowsAffected = ps.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override public boolean update(Order o)   { 
        String sql = "UPDATE orders SET customer_id = ?, staff_id = ?, sim_id = ?, plan_id = ?, order_date = ?, total_amount = ? WHERE order_id = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, o.getCustomer().getCustomerId());
                ps.setInt(2, o.getStaff().getStaffId());
                ps.setInt(3, o.getSim().getSimId());
                ps.setInt(4, o.getPlan().getPlanId());
                ps.setDate(5, Date.valueOf(o.getOrderDate()));
                ps.setDouble(6, o.getTotalAmount());
                ps.setInt(7, o.getOrderId());
                int rowsAffected = ps.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override public boolean delete(int id) {
        String sql = "DELETE FROM orders WHERE order_id = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int rowsAffected = ps.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public double getTotalRevenue() {
        // SELECT COALESCE(SUM(total_amount), 0) FROM orders
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getDouble(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}
