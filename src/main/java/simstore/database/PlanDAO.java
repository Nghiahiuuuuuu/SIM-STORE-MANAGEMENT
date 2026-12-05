package simstore.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import simstore.model.Plan;
public class PlanDAO implements CrudDao<Plan> {
    private Plan mapRow(ResultSet rs) throws SQLException {
        int planId = rs.getInt("plan_id");
        String planName = rs.getString("plan_name");
        String carrier = rs.getString("carrier");
        double price = rs.getDouble("price");
        int data_gb = rs.getInt("data_gb");
        int validity_days = rs.getInt("validity_days");
        return new Plan(planId, planName, carrier, price, data_gb, validity_days);
    }
    @Override
    public Plan findById(int id) {
        String sql = "SELECT * FROM plan WHERE plan_id = ?";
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
    @Override public List<Plan> findAll() {
        ArrayList<Plan> plans = new ArrayList<>();
        String sql = "SELECT * FROM plan";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try(PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        plans.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return plans;
    }
    @Override 
    public boolean insert(Plan plan) {
        String sql = "INSERT INTO plan (plan_name, carrier, price, data_gb, validity_days) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, plan.getPlanName());
                ps.setString(2, plan.getCarrier());
                ps.setDouble(3, plan.getPrice());
                ps.setInt(4, plan.getDataGb());
                ps.setInt(5, plan.getValidityDays());
                int rowsAffected = ps.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    @Override
    public boolean update(Plan plan) {
        String sql = "UPDATE plan SET plan_name = ?, carrier = ?, price = ?, data_gb = ?, validity_days = ? WHERE plan_id = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, plan.getPlanName());
                ps.setString(2, plan.getCarrier());
                ps.setDouble(3, plan.getPrice());
                ps.setInt(4, plan.getDataGb());
                ps.setInt(5, plan.getValidityDays());
                ps.setInt(6, plan.getPlanId());
                int rowsAffected = ps.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM plan WHERE plan_id = ?";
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
    public List<Plan> findByCarrier(String carrier) {
        List<Plan> plans = new ArrayList<>();
        String sql = "SELECT * FROM plan WHERE carrier = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, carrier);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        plans.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return plans;
    }
}
