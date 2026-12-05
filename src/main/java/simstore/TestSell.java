package simstore;

import simstore.controller.OrderController;
import simstore.database.CustomerDAO;
import simstore.database.OrderDAO;
import simstore.database.PlanDAO;
import simstore.database.SimDAO;
import simstore.database.StaffDAO;
import simstore.model.Customer;
import simstore.model.Plan;
import simstore.model.Sim;  
import simstore.model.Staff;

public class TestSell {
    public static void main(String[] args) {
        OrderController oc = new OrderController();
        SimDAO simDao = new SimDAO();
        Customer c = new CustomerDAO().findById(1);
        Staff s = new StaffDAO().findById(1);
        Sim sim3 = simDao.findById(3);                         // Mobifone, postpaid
        Plan my70 = new PlanDAO().findById(3);                 // Mobifone, 70000

        System.out.println(oc.sellSim(c, s, simDao.findById(1), my70)); // expect false (carrier mismatch)
        System.out.println(oc.sellSim(c, s, sim3, my70));               // expect true
        System.out.println(simDao.findById(3).getStatus());             // expect SOLD
        System.out.println(oc.getAllOrders().get(0).getTotalAmount());  // expect 300000.0
        System.out.println(oc.sellSim(c, s, sim3, my70));               // expect false (already sold)
        System.out.println(oc.getTotalRevenue());                       // expect 300000.0

        // clean up the test data
        new OrderDAO().delete(oc.getAllOrders().get(0).getOrderId());
        Sim back = simDao.findById(3);
        back.setStatus(Sim.STATUS_AVAILABLE);
        simDao.update(back);
        System.out.println(simDao.findById(3).getStatus());             // expect AVAILABLE
    }
}