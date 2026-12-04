package simstore.model;

public class PostpaidSim extends Sim {
    private double monthlyFee;
    public PostpaidSim(String phoneNumber, String carrier, double price, double monthlyFee){
        super(phoneNumber, carrier, price);
        this.monthlyFee = monthlyFee;
    }
    public PostpaidSim(int simId, String phoneNumber, String carrier, double price, String status, double monthlyFee){
        super(simId, phoneNumber, carrier, price, status);
        this.monthlyFee = monthlyFee;
    }

    @Override
    public double calculateActivationFee(){
        return price + monthlyFee;
    }
    public double getMonthlyFee() {
        return monthlyFee;
    }
    public void setMonthlyFee(double monthlyFee) {
        this.monthlyFee = monthlyFee;
    }
}
