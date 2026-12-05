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
        public boolean addPlan(Plan plan) {
            return isValidPlan(plan) && planDao.insert(plan);
        }

        private boolean isValidPlan(Plan plan) {
            return plan != null
                    && plan.getPlanName() != null && !plan.getPlanName().isBlank()
                    && plan.getCarrier() != null && !plan.getCarrier().isBlank()
                    && plan.getDataGb() > 0
                    && plan.getValidityDays() > 0;
        }
        public boolean updatePlan(Plan plan){
            return isValidPlan(plan) && plan.getPlanId() > 0 && planDao.update(plan);
        }  
        public boolean deletePlan(int id){
            return planDao.delete(id);
        }
        public Plan getPlanById(int id) {
            return planDao.findById(id);
        }
    }

        

