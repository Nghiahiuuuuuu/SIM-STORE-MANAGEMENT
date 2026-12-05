package simstore;

import simstore.database.CustomerDAO;
import simstore.model.Customer;

public class Main {
    public static void main(String[] args) {
        CustomerDAO dao = new CustomerDAO();

        System.out.println(dao.findAll().size());                              // expect 2
        System.out.println(dao.findByIdNumber("079200000001").getFullName()); // expect Nguyen Van A
        System.out.println(dao.findByNameAndPhone("Nguyen", "0987").size());  // expect 1
        System.out.println(dao.findByIdNumber("000"));                         // expect null

        Customer t = new Customer("Test User", "0911111111", "t@example.com", "079200000099", "Hanoi");
        System.out.println(dao.insert(t));                                     // expect true
        System.out.println(dao.insert(t));                                     // expect false (duplicate id number)

        Customer saved = dao.findByIdNumber("079200000099");
        saved.setAddress("Da Nang");
        System.out.println(dao.update(saved));                                 // expect true
        System.out.println(dao.findById(saved.getCustomerId()).getAddress());  // expect Da Nang
        System.out.println(dao.delete(saved.getCustomerId()));                 // expect true
        System.out.println(dao.findAll().size());                              // expect 2
    }
}