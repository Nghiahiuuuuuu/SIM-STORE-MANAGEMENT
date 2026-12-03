package simstore.model;

public class Customer extends Person {
    private int customerId;
    private String idNumber;
    private String address;

    public Customer(String fullName, String phone, String email, String idNumber, String address) {
        super(fullName, phone, email);
        this.idNumber = idNumber;
        this.address = address;
    }
    public Customer(int customerId, String fullName, String phone, String email, String idNumber, String address){
        super(fullName, phone, email);
        this.customerId = customerId;
        this.idNumber = idNumber;
        this.address = address;
    }
    @Override 
    public String getRole() {
        return "CUSTOMER";
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public void setAddress(String address) {
        this.address = address;
    }

}
