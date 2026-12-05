package simstore;

import java.time.LocalDate;
import java.util.List;

import simstore.database.CustomerDAO;
import simstore.database.OrderDAO;
import simstore.database.PlanDAO;
import simstore.database.SimDAO;
import simstore.database.StaffDAO;
import simstore.model.Customer;
import simstore.model.Order;
import simstore.model.Plan;
import simstore.model.Sim;
import simstore.model.Staff;

public class Main {
    public static void main(String[] args) {
        OrderDAO od = new OrderDAO();
        System.out.println(od.findAll().size());                       // expect 0
        System.out.println(od.getTotalRevenue());                      // expect 0.0

        Customer c = new CustomerDAO().findById(1);
        Staff s = new StaffDAO().findById(1);
        Sim sim = new SimDAO().findById(3);                            // postpaid
        Plan plan = new PlanDAO().findById(1);                         // D60, 60000
        Order o = new Order(c, s, sim, plan, LocalDate.now());
        System.out.println(o.getTotalAmount());                        // expect 290000.0
        System.out.println(od.insert(o));                              // expect true
        System.out.println(od.insert(o));                              // expect false (SIM already in an order)

        List<Order> all = od.findAll();
        System.out.println(all.size());                                // expect 1
        System.out.println(all.get(0).getSim().getClass().getSimpleName()); // expect PostpaidSim
        System.out.println(all.get(0).getTotalAmount());               // expect 290000.0
        System.out.println(od.getTotalRevenue());                      // expect 290000.0
        System.out.println(od.delete(all.get(0).getOrderId()));        // expect true
        System.out.println(od.findAll().size());                       // expect 0
    }
}