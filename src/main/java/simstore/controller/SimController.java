package simstore.controller;

import java.util.List;

import simstore.database.CustomerDAO;
import simstore.database.PlanDAO;
import simstore.database.SimDAO;
import simstore.model.Customer;
import simstore.model.Plan;
import simstore.model.Sim;

public class SimController {
    private final CustomerDAO customerDao = new CustomerDAO();
    private final PlanDAO planDao = new PlanDAO();
    private final SimDAO simDao = new SimDAO();

    public List<Sim> getAllSims() {
        return simDao.findAll();
    }

    public boolean addSim(Sim sim) {
        if (sim == null || !isValidPhone(sim.getPhoneNumber()) || sim.getCarrier() == null || sim.getCarrier().isBlank() || sim.getPrice() <= 0) {
            return false;
        } else {
            return simDao.insert(sim);
        }
    }

    public boolean updateSim(Sim sim) {
        //same checks (carrier, price) + sim.getSimId() > 0, then simDao.update(sim)
        if(sim == null || sim.getSimId() <= 0 || !isValidPhone(sim.getPhoneNumber()) || sim.getCarrier() == null || sim.getCarrier().isBlank() || sim.getPrice() <= 0) {
            return false;
        } else{
            return simDao.update(sim);
        }
    }

    public boolean deleteSim(int simId) {
        Sim sim = simDao.findById(simId);
        if(sim == null || !sim.getStatus().equals("AVAILABLE")){
            return false;
        } else{
            return simDao.delete(simId);
        }
    }

    
    public Sim searchSim(String phoneNumber){  
        Sim sim = simDao.findByPhoneNumber(phoneNumber);
        return sim;
    }
    public List<Sim> searchSim(String carrier, String status){
        List<Sim> sim = simDao.findByCarrierAndStatus(carrier, status);
        return sim;
    }
    public List<Sim> searchSim(double min, double max){
        List<Sim> sim = simDao.findByPriceRange(min, max);
        return sim;
    }

    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("0\\d{9}");
    }
    public Sim getSimById(int id) { return simDao.findById(id); }
    public Customer getCustomerById(int id) { return customerDao.findById(id); }
    public Plan getPlanById(int id) { return planDao.findById(id); }
}