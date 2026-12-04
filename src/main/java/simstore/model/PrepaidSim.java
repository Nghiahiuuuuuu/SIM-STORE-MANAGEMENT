package simstore.model;

public class PrepaidSim extends Sim {
    private double balance;

    public PrepaidSim(String phoneNumber, String carrier, double price, double balance) {
        super(phoneNumber, carrier, price);
        this.balance = balance;
    }

    public PrepaidSim(int simId, String phoneNumber, String carrier, double price,
                      String status, double balance) {
        super(simId, phoneNumber, carrier, price, status);
        this.balance = balance;
    }

    @Override
    public double calculateActivationFee() {
        return price;
    }

    public void topUp(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Top-up amount cannot be negative");
        }else {
            balance += amount;
        }
    }

    public double getBalance() {
        return balance;
    }
}