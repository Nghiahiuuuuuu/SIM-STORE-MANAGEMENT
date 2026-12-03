package simstore.model;

public class Staff extends Person {
    private int staffId;
    private String username;
    private String passwordHash;
    private String role;

    public Staff(String fullName, String phone, String email, String username, String passwordHash, String role) {
        super(fullName, phone, email);
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }
    public Staff(int staffId, String fullName, String phone, String email, String username, String passwordHash, String role) {
        super(fullName, phone, email);
        this.staffId = staffId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }
    @Override
    public String getRole() {
        return role;
    }
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public int getStaffId() {
        return staffId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setRole(String role) {
        this.role = role;
    }
    
}
