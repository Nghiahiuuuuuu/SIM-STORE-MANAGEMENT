package simstore;

import java.util.List;

import simstore.controller.AuthController;
import simstore.controller.CustomerController;
import simstore.database.PlanDAO;
import simstore.database.StaffDAO;
import simstore.model.Customer;
import simstore.model.Plan;
import simstore.model.Staff;

public class Main {
    public static void main(String[] args) {
        // ----- StaffDAO -----
        StaffDAO sd = new StaffDAO();
        System.out.println(sd.findAll().size());                          // expect 2
        System.out.println(sd.findById(1).getUsername());                 // expect admin
        System.out.println(sd.findByUsername("staff1").getRole());        // expect STAFF
        Staff t = new Staff("Test Staff", "0911111111", "t@x.com", "tester",
                            AuthController.hashPassword("pw123"), "STAFF");
        System.out.println(sd.insert(t));                                 // expect true
        System.out.println(sd.insert(t));                                 // expect false (duplicate username)
        Staff savedStaff = sd.findByUsername("tester");
        savedStaff.setFullName("Test Staff 2");
        System.out.println(sd.update(savedStaff));                        // expect true
        System.out.println(sd.findById(savedStaff.getStaffId()).getFullName()); // expect Test Staff 2
        System.out.println(sd.delete(savedStaff.getStaffId()));           // expect true
        System.out.println(sd.findAll().size());                          // expect 2

        // ----- PlanDAO -----
        PlanDAO pd = new PlanDAO();
        System.out.println(pd.findAll().size());                          // expect 3
        System.out.println(pd.findById(1).getPlanName());                 // expect D60
        System.out.println(pd.findByCarrier("Viettel").size());           // expect 1
        System.out.println(pd.insert(new Plan("TEST", "Viettel", 10000, 1, 7))); // expect true
        List<Plan> plans = pd.findAll();
        Plan savedPlan = plans.get(plans.size() - 1);
        System.out.println(savedPlan.getPlanName());                      // expect TEST
        savedPlan.setPrice(12000);
        System.out.println(pd.update(savedPlan));                         // expect true
        System.out.println(pd.findById(savedPlan.getPlanId()).getPrice());// expect 12000.0
        System.out.println(pd.delete(savedPlan.getPlanId()));             // expect true
        System.out.println(pd.findAll().size());                          // expect 3

        // ----- CustomerController -----
        CustomerController cc = new CustomerController();
        System.out.println(cc.getAllCustomers().size());                  // expect 2
        System.out.println(cc.searchCustomer("079200000001").getFullName()); // expect Nguyen Van A
        System.out.println(cc.searchCustomer("Nguyen", "0987").size());   // expect 1
        System.out.println(cc.addCustomer(new Customer("A", "123", "a@x.com", "079200000077", "HN")));        // expect false (bad phone)
        System.out.println(cc.addCustomer(new Customer("A", "0911111111", "a@x.com", "079200000001", "HN"))); // expect false (id exists)
        System.out.println(cc.addCustomer(new Customer("Test", "0911111111", "t@x.com", "079200000077", "HN"))); // expect true
        Customer a = cc.searchCustomer("079200000001");
        a.setAddress("District 1");
        System.out.println(cc.updateCustomer(a));                         // expect true (keeps its own id number)
        a.setIdNumber("079200000002");
        System.out.println(cc.updateCustomer(a));                         // expect false (belongs to another customer)
        a.setIdNumber("079200000001");
        a.setAddress("Ho Chi Minh City");
        cc.updateCustomer(a);                                             // restore the original data
        System.out.println(cc.deleteCustomer(cc.searchCustomer("079200000077").getCustomerId())); // expect true
    }
}