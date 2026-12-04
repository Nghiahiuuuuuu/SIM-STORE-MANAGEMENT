package simstore.model;

public class Plan {
    private int planId;
    private String planName;
    private String carrier;
    private double price;
    private int dataGb;
    private int validityDays;

    public Plan(String planName, String carrier, double price, int dataGb, int validityDays) {
        this.planName = planName;
        this.carrier = carrier;
        this.price = price;
        this.dataGb = dataGb;
        this.validityDays = validityDays;
    }
    public Plan(int planId, String planName, String carrier, double price, int dataGb, int validityDays) {
        this.planId = planId;
        this.planName = planName;
        this.carrier = carrier;
        this.price = price;
        this.dataGb = dataGb;
        this.validityDays = validityDays;
        //set planId
        
    }
    public String getDescription() {
        return String.format("%s - %s - $%.2f - %dGB - %d days", planName, carrier, price, dataGb, validityDays);
    }

    public int getPlanId() {
        return planId;
    }

    public String getPlanName() {
        return planName;
    }

    public String getCarrier() {
        return carrier;
    }

    public double getPrice() {
        return price;
    }

    public int getDataGb() {
        return dataGb;
    }

    public int getValidityDays() {
        return validityDays;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setDataGb(int dataGb) {
        this.dataGb = dataGb;
    }

    public void setValidityDays(int validityDays) {
        this.validityDays = validityDays;
    }
    @Override
    public String toString() {
        return getDescription();
    }
}
