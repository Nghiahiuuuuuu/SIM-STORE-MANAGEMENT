package simstore.model;

public abstract class Sim {
    public static final String STATUS_AVAILABLE = "AVAILABLE";
    public static final String STATUS_SOLD = "SOLD";
    
    private int simId;
    private final String phoneNumber;
    private String carrier;
    protected double price;
    private String status;

    protected Sim(String phoneNumber, String carrier, double price) {
        this.phoneNumber = phoneNumber;
        this.carrier = carrier;
        this.price = price;
        this.status = STATUS_AVAILABLE;
    }
    protected Sim(int simId, String phoneNumber, String carrier, double price, String status) {
        this.simId = simId;
        this.phoneNumber = phoneNumber;
        this.carrier = carrier;
        this.price = price;
        this.status = status;
    }
    public abstract double calculateActivationFee();
    public boolean isAvailable() {
        return STATUS_AVAILABLE.equals(status);
    }

    public int getSimId() {
        return simId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getCarrier() {
        return carrier;
    }

    public double getPrice() {
        return price;
    }

    public String getStatus() {
        return status;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Sim{");
        sb.append("simId=").append(simId);
        sb.append(", phoneNumber=").append(phoneNumber);
        sb.append(", carrier=").append(carrier);
        sb.append(", price=").append(price);
        sb.append(", status=").append(status);
        sb.append('}');
        return sb.toString();
    }   
}
