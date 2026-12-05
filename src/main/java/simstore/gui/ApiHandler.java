<<<<<<< HEAD
package simstore.gui;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import simstore.controller.AuthController;
import simstore.controller.CustomerController;
import simstore.controller.OrderController;
import simstore.controller.PlanController;
import simstore.controller.SimController;
import simstore.controller.StaffController;
import simstore.model.Customer;
import simstore.model.Order;
import simstore.model.Plan;
import simstore.model.PostpaidSim;
import simstore.model.PrepaidSim;
import simstore.model.Sim;
import simstore.model.Staff;

/**
 * GUI tier, Java side: turns HTTP requests from the browser into Controller calls
 * and turns the results into JSON. It never touches the DAO classes or SQL.
 */
public class ApiHandler implements HttpHandler {
    private final Gson gson = new Gson();

    // ONE object of each controller, shared by all requests (AuthController remembers who is logged in)
    private final AuthController auth = new AuthController();
    private final SimController simController = new SimController();
    private final CustomerController customerController = new CustomerController();
    private final PlanController planController = new PlanController();
    private final OrderController orderController = new OrderController();
    private final StaffController staffController = new StaffController();

    /** An error that is reported to the browser with an HTTP status code. */
    private static class ApiException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        private final int status;

        ApiException(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            route(ex);
        } catch (ApiException e) {
            sendJson(ex, e.status, Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            sendJson(ex, 500, Map.of("error", "Server error"));
        }
    }

    // ------------------------------------------------------------------ routing

    private void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String[] parts = ex.getRequestURI().getPath().split("/");   // "/api/sims/3" -> ["", "api", "sims", "3"]
        String resource = parts.length > 2 ? parts[2] : "";

        // public routes
        if (resource.equals("login") && method.equals("POST")) {
            login(ex);
            return;
        }
        if (resource.equals("logout") && method.equals("POST")) {
            auth.logout();
            sendJson(ex, 200, Map.of("ok", true));
            return;
        }

        // everything below needs a logged-in user
        Staff user = auth.getCurrentUser();
        if (user == null) {
            throw new ApiException(401, "Not logged in");
        }

