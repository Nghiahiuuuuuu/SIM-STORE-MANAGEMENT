package simstore.controller;

import java.util.List;

import simstore.database.CustomerDAO;
import simstore.model.Customer;

public class CustomerController {
    private final CustomerDAO customerDao = new CustomerDAO();

    public List<Customer> getAllCustomers()      { return customerDao.findAll(); }

    public Customer getCustomerById(int id) {
        return customerDao.findById(id);
    
    }

    public boolean addCustomer(Customer c) {
        //false if c == null, full name blank, phone invalid (10 digits starting 0),
        //       idNumber invalid (9 or 12 digits), or idNumber already exists
        //       (customerDao.findByIdNumber(...) != null); otherwise customerDao.insert(c)
        if(c == null || c.getFullName() == null || c.getFullName().isBlank() || !isValidPhone(c.getPhone()) || !isValidIdNumber(c.getIdNumber()) || customerDao.findByIdNumber(c.getIdNumber()) != null) {
            return false;
        } else {
            return customerDao.insert(c);
        }
    }
    public boolean updateCustomer(Customer c) {
        //same checks + c.getCustomerId() > 0, but allow the SAME customer to keep their idNumber
        if(c == null || c.getCustomerId() <= 0 || c.getFullName() == null || c.getFullName().isBlank() || !isValidPhone(c.getPhone()) || !isValidIdNumber(c.getIdNumber()) || (customerDao.findByIdNumber(c.getIdNumber()) != null && customerDao.findByIdNumber(c.getIdNumber()).getCustomerId() != c.getCustomerId())) {
            return false;
        } else {
            return customerDao.update(c);
        }
    }
    public boolean deleteCustomer(int id)     {
        return customerDao.delete(id);
    }
    public Customer searchCustomer(String idNumber)              { return customerDao.findByIdNumber(idNumber); }
    public List<Customer> searchCustomer(String name, String phone) {
        //turn null into "" first, then customerDao.findByNameAndPhone
        if (name == null) {
            name = "";
        }
        if (phone == null) {
            phone = "";
        }
        return customerDao.findByNameAndPhone(name, phone);
    }

    private boolean isValidPhone(String phone)    {
        return phone != null && phone.matches("0\\d{9}");
    }
    private boolean isValidIdNumber(String id)    {
        return id != null && id.matches("\\d{9}|\\d{12}");
    }
}