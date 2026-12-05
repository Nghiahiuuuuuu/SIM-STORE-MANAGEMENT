package simstore.controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import simstore.database.DatabaseManager;
import simstore.database.OrderDAO;
import simstore.database.SimDAO;
import simstore.model.Customer;
import simstore.model.Order;
import simstore.model.Plan;
import simstore.model.Sim;
import simstore.model.Staff;

public class OrderController {
    private final OrderDAO orderDao = new OrderDAO();
    private final SimDAO simDao = new SimDAO();

    public boolean sellSim(Customer customer, Staff staff, Sim sim, Plan plan) {
        // 1. validate: nothing is null, all four ids > 0
        if(staff == null || sim == null || customer == null || plan == null){
            return false;
        }
        if (customer.getCustomerId() <= 0 || staff.getStaffId() <= 0
                || sim.getSimId() <= 0 || plan.getPlanId() <= 0) {
            return false;
        }
        // 2. reload the SIM from the database: Sim fresh = simDao.findById(sim.getSimId());
        Sim fresh = simDao.findById(sim.getSimId());
        //    return false if fresh == null or !fresh.isAvailable()
        if(fresh == null || !fresh.isAvailable()){
            return false;
        }
        // 3. business rule: plan.getCarrier() must equal fresh.getCarrier() (ignore case)
        if(plan.getCarrier() == null || !plan.getCarrier().equalsIgnoreCase(fresh.getCarrier())){
            return false;
        }
        // 4. Order order = new Order(customer, staff, fresh, plan, LocalDate.now());  -> total is calculated here
        Order order = new Order(customer, staff, fresh, plan, LocalDate.now());
        // 5. transaction (see below)
        Connection con = null;
        try {
            con = DatabaseManager.getInstance().getConnection();
            con.setAutoCommit(false);                  // start the transaction
            boolean ok = orderDao.insert(order);
            if (ok) {
                fresh.setStatus(Sim.STATUS_SOLD);
                ok = simDao.update(fresh);
            }
            if (ok) { con.commit(); return true; }
            con.rollback();                            // undo everything
            return false;
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackException) {
                    rollbackException.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Order> getAllOrders()   {
        return orderDao.findAll();
    }
    public double getTotalRevenue()     {
        return orderDao.getTotalRevenue();
    }
}