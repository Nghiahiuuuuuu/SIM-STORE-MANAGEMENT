package simstore.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import simstore.model.PostpaidSim;
import simstore.model.PrepaidSim;
import simstore.model.Sim;

public class SimDAO implements CrudDao<Sim> {
    private Sim mapRow(ResultSet rs) throws SQLException {
        int simId = rs.getInt("sim_id");
        String phoneNumber = rs.getString("phone_number");
        String carrier = rs.getString("carrier");
        double price = rs.getDouble("price");
        String status = rs.getString("status");
        String sim_type = rs.getString("sim_type");
        if (sim_type.equals("PREPAID")) {
            return new PrepaidSim(simId, phoneNumber, carrier, price, status, rs.getDouble("balance"));
        } else{
            return new PostpaidSim(simId, phoneNumber, carrier, price, status, rs.getDouble("monthly_fee"));
        }
    }
    @Override
    public Sim findById(int id) {
        String sql = "SELECT * FROM sim WHERE sim_id = ?";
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
    @Override public List<Sim> findAll() {
        ArrayList<Sim> sim = new ArrayList<>();
        String sql = "SELECT * FROM sim";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try(PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        sim.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sim;
    }
    @Override public boolean insert(Sim sim) {
        String sql = "INSERT INTO sim (phone_number, carrier, sim_type, price, status, balance, monthly_fee) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try(PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, sim.getPhoneNumber());
                ps.setString(2, sim.getCarrier());
                ps.setString(3, sim instanceof PrepaidSim ? "PREPAID" : "POSTPAID");
                ps.setDouble(4, sim.getPrice());
                ps.setString(5, sim.getStatus());
                if(sim instanceof PrepaidSim) {
                    ps.setDouble(6, ((PrepaidSim) sim).getBalance());
                    ps.setDouble(7, 0.0);
                } else {
                    ps.setDouble(6, 0.0);
                    ps.setDouble(7, ((PostpaidSim) sim).getMonthlyFee());
                }
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    @Override public boolean update(Sim sim) {
        String sql = "UPDATE sim SET carrier = ?, price = ?, status = ?, balance = ?, monthly_fee = ? "
           + "WHERE sim_id = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try(PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, sim.getCarrier());
                ps.setDouble(2, sim.getPrice());
                ps.setString(3, sim.getStatus());
                if (sim instanceof PrepaidSim) {
                    ps.setDouble(4, ((PrepaidSim) sim).getBalance());
                    ps.setDouble(5, 0.0);
                } else {
                    ps.setDouble(4, 0.0);
                    ps.setDouble(5, ((PostpaidSim) sim).getMonthlyFee());
                }
                ps.setInt(6, sim.getSimId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    @Override public boolean delete(int id) {
        String sql = "DELETE FROM sim WHERE sim_id = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try(PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int rowsAffected = ps.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public List<Sim> findByCarrierAndStatus(String carrier, String status) {
        ArrayList<Sim> simList = new ArrayList<>();
        String sql = "SELECT * FROM sim WHERE carrier = ? AND status = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, carrier);
                ps.setString(2, status);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        simList.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return simList;
    }
    public List<Sim> findByPriceRange(double min, double max) {
        ArrayList<Sim> simList = new ArrayList<>();
        String sql = "SELECT * FROM sim WHERE price BETWEEN ? AND ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, min);
                ps.setDouble(2, max);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        simList.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return simList;
    }
    public Sim findByPhoneNumber(String phoneNumber) {
        String sql = "SELECT * FROM sim WHERE phone_number = ?";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, phoneNumber);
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
    
}
