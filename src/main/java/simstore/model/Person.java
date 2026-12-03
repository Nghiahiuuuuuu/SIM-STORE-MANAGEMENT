package simstore.model;

public abstract class Person {
    private String fullName;
    private String phone;
    private String email;

    protected Person(String fullName, String phone, String email) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }
    public abstract String getRole();

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Person{");
        sb.append("fullName=").append(fullName);
        sb.append(", phone=").append(phone);
        sb.append(", email=").append(email);
        sb.append('}');
        return sb.toString();
    }
    

}
