package simstore.model;

import java.time.LocalDate;
public class Order {
    private int orderId;
    private Customer customer;
    private Staff staff;
    private Sim sim;
    private LocalDate orderDate;
    private double totalAmount;
    private Plan plan;
    public Order(Customer customer, Staff staff, Sim sim, Plan plan, LocalDate orderDate) {
        //assign fields, then call calculateTotal()
        this.customer = customer;
        this.staff = staff;
        this.sim = sim;
        this.plan = plan;
        this.orderDate = orderDate;
        this.totalAmount = sim.calculateActivationFee() + plan.getPrice();
    }
    public Order(int orderId, Customer customer, Staff staff, Sim sim, Plan plan, LocalDate orderDate, double totalAmount) {
        this.orderId = orderId;
        this.customer = customer;
        this.staff = staff;
        this.sim = sim;
        this.plan = plan;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
    }
    
    public double calculateTotal() {
        return totalAmount = sim.calculateActivationFee()+ plan.getPrice();
    }
    public String showDetails() {
        // a readable summary of customer name, SIM number, plan name, date, total
        StringBuilder sb = new StringBuilder();
        sb.append("Order Details:\n");
        sb.append("Customer: ").append(customer.getFullName()).append("\n");
        sb.append("SIM Number: ").append(sim.getPhoneNumber()).append("\n");
        sb.append("Plan: ").append(plan.getPlanName()).append("\n");
        sb.append("Order Date: ").append(orderDate).append("\n");
        sb.append("Total Amount: ").append(String.format("%.2f", totalAmount)).append("\n");
        return sb.toString();
    }

    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Staff getStaff() {
        return staff;
    }

    public Sim getSim() {
        return sim;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public void setSim(Sim sim) {
        this.sim = sim;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public Plan getPlan() {
        return plan;
    }

    public void setPlan(Plan plan) {
        this.plan = plan;
    }

    
}