        switch (resource) {
            case "me" -> {
                if (!method.equals("GET")) throw notAllowed();
                sendJson(ex, 200, staffToMap(user));
            }
            case "sims" -> sims(ex, method, parts);
            case "customers" -> customers(ex, method, parts);
            case "plans" -> plans(ex, method, parts, user);
            case "orders" -> orders(ex, method, parts, user);
            case "revenue" -> revenue(ex, method, user);
            case "staff" -> staff(ex, method, parts, user);
            default -> throw new ApiException(404, "Not found");
        }
    }

    private void login(HttpExchange ex) throws IOException {
        JsonObject body = readJson(ex);
        Staff s = auth.login(reqRaw(body, "username"), reqRaw(body, "password"));
        if (s == null) {
            throw new ApiException(401, "Wrong username or password");
        }
        sendJson(ex, 200, staffToMap(s));
    }

    // ------------------------------------------------------------------ SIMs

    private void sims(HttpExchange ex, String method, String[] parts) throws IOException {
        Integer id = parts.length > 3 ? parseId(parts[3]) : null;
        switch (method) {
            case "GET" -> {
                if (id == null) {
                    sendJson(ex, 200, simsToList(findSims(queryParams(ex))));
                } else {
                    sendJson(ex, 200, simToMap(requireSim(id)));
                }
            }
            case "POST" -> {
                if (id != null) throw notAllowed();
                createSim(ex);
            }
            case "PUT" -> {
                if (id == null) throw notAllowed();
                updateSim(ex, id);
            }
            case "DELETE" -> {
                if (id == null) throw notAllowed();
                if (!simController.deleteSim(id)) {
                    throw new ApiException(400, "Cannot delete: the SIM was sold or does not exist");
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
            default -> throw notAllowed();
        }
    }

    // uses the three overloaded searchSim methods of SimController
    private List<Sim> findSims(Map<String, String> q) {
        if (q.containsKey("phone")) {
            Sim found = simController.searchSim(q.get("phone"));
            List<Sim> result = new ArrayList<>();
            if (found != null) {
                result.add(found);
            }
            return result;
        }
        if (q.containsKey("carrier") && q.containsKey("status")) {
            return simController.searchSim(q.get("carrier"), q.get("status").toUpperCase());
        }
        if (q.containsKey("min") && q.containsKey("max")) {
            return simController.searchSim(queryDouble(q, "min"), queryDouble(q, "max"));
        }
        return simController.getAllSims();
    }

    private void createSim(HttpExchange ex) throws IOException {
        JsonObject b = readJson(ex);
        String type = reqStr(b, "simType").toUpperCase();
        String phone = reqStr(b, "phoneNumber");
        String carrier = reqStr(b, "carrier");
        double price = reqDouble(b, "price");

        Sim sim;
        if (type.equals("PREPAID")) {
            sim = new PrepaidSim(phone, carrier, price, optDouble(b, "balance", 0));
        } else if (type.equals("POSTPAID")) {
            sim = new PostpaidSim(phone, carrier, price, reqDouble(b, "monthlyFee"));
        } else {
            throw new ApiException(400, "simType must be PREPAID or POSTPAID");
        }
        if (!simController.addSim(sim)) {
            throw new ApiException(400, "Invalid data (phone must be 10 digits starting with 0) or the number already exists");
        }
        sendJson(ex, 201, simToMap(simController.searchSim(phone)));
    }

    private void updateSim(HttpExchange ex, int id) throws IOException {
        Sim sim = requireSim(id);
        JsonObject b = readJson(ex);
        if (b.has("carrier")) {
            sim.setCarrier(reqStr(b, "carrier"));
        }
        if (b.has("price")) {
            sim.setPrice(reqDouble(b, "price"));
        }
        if (b.has("monthlyFee") && sim instanceof PostpaidSim) {
            ((PostpaidSim) sim).setMonthlyFee(reqDouble(b, "monthlyFee"));
        }
        // phone number and status are not editable here: status only changes when a SIM is sold
        if (!simController.updateSim(sim)) {
            throw new ApiException(400, "Invalid data");
        }
        sendJson(ex, 200, simToMap(requireSim(id)));
    }

    private Sim requireSim(int id) {
        Sim sim = simController.getSimById(id);
        if (sim == null) {
            throw new ApiException(404, "SIM not found");
        }
        return sim;
    }

    // ------------------------------------------------------------------ customers

    private void customers(HttpExchange ex, String method, String[] parts) throws IOException {
        Integer id = parts.length > 3 ? parseId(parts[3]) : null;
        switch (method) {
            case "GET" -> {
                if (id == null) {
                    sendJson(ex, 200, customersToList(findCustomers(queryParams(ex))));
                } else {
                    sendJson(ex, 200, customerToMap(requireCustomer(id)));
                }
            }
            case "POST" -> {
                if (id != null) throw notAllowed();
                createCustomer(ex);
            }
            case "PUT" -> {
                if (id == null) throw notAllowed();
                updateCustomer(ex, id);
            }
            case "DELETE" -> {
                if (id == null) throw notAllowed();
                if (!customerController.deleteCustomer(id)) {
                    throw new ApiException(400, "Cannot delete: the customer has orders or does not exist");
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
            default -> throw notAllowed();
        }
    }

    // uses the two overloaded searchCustomer methods of CustomerController
    private List<Customer> findCustomers(Map<String, String> q) {
        if (q.containsKey("idNumber")) {
            Customer found = customerController.searchCustomer(q.get("idNumber"));
            List<Customer> result = new ArrayList<>();
            if (found != null) {
                result.add(found);
            }
            return result;
        }
        if (q.containsKey("name") || q.containsKey("phone")) {
            return customerController.searchCustomer(q.getOrDefault("name", ""), q.getOrDefault("phone", ""));
        }
        return customerController.getAllCustomers();
    }

    private void createCustomer(HttpExchange ex) throws IOException {
        JsonObject b = readJson(ex);
        String idNumber = reqStr(b, "idNumber");
        Customer c = new Customer(reqStr(b, "fullName"), reqStr(b, "phone"), optStr(b, "email"),
                                  idNumber, optStr(b, "address"));
        if (!customerController.addCustomer(c)) {
            throw new ApiException(400, "Invalid data (phone: 10 digits starting with 0, ID number: 9 or 12 digits) or the ID number already exists");
        }
        sendJson(ex, 201, customerToMap(customerController.searchCustomer(idNumber)));
    }

    private void updateCustomer(HttpExchange ex, int id) throws IOException {
        Customer c = requireCustomer(id);
        JsonObject b = readJson(ex);
        if (b.has("fullName")) c.setFullName(reqStr(b, "fullName"));
        if (b.has("phone")) c.setPhone(reqStr(b, "phone"));
        if (b.has("email")) c.setEmail(optStr(b, "email"));
        if (b.has("idNumber")) c.setIdNumber(reqStr(b, "idNumber"));
        if (b.has("address")) c.setAddress(optStr(b, "address"));
        if (!customerController.updateCustomer(c)) {
            throw new ApiException(400, "Invalid data or the ID number belongs to another customer");
        }
        sendJson(ex, 200, customerToMap(requireCustomer(id)));
    }

    private Customer requireCustomer(int id) {
        Customer c = customerController.getCustomerById(id);
        if (c == null) {
            throw new ApiException(404, "Customer not found");
        }
        return c;
    }

    // ------------------------------------------------------------------ plans

    private void plans(HttpExchange ex, String method, String[] parts, Staff user) throws IOException {
        Integer id = parts.length > 3 ? parseId(parts[3]) : null;
        switch (method) {
            case "GET" -> {
                if (id != null) {
                    sendJson(ex, 200, planToMap(requirePlan(id)));
                } else {
                    Map<String, String> q = queryParams(ex);
                    List<Plan> list = q.containsKey("carrier")
                            ? planController.getPlansByCarrier(q.get("carrier"))
                            : planController.getAllPlans();
                    sendJson(ex, 200, plansToList(list));
                }
            }
            case "POST" -> {
                requireAdmin(user);
                if (id != null) throw notAllowed();
                JsonObject b = readJson(ex);
                Plan p = new Plan(reqStr(b, "planName"), reqStr(b, "carrier"), reqDouble(b, "price"),
                                  reqInt(b, "dataGb"), reqInt(b, "validityDays"));
                if (!planController.addPlan(p)) {
                    throw new ApiException(400, "Invalid plan data");
                }
                sendJson(ex, 201, Map.of("ok", true));
            }
            case "PUT" -> {
                requireAdmin(user);
                if (id == null) throw notAllowed();
                Plan p = requirePlan(id);
                JsonObject b = readJson(ex);
                if (b.has("planName")) p.setPlanName(reqStr(b, "planName"));
                if (b.has("carrier")) p.setCarrier(reqStr(b, "carrier"));
                if (b.has("price")) p.setPrice(reqDouble(b, "price"));
                if (b.has("dataGb")) p.setDataGb(reqInt(b, "dataGb"));
                if (b.has("validityDays")) p.setValidityDays(reqInt(b, "validityDays"));
                if (!planController.updatePlan(p)) {
                    throw new ApiException(400, "Invalid plan data");
                }
                sendJson(ex, 200, planToMap(requirePlan(id)));
            }
            case "DELETE" -> {
                requireAdmin(user);
                if (id == null) throw notAllowed();
                if (!planController.deletePlan(id)) {
                    throw new ApiException(400, "Cannot delete: the plan is used by an order or does not exist");
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
            default -> throw notAllowed();
        }
    }

    private Plan requirePlan(int id) {
        Plan p = planController.getPlanById(id);
        if (p == null) {
            throw new ApiException(404, "Plan not found");
        }
        return p;
    }

    // ------------------------------------------------------------------ orders and revenue

    private void orders(HttpExchange ex, String method, String[] parts, Staff user) throws IOException {
        if (parts.length > 3) throw new ApiException(404, "Not found");
        if (method.equals("GET")) {
            List<Map<String, Object>> list = new ArrayList<>();
            for (Order o : orderController.getAllOrders()) {
                list.add(orderToMap(o));
            }
            sendJson(ex, 200, list);
        } else if (method.equals("POST")) {
            sell(ex, user);
        } else {
            throw notAllowed();
        }
    }

    private void sell(HttpExchange ex, Staff user) throws IOException {
        JsonObject b = readJson(ex);
        Customer customer = requireCustomer(reqInt(b, "customerId"));
        Sim sim = requireSim(reqInt(b, "simId"));
        Plan plan = requirePlan(reqInt(b, "planId"));

        // the seller is always the logged-in staff member, never taken from the browser
        if (!orderController.sellSim(customer, user, sim, plan)) {
            throw new ApiException(400, "Cannot sell: the SIM is not available or the plan belongs to another carrier");
        }
        List<Order> all = orderController.getAllOrders();      // newest order first
        sendJson(ex, 201, all.isEmpty() ? Map.of("ok", true) : orderToMap(all.get(0)));
    }

    private void revenue(HttpExchange ex, String method, Staff user) throws IOException {
        requireAdmin(user);
        if (!method.equals("GET")) throw notAllowed();
        sendJson(ex, 200, Map.of("total", orderController.getTotalRevenue()));
    }

    // ------------------------------------------------------------------ staff (admin only)

    private void staff(HttpExchange ex, String method, String[] parts, Staff user) throws IOException {
        requireAdmin(user);
        Integer id = parts.length > 3 ? parseId(parts[3]) : null;
        boolean passwordRoute = parts.length > 4 && parts[4].equals("password");
        if (parts.length > 4 && !passwordRoute) throw new ApiException(404, "Not found");

        if (passwordRoute) {                                        // POST /api/staff/{id}/password
            if (!method.equals("POST") || id == null) throw notAllowed();
            String newPassword = reqRaw(readJson(ex), "password");
            if (!staffController.changePassword(id, newPassword)) {
                throw new ApiException(400, "Password must have at least 6 characters, or the staff member does not exist");
            }
            sendJson(ex, 200, Map.of("ok", true));
            return;
        }

        switch (method) {
            case "GET" -> {
                if (id == null) {
                    List<Map<String, Object>> list = new ArrayList<>();
                    for (Staff s : staffController.getAllStaff()) {
                        list.add(staffToMap(s));
                    }
                    sendJson(ex, 200, list);
                } else {
                    sendJson(ex, 200, staffToMap(requireStaff(id)));
                }
            }
            case "POST" -> {
                if (id != null) throw notAllowed();
                JsonObject b = readJson(ex);
                String role = optStr(b, "role");
                role = role == null ? "STAFF" : role.toUpperCase();
                Staff s = new Staff(reqStr(b, "fullName"), optStr(b, "phone"), optStr(b, "email"),
                                    reqStr(b, "username"), "", role);
                if (!staffController.addStaff(s, reqRaw(b, "password"))) {
                    throw new ApiException(400, "Invalid data, password shorter than 6 characters, or the username already exists");
                }
                sendJson(ex, 201, Map.of("ok", true));
            }
            case "PUT" -> {
                if (id == null) throw notAllowed();
                Staff s = requireStaff(id);
                JsonObject b = readJson(ex);
                if (b.has("fullName")) s.setFullName(reqStr(b, "fullName"));
                if (b.has("phone")) s.setPhone(optStr(b, "phone"));
                if (b.has("email")) s.setEmail(optStr(b, "email"));
                if (b.has("username")) s.setUsername(reqStr(b, "username"));
                if (b.has("role")) s.setRole(reqStr(b, "role").toUpperCase());
                if (!staffController.updateStaff(s)) {
                    throw new ApiException(400, "Invalid data, the username is taken, or this would remove the last admin");
                }
                sendJson(ex, 200, staffToMap(requireStaff(id)));
            }
            case "DELETE" -> {
                if (id == null) throw notAllowed();
                if (id == user.getStaffId()) {
                    throw new ApiException(400, "You cannot delete your own account");
                }
                if (!staffController.deleteStaff(id)) {
                    throw new ApiException(400, "Cannot delete: the staff member has orders, is the last admin, or does not exist");
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
            default -> throw notAllowed();
        }
    }

    private Staff requireStaff(int id) {
        Staff s = staffController.getStaffById(id);
        if (s == null) {
            throw new ApiException(404, "Staff member not found");
        }
        return s;
    }

    private void requireAdmin(Staff user) {
        if (!user.isAdmin()) {
            throw new ApiException(403, "Admin only");
        }
    }

    // ------------------------------------------------------------------ objects -> JSON (built by hand)

    // Never send passwordHash to the browser.
    private Map<String, Object> staffToMap(Staff s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getStaffId());
        m.put("fullName", s.getFullName());
        m.put("phone", s.getPhone());
        m.put("email", s.getEmail());
        m.put("username", s.getUsername());
        m.put("role", s.getRole());
        return m;
    }

    private Map<String, Object> simToMap(Sim s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getSimId());
        m.put("phoneNumber", s.getPhoneNumber());
        m.put("carrier", s.getCarrier());
        m.put("price", s.getPrice());
        m.put("status", s.getStatus());
        if (s instanceof PrepaidSim) {
            m.put("simType", "PREPAID");
            m.put("balance", ((PrepaidSim) s).getBalance());
        } else if (s instanceof PostpaidSim) {
            m.put("simType", "POSTPAID");
            m.put("monthlyFee", ((PostpaidSim) s).getMonthlyFee());
        }
        m.put("activationFee", s.calculateActivationFee());   // polymorphism: each SIM type has its own formula
        return m;
    }

    private Map<String, Object> customerToMap(Customer c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getCustomerId());
        m.put("fullName", c.getFullName());
        m.put("phone", c.getPhone());
        m.put("email", c.getEmail());
        m.put("idNumber", c.getIdNumber());
        m.put("address", c.getAddress());
        return m;
    }

    private Map<String, Object> planToMap(Plan p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getPlanId());
        m.put("planName", p.getPlanName());
        m.put("carrier", p.getCarrier());
        m.put("price", p.getPrice());
        m.put("dataGb", p.getDataGb());
        m.put("validityDays", p.getValidityDays());
        return m;
    }

    private Map<String, Object> orderToMap(Order o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getOrderId());
        m.put("orderDate", String.valueOf(o.getOrderDate()));   // LocalDate -> "2026-12-05"
        m.put("customerName", o.getCustomer().getFullName());
        m.put("phoneNumber", o.getSim().getPhoneNumber());
        m.put("carrier", o.getSim().getCarrier());
        m.put("planName", o.getPlan().getPlanName());
        m.put("staffName", o.getStaff().getFullName());
        m.put("totalAmount", o.getTotalAmount());
        return m;
    }

    private List<Map<String, Object>> simsToList(List<Sim> sims) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Sim s : sims) list.add(simToMap(s));
        return list;
    }

    private List<Map<String, Object>> customersToList(List<Customer> customers) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Customer c : customers) list.add(customerToMap(c));
        return list;
    }

    private List<Map<String, Object>> plansToList(List<Plan> plans) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Plan p : plans) list.add(planToMap(p));
        return list;
    }

    // ------------------------------------------------------------------ small helpers

    private ApiException notAllowed() {
        return new ApiException(405, "Method not allowed");
    }

    private int parseId(String text) {
        try {
            int id = Integer.parseInt(text);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid id");
        }
    }

    // query string -> map; blank values are ignored, so "?phone=" means "no phone filter"
    private Map<String, String> queryParams(HttpExchange ex) {
        Map<String, String> q = new HashMap<>();
        String raw = ex.getRequestURI().getRawQuery();
        if (raw == null || raw.isEmpty()) {
            return q;
        }
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            String key = eq < 0 ? pair : pair.substring(0, eq);
            String value = eq < 0 ? "" : pair.substring(eq + 1);
            value = URLDecoder.decode(value, StandardCharsets.UTF_8).trim();
            if (!value.isEmpty()) {
                q.put(URLDecoder.decode(key, StandardCharsets.UTF_8), value);
            }
        }
        return q;
    }

    private double queryDouble(Map<String, String> q, String key) {
        try {
            return Double.parseDouble(q.get(key));
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid number: " + key);
        }
    }

    private JsonObject readJson(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (body.isBlank()) {
            throw new ApiException(400, "Empty request body");
        }
        try {
            return JsonParser.parseString(body).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            throw new ApiException(400, "Invalid JSON");
        }
    }

    // text exactly as sent (used for passwords: spaces are part of the password)
    private String reqRaw(JsonObject b, String key) {
        if (!b.has(key) || b.get(key).isJsonNull()) {
            throw new ApiException(400, "Missing field: " + key);
        }
        try {
            return b.get(key).getAsString();
        } catch (UnsupportedOperationException | IllegalStateException e) {
            throw new ApiException(400, "Invalid field: " + key);
        }
    }

    // optional text, trimmed; null when missing
    private String optStr(JsonObject b, String key) {
        if (!b.has(key) || b.get(key).isJsonNull()) {
            return null;
        }
        return reqRaw(b, key).trim();
    }

    private String reqStr(JsonObject b, String key) {
        String value = optStr(b, key);
        if (value == null || value.isEmpty()) {
            throw new ApiException(400, "Missing field: " + key);
        }
        return value;
    }

    private double reqDouble(JsonObject b, String key) {
        try {
            return Double.parseDouble(reqStr(b, key));
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid number: " + key);
        }
    }

    private double optDouble(JsonObject b, String key, double fallback) {
        return optStr(b, key) == null ? fallback : reqDouble(b, key);
    }

    private int reqInt(JsonObject b, String key) {
        try {
            return Integer.parseInt(reqStr(b, key));
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid whole number: " + key);
        }
    }

    private void sendJson(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = gson.toJson(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
=======
package simstore.gui;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import simstore.controller.AuthController;
import simstore.controller.CustomerController;
import simstore.controller.OrderController;
import simstore.controller.PlanController;
import simstore.controller.SimController;
import simstore.controller.StaffController;
import simstore.model.Customer;
import simstore.model.Order;
import simstore.model.Plan;
import simstore.model.PostpaidSim;
import simstore.model.PrepaidSim;
import simstore.model.Sim;
import simstore.model.Staff;

/**
 * GUI tier, Java side: turns HTTP requests from the browser into Controller calls
 * and turns the results into JSON. It never touches the DAO classes or SQL.
 */
public class ApiHandler implements HttpHandler {
    private final Gson gson = new Gson();

    // ONE object of each controller, shared by all requests (AuthController remembers who is logged in)
    private final AuthController auth = new AuthController();
    private final SimController simController = new SimController();
    private final CustomerController customerController = new CustomerController();
    private final PlanController planController = new PlanController();
    private final OrderController orderController = new OrderController();
    private final StaffController staffController = new StaffController();

    /** An error that is reported to the browser with an HTTP status code. */
    private static class ApiException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        private final int status;

        ApiException(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            route(ex);
        } catch (ApiException e) {
            sendJson(ex, e.status, Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            sendJson(ex, 500, Map.of("error", "Server error"));
        }
    }

    // ------------------------------------------------------------------ routing

    private void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String[] parts = ex.getRequestURI().getPath().split("/");   // "/api/sims/3" -> ["", "api", "sims", "3"]
        String resource = parts.length > 2 ? parts[2] : "";

        // public routes
        if (resource.equals("login") && method.equals("POST")) {
            login(ex);
            return;
        }
        if (resource.equals("logout") && method.equals("POST")) {
            auth.logout();
            sendJson(ex, 200, Map.of("ok", true));
            return;
        }

        // everything below needs a logged-in user
        Staff user = auth.getCurrentUser();
        if (user == null) {
            throw new ApiException(401, "Not logged in");
        }

        switch (resource) {
            case "me" -> {
                if (!method.equals("GET")) throw notAllowed();
                sendJson(ex, 200, staffToMap(user));
            }
            case "sims" -> sims(ex, method, parts);
            case "customers" -> customers(ex, method, parts);
            case "plans" -> plans(ex, method, parts, user);
            case "orders" -> orders(ex, method, parts, user);
            case "revenue" -> revenue(ex, method, user);
            case "staff" -> staff(ex, method, parts, user);
            default -> throw new ApiException(404, "Not found");
        }
    }

    private void login(HttpExchange ex) throws IOException {
        JsonObject body = readJson(ex);
        Staff s = auth.login(reqRaw(body, "username"), reqRaw(body, "password"));
        if (s == null) {
            throw new ApiException(401, "Wrong username or password");
        }
        sendJson(ex, 200, staffToMap(s));
    }

    // ------------------------------------------------------------------ SIMs

    private void sims(HttpExchange ex, String method, String[] parts) throws IOException {
        Integer id = parts.length > 3 ? parseId(parts[3]) : null;
        switch (method) {
            case "GET" -> {
                if (id == null) {
                    sendJson(ex, 200, simsToList(findSims(queryParams(ex))));
                } else {
                    sendJson(ex, 200, simToMap(requireSim(id)));
                }
            }
            case "POST" -> {
                if (id != null) throw notAllowed();
                createSim(ex);
            }
            case "PUT" -> {
                if (id == null) throw notAllowed();
                updateSim(ex, id);
            }
            case "DELETE" -> {
                if (id == null) throw notAllowed();
                if (!simController.deleteSim(id)) {
                    throw new ApiException(400, "Cannot delete: the SIM was sold or does not exist");
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
            default -> throw notAllowed();
        }
    }

    // uses the three overloaded searchSim methods of SimController
    private List<Sim> findSims(Map<String, String> q) {
        if (q.containsKey("phone")) {
            Sim found = simController.searchSim(q.get("phone"));
            List<Sim> result = new ArrayList<>();
            if (found != null) {
                result.add(found);
            }
            return result;
        }
        if (q.containsKey("carrier") && q.containsKey("status")) {
            return simController.searchSim(q.get("carrier"), q.get("status").toUpperCase());
        }
        if (q.containsKey("min") && q.containsKey("max")) {
            return simController.searchSim(queryDouble(q, "min"), queryDouble(q, "max"));
        }
        return simController.getAllSims();
    }

    private void createSim(HttpExchange ex) throws IOException {
        JsonObject b = readJson(ex);
        String type = reqStr(b, "simType").toUpperCase();
        String phone = reqStr(b, "phoneNumber");
        String carrier = reqStr(b, "carrier");
        double price = reqDouble(b, "price");

        Sim sim;
        if (type.equals("PREPAID")) {
            sim = new PrepaidSim(phone, carrier, price, optDouble(b, "balance", 0));
        } else if (type.equals("POSTPAID")) {
            sim = new PostpaidSim(phone, carrier, price, reqDouble(b, "monthlyFee"));
        } else {
            throw new ApiException(400, "simType must be PREPAID or POSTPAID");
        }
        if (!simController.addSim(sim)) {
            throw new ApiException(400, "Invalid data (phone must be 10 digits starting with 0) or the number already exists");
        }
        sendJson(ex, 201, simToMap(simController.searchSim(phone)));
    }

    private void updateSim(HttpExchange ex, int id) throws IOException {
        Sim sim = requireSim(id);
        JsonObject b = readJson(ex);
        if (b.has("carrier")) {
            sim.setCarrier(reqStr(b, "carrier"));
        }
        if (b.has("price")) {
            sim.setPrice(reqDouble(b, "price"));
        }
        if (b.has("monthlyFee") && sim instanceof PostpaidSim) {
            ((PostpaidSim) sim).setMonthlyFee(reqDouble(b, "monthlyFee"));
        }
        // phone number and status are not editable here: status only changes when a SIM is sold
        if (!simController.updateSim(sim)) {
            throw new ApiException(400, "Invalid data");
        }
        sendJson(ex, 200, simToMap(requireSim(id)));
    }

    private Sim requireSim(int id) {
        Sim sim = simController.getSimById(id);
        if (sim == null) {
            throw new ApiException(404, "SIM not found");
        }
        return sim;
    }

    // ------------------------------------------------------------------ customers

    private void customers(HttpExchange ex, String method, String[] parts) throws IOException {
        Integer id = parts.length > 3 ? parseId(parts[3]) : null;
        switch (method) {
            case "GET" -> {
                if (id == null) {
                    sendJson(ex, 200, customersToList(findCustomers(queryParams(ex))));
                } else {
                    sendJson(ex, 200, customerToMap(requireCustomer(id)));
                }
            }
            case "POST" -> {
                if (id != null) throw notAllowed();
                createCustomer(ex);
            }
            case "PUT" -> {
                if (id == null) throw notAllowed();
                updateCustomer(ex, id);
            }
            case "DELETE" -> {
                if (id == null) throw notAllowed();
                if (!customerController.deleteCustomer(id)) {
                    throw new ApiException(400, "Cannot delete: the customer has orders or does not exist");
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
            default -> throw notAllowed();
        }
    }

    // uses the two overloaded searchCustomer methods of CustomerController
    private List<Customer> findCustomers(Map<String, String> q) {
        if (q.containsKey("idNumber")) {
            Customer found = customerController.searchCustomer(q.get("idNumber"));
            List<Customer> result = new ArrayList<>();
            if (found != null) {
                result.add(found);
            }
            return result;
        }
        if (q.containsKey("name") || q.containsKey("phone")) {
            return customerController.searchCustomer(q.getOrDefault("name", ""), q.getOrDefault("phone", ""));
        }
        return customerController.getAllCustomers();
    }

    private void createCustomer(HttpExchange ex) throws IOException {
        JsonObject b = readJson(ex);
        String idNumber = reqStr(b, "idNumber");
        Customer c = new Customer(reqStr(b, "fullName"), reqStr(b, "phone"), optStr(b, "email"),
                                  idNumber, optStr(b, "address"));
        if (!customerController.addCustomer(c)) {
            throw new ApiException(400, "Invalid data (phone: 10 digits starting with 0, ID number: 9 or 12 digits) or the ID number already exists");
        }
        sendJson(ex, 201, customerToMap(customerController.searchCustomer(idNumber)));
    }

    private void updateCustomer(HttpExchange ex, int id) throws IOException {
        Customer c = requireCustomer(id);
        JsonObject b = readJson(ex);
        if (b.has("fullName")) c.setFullName(reqStr(b, "fullName"));
        if (b.has("phone")) c.setPhone(reqStr(b, "phone"));
        if (b.has("email")) c.setEmail(optStr(b, "email"));
        if (b.has("idNumber")) c.setIdNumber(reqStr(b, "idNumber"));
        if (b.has("address")) c.setAddress(optStr(b, "address"));
        if (!customerController.updateCustomer(c)) {
            throw new ApiException(400, "Invalid data or the ID number belongs to another customer");
        }
        sendJson(ex, 200, customerToMap(requireCustomer(id)));
    }

    private Customer requireCustomer(int id) {
        Customer c = customerController.getCustomerById(id);
        if (c == null) {
            throw new ApiException(404, "Customer not found");
        }
        return c;
    }

    // ------------------------------------------------------------------ plans

    private void plans(HttpExchange ex, String method, String[] parts, Staff user) throws IOException {
        Integer id = parts.length > 3 ? parseId(parts[3]) : null;
        switch (method) {
            case "GET" -> {
                if (id != null) {
                    sendJson(ex, 200, planToMap(requirePlan(id)));
                } else {
                    Map<String, String> q = queryParams(ex);
                    List<Plan> list = q.containsKey("carrier")
                            ? planController.getPlansByCarrier(q.get("carrier"))
                            : planController.getAllPlans();
                    sendJson(ex, 200, plansToList(list));
                }
            }
            case "POST" -> {
                requireAdmin(user);
                if (id != null) throw notAllowed();
                JsonObject b = readJson(ex);
                Plan p = new Plan(reqStr(b, "planName"), reqStr(b, "carrier"), reqDouble(b, "price"),
                                  reqInt(b, "dataGb"), reqInt(b, "validityDays"));
                if (!planController.addPlan(p)) {
                    throw new ApiException(400, "Invalid plan data");
                }
                sendJson(ex, 201, Map.of("ok", true));
            }
            case "PUT" -> {
                requireAdmin(user);
                if (id == null) throw notAllowed();
                Plan p = requirePlan(id);
                JsonObject b = readJson(ex);
                if (b.has("planName")) p.setPlanName(reqStr(b, "planName"));
                if (b.has("carrier")) p.setCarrier(reqStr(b, "carrier"));
                if (b.has("price")) p.setPrice(reqDouble(b, "price"));
                if (b.has("dataGb")) p.setDataGb(reqInt(b, "dataGb"));
                if (b.has("validityDays")) p.setValidityDays(reqInt(b, "validityDays"));
                if (!planController.updatePlan(p)) {
                    throw new ApiException(400, "Invalid plan data");
                }
                sendJson(ex, 200, planToMap(requirePlan(id)));
            }
            case "DELETE" -> {
                requireAdmin(user);
                if (id == null) throw notAllowed();
                if (!planController.deletePlan(id)) {
                    throw new ApiException(400, "Cannot delete: the plan is used by an order or does not exist");
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
            default -> throw notAllowed();
        }
    }

    private Plan requirePlan(int id) {
        Plan p = planController.getPlanById(id);
        if (p == null) {
            throw new ApiException(404, "Plan not found");
        }
        return p;
    }

    // ------------------------------------------------------------------ orders and revenue

    private void orders(HttpExchange ex, String method, String[] parts, Staff user) throws IOException {
        if (parts.length > 3) throw new ApiException(404, "Not found");
        if (method.equals("GET")) {
            List<Map<String, Object>> list = new ArrayList<>();
            for (Order o : orderController.getAllOrders()) {
                list.add(orderToMap(o));
            }
            sendJson(ex, 200, list);
        } else if (method.equals("POST")) {
            sell(ex, user);
        } else {
            throw notAllowed();
        }
    }

    private void sell(HttpExchange ex, Staff user) throws IOException {
        JsonObject b = readJson(ex);
        Customer customer = requireCustomer(reqInt(b, "customerId"));
        Sim sim = requireSim(reqInt(b, "simId"));
        Plan plan = requirePlan(reqInt(b, "planId"));

        // the seller is always the logged-in staff member, never taken from the browser
        if (!orderController.sellSim(customer, user, sim, plan)) {
            throw new ApiException(400, "Cannot sell: the SIM is not available or the plan belongs to another carrier");
        }
        List<Order> all = orderController.getAllOrders();      // newest order first
        sendJson(ex, 201, all.isEmpty() ? Map.of("ok", true) : orderToMap(all.get(0)));
    }

    private void revenue(HttpExchange ex, String method, Staff user) throws IOException {
        requireAdmin(user);
        if (!method.equals("GET")) throw notAllowed();
        sendJson(ex, 200, Map.of("total", orderController.getTotalRevenue()));
    }

    // ------------------------------------------------------------------ staff (admin only)

    private void staff(HttpExchange ex, String method, String[] parts, Staff user) throws IOException {
        requireAdmin(user);
        Integer id = parts.length > 3 ? parseId(parts[3]) : null;
        boolean passwordRoute = parts.length > 4 && parts[4].equals("password");
        if (parts.length > 4 && !passwordRoute) throw new ApiException(404, "Not found");

        if (passwordRoute) {                                        // POST /api/staff/{id}/password
            if (!method.equals("POST") || id == null) throw notAllowed();
            String newPassword = reqRaw(readJson(ex), "password");
            if (!staffController.changePassword(id, newPassword)) {
                throw new ApiException(400, "Password must have at least 6 characters, or the staff member does not exist");
            }
            sendJson(ex, 200, Map.of("ok", true));
            return;
        }

        switch (method) {
            case "GET" -> {
                if (id == null) {
                    List<Map<String, Object>> list = new ArrayList<>();
                    for (Staff s : staffController.getAllStaff()) {
                        list.add(staffToMap(s));
                    }
                    sendJson(ex, 200, list);
                } else {
                    sendJson(ex, 200, staffToMap(requireStaff(id)));
                }
            }
            case "POST" -> {
                if (id != null) throw notAllowed();
                JsonObject b = readJson(ex);
                String role = optStr(b, "role");
                role = role == null ? "STAFF" : role.toUpperCase();
                Staff s = new Staff(reqStr(b, "fullName"), optStr(b, "phone"), optStr(b, "email"),
                                    reqStr(b, "username"), "", role);
                if (!staffController.addStaff(s, reqRaw(b, "password"))) {
                    throw new ApiException(400, "Invalid data, password shorter than 6 characters, or the username already exists");
                }
                sendJson(ex, 201, Map.of("ok", true));
            }
            case "PUT" -> {
                if (id == null) throw notAllowed();
                Staff s = requireStaff(id);
                JsonObject b = readJson(ex);
                if (b.has("fullName")) s.setFullName(reqStr(b, "fullName"));
                if (b.has("phone")) s.setPhone(optStr(b, "phone"));
                if (b.has("email")) s.setEmail(optStr(b, "email"));
                if (b.has("username")) s.setUsername(reqStr(b, "username"));
                if (b.has("role")) s.setRole(reqStr(b, "role").toUpperCase());
                if (!staffController.updateStaff(s)) {
                    throw new ApiException(400, "Invalid data, the username is taken, or this would remove the last admin");
                }
                sendJson(ex, 200, staffToMap(requireStaff(id)));
            }
            case "DELETE" -> {
                if (id == null) throw notAllowed();
                if (id == user.getStaffId()) {
                    throw new ApiException(400, "You cannot delete your own account");
                }
                if (!staffController.deleteStaff(id)) {
                    throw new ApiException(400, "Cannot delete: the staff member has orders, is the last admin, or does not exist");
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
            default -> throw notAllowed();
        }
    }

    private Staff requireStaff(int id) {
        Staff s = staffController.getStaffById(id);
        if (s == null) {
            throw new ApiException(404, "Staff member not found");
        }
        return s;
    }

    private void requireAdmin(Staff user) {
        if (!user.isAdmin()) {
            throw new ApiException(403, "Admin only");
        }
    }

    // ------------------------------------------------------------------ objects -> JSON (built by hand)

    // Never send passwordHash to the browser.
    private Map<String, Object> staffToMap(Staff s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getStaffId());
        m.put("fullName", s.getFullName());
        m.put("phone", s.getPhone());
        m.put("email", s.getEmail());
        m.put("username", s.getUsername());
        m.put("role", s.getRole());
        return m;
    }

    private Map<String, Object> simToMap(Sim s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getSimId());
        m.put("phoneNumber", s.getPhoneNumber());
        m.put("carrier", s.getCarrier());
        m.put("price", s.getPrice());
        m.put("status", s.getStatus());
        if (s instanceof PrepaidSim) {
            m.put("simType", "PREPAID");
            m.put("balance", ((PrepaidSim) s).getBalance());
        } else if (s instanceof PostpaidSim) {
            m.put("simType", "POSTPAID");
            m.put("monthlyFee", ((PostpaidSim) s).getMonthlyFee());
        }
        m.put("activationFee", s.calculateActivationFee());   // polymorphism: each SIM type has its own formula
        return m;
    }

    private Map<String, Object> customerToMap(Customer c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getCustomerId());
        m.put("fullName", c.getFullName());
        m.put("phone", c.getPhone());
        m.put("email", c.getEmail());
        m.put("idNumber", c.getIdNumber());
        m.put("address", c.getAddress());
        return m;
    }

    private Map<String, Object> planToMap(Plan p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getPlanId());
        m.put("planName", p.getPlanName());
        m.put("carrier", p.getCarrier());
        m.put("price", p.getPrice());
        m.put("dataGb", p.getDataGb());
        m.put("validityDays", p.getValidityDays());
        return m;
    }

    private Map<String, Object> orderToMap(Order o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getOrderId());
        m.put("orderDate", String.valueOf(o.getOrderDate()));   // LocalDate -> "2026-12-05"
        m.put("customerName", o.getCustomer().getFullName());
        m.put("phoneNumber", o.getSim().getPhoneNumber());
        m.put("carrier", o.getSim().getCarrier());
        m.put("planName", o.getPlan().getPlanName());
        m.put("staffName", o.getStaff().getFullName());
        m.put("totalAmount", o.getTotalAmount());
        return m;
    }

    private List<Map<String, Object>> simsToList(List<Sim> sims) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Sim s : sims) list.add(simToMap(s));
        return list;
    }

    private List<Map<String, Object>> customersToList(List<Customer> customers) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Customer c : customers) list.add(customerToMap(c));
        return list;
    }

    private List<Map<String, Object>> plansToList(List<Plan> plans) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Plan p : plans) list.add(planToMap(p));
        return list;
    }

    // ------------------------------------------------------------------ small helpers

    private ApiException notAllowed() {
        return new ApiException(405, "Method not allowed");
    }

    private int parseId(String text) {
        try {
            int id = Integer.parseInt(text);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid id");
        }
    }

    // query string -> map; blank values are ignored, so "?phone=" means "no phone filter"
    private Map<String, String> queryParams(HttpExchange ex) {
        Map<String, String> q = new HashMap<>();
        String raw = ex.getRequestURI().getRawQuery();
        if (raw == null || raw.isEmpty()) {
            return q;
        }
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            String key = eq < 0 ? pair : pair.substring(0, eq);
            String value = eq < 0 ? "" : pair.substring(eq + 1);
            value = URLDecoder.decode(value, StandardCharsets.UTF_8).trim();
            if (!value.isEmpty()) {
                q.put(URLDecoder.decode(key, StandardCharsets.UTF_8), value);
            }
        }
        return q;
    }

    private double queryDouble(Map<String, String> q, String key) {
        try {
            return Double.parseDouble(q.get(key));
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid number: " + key);
        }
    }

    private JsonObject readJson(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (body.isBlank()) {
            throw new ApiException(400, "Empty request body");
        }
        try {
            return JsonParser.parseString(body).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            throw new ApiException(400, "Invalid JSON");
        }
    }

    // text exactly as sent (used for passwords: spaces are part of the password)
    private String reqRaw(JsonObject b, String key) {
        if (!b.has(key) || b.get(key).isJsonNull()) {
            throw new ApiException(400, "Missing field: " + key);
        }
        try {
            return b.get(key).getAsString();
        } catch (UnsupportedOperationException | IllegalStateException e) {
            throw new ApiException(400, "Invalid field: " + key);
        }
    }

    // optional text, trimmed; null when missing
    private String optStr(JsonObject b, String key) {
        if (!b.has(key) || b.get(key).isJsonNull()) {
            return null;
        }
        return reqRaw(b, key).trim();
    }

    private String reqStr(JsonObject b, String key) {
        String value = optStr(b, key);
        if (value == null || value.isEmpty()) {
            throw new ApiException(400, "Missing field: " + key);
        }
        return value;
    }

    private double reqDouble(JsonObject b, String key) {
        try {
            return Double.parseDouble(reqStr(b, key));
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid number: " + key);
        }
    }

    private double optDouble(JsonObject b, String key, double fallback) {
        return optStr(b, key) == null ? fallback : reqDouble(b, key);
    }

    private int reqInt(JsonObject b, String key) {
        try {
            return Integer.parseInt(reqStr(b, key));
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid whole number: " + key);
        }
    }

    private void sendJson(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = gson.toJson(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
>>>>>>> 311f12da798c426894c806cbbd795decd98ac989
