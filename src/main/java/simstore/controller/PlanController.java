package simstore.controller;

import java.util.List;

import simstore.database.PlanDAO;
import simstore.model.Plan;

public class PlanController{
    private final PlanDAO planDao = new PlanDAO();
    public List<Plan> getAllPlans(){
        return planDao.findAll();
    }
    public List<Plan> getPlansByCarrier(String carrier){
        return planDao.findByCarrier(carrier);
    }
    public boolean addPlan(Plan plan){
        if(plan == null || plan.getPlanName().isBlank() || plan.getCarrier().isBlank() || plan.getDataGb() <= 0 || plan.getValidityDays()<= 0 ){
            return false;
        }else {
            return planDao.insert(plan);
        }
    }
    public boolean updatePlan(Plan plan){
        if(plan == null || plan.getPlanName().isBlank() || plan.getCarrier().isBlank() || plan.getDataGb() <= 0 || plan.getValidityDays()<= 0 || plan.getPlanId() > 0 ){
            return false;
        } else{
            return planDao.update(plan);
        }
    }
    public boolean deletePlan(int id){
        return planDao.delete(id);
    }
}