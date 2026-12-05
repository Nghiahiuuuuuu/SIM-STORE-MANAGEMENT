package simstore;

import simstore.controller.SimController;
import simstore.model.PostpaidSim;
import simstore.model.Sim;

public class Main {
    public static void main(String[] args) {
        SimController sc = new SimController();

        System.out.println(sc.getAllSims().size());                     // expect 4
        System.out.println(sc.searchSim("0901234567").getCarrier());    // expect Viettel
        System.out.println(sc.searchSim("Viettel", "AVAILABLE").size());// expect 2
        System.out.println(sc.searchSim(40000, 60000).size());          // expect 2

        // validation
        System.out.println(sc.addSim(new PostpaidSim("123", "Viettel", 80000, 100000)));        // expect false (bad phone)
        System.out.println(sc.addSim(new PostpaidSim("0999999999", "Viettel", -5, 100000)));   // expect false (price)
        System.out.println(sc.addSim(new PostpaidSim("0999999999", "Viettel", 80000, 100000)));// expect true

        Sim added = sc.searchSim("0999999999");
        System.out.println(sc.deleteSim(added.getSimId()));             // expect true
        System.out.println(sc.getAllSims().size());                     // expect 4
    }
}