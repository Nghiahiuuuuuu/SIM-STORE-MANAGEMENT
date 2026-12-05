package simstore;

import simstore.gui.WebServer;

public class Main {
    public static void main(String[] args) throws Exception {
        WebServer server = new WebServer(8080);
        server.start();
        System.out.println("Open http://localhost:8080");                          
    }
}