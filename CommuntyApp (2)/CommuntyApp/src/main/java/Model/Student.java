package Model;

public class Student {

    private int id;
    private String name;
    private String email;
    private String phone;
    private String major;

    public Student() {
    }

    public Student(String name, String email, String phone, String major) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.major = major;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}
