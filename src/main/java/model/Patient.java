package model;

import java.util.Objects;

public class Patient implements CsvRecord {
    private String id;
    private String name;
    private String gender;
    private int age;
    private String phone;
    private String email;
    private String bloodGroup;
    private String address;

    public Patient(String id, String name, String gender, int age, String phone, String email, String bloodGroup, String address) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.phone = phone;
        this.email = email;
        this.bloodGroup = bloodGroup;
        this.address = address;
    }

    public static Patient fromCsvRow(String[] row) {
        return new Patient(row[0], row[1], row[2], Integer.parseInt(row[3]), row[4], row[5], row[6], row[7]);
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id, name, gender, String.valueOf(age), phone, email, bloodGroup, address};
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patient patient)) return false;
        return Objects.equals(id, patient.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
