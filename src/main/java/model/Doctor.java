package model;

import java.time.LocalTime;

public class Doctor implements CsvRecord {
    private String id;
    private String name;
    private String gender;
    private String dateOfBirth;
    private String specialization;
    private String department;
    private String qualification;
    private String licenseNumber;
    private String registrationNumber;
    private double consultationFee;
    private String joiningDate;
    private String status;
    private int experience;
    private String phone;
    private String email;
    private String availability;
    private String workingDays;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalTime breakStart;
    private LocalTime breakEnd;
    private int slotDuration;
    private String unitNo;
    private String buildingFloor;
    private String streetName;
    private String city;
    private String state;
    private String postalCode;
    private String country;

    public Doctor(String id, String name, String specialization, int experience, String phone, String email, String availability) {
        this(id, name, specialization, experience, phone, email, availability,
                "MONDAY;TUESDAY;WEDNESDAY;THURSDAY;FRIDAY",
                LocalTime.of(9, 0), LocalTime.of(17, 0), LocalTime.of(12, 0), LocalTime.of(13, 0), 30);
    }

    public Doctor(String id, String name, String specialization, int experience, String phone, String email,
                  String availability, String workingDays, LocalTime startTime, LocalTime endTime,
                  LocalTime breakStart, LocalTime breakEnd, int slotDuration) {
        this(id, name, "", "", phone, email, experience, specialization, specialization,
                "", "", "", 0, "", activeStatus(availability), workingDays, startTime, endTime,
                breakStart, breakEnd, slotDuration, "", "", "", "", "", "", "");
    }

    public Doctor(String id, String name, String gender, String dateOfBirth, String phone, String email,
                  int experience, String specialization, String department, String qualification,
                  String licenseNumber, String registrationNumber, double consultationFee, String joiningDate,
                  String status, String workingDays, LocalTime startTime, LocalTime endTime,
                  LocalTime breakStart, LocalTime breakEnd, int slotDuration, String unitNo,
                  String buildingFloor, String streetName, String city, String state, String postalCode,
                  String country) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.specialization = specialization;
        this.department = department == null || department.isBlank() ? specialization : department;
        this.qualification = qualification;
        this.licenseNumber = licenseNumber;
        this.registrationNumber = registrationNumber;
        this.consultationFee = consultationFee;
        this.joiningDate = joiningDate;
        this.status = status == null || status.isBlank() ? "Active" : status;
        this.experience = experience;
        this.phone = phone;
        this.email = email;
        this.availability = "Active".equalsIgnoreCase(this.status) ? "Yes" : this.status;
        this.workingDays = workingDays;
        this.startTime = startTime;
        this.endTime = endTime;
        this.breakStart = breakStart;
        this.breakEnd = breakEnd;
        this.slotDuration = slotDuration;
        this.unitNo = unitNo;
        this.buildingFloor = buildingFloor;
        this.streetName = streetName;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
    }

    public static Doctor fromCsvRow(String[] row) {
        if (row.length >= 28) {
            return new Doctor(row[0], row[1], row[2], row[3], row[4], row[5], parseInt(row[6]),
                    row[7], row[8], row[9], row[10], row[11], parseDouble(row[12]), row[13],
                    row[14], row[15], parseTime(row[16], LocalTime.of(9, 0)),
                    parseTime(row[17], LocalTime.of(17, 0)), parseTime(row[18], LocalTime.of(12, 0)),
                    parseTime(row[19], LocalTime.of(13, 0)), parseInt(row[20], 30),
                    row[21], row[22], row[23], row[24], row[25], row[26], row[27]);
        }
        if (row.length >= 12) {
            return new Doctor(row[0], row[1], row[2], parseInt(row[3]), row[4], row[5], "Yes",
                    row[6], parseTime(row[7], LocalTime.of(9, 0)), parseTime(row[8], LocalTime.of(17, 0)),
                    parseTime(row[9], LocalTime.of(12, 0)), parseTime(row[10], LocalTime.of(13, 0)), parseInt(row[11], 30));
        }
        return new Doctor(row[0], row[1], row[2], parseInt(row[3]), row[4], row[5], row.length > 6 ? row[6] : "Yes");
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id, name, gender, dateOfBirth, phone, email, String.valueOf(experience),
                specialization, department, qualification, licenseNumber, registrationNumber,
                String.valueOf(consultationFee), joiningDate, status, workingDays, startTime.toString(),
                endTime.toString(), breakStart.toString(), breakEnd.toString(), String.valueOf(slotDuration),
                unitNo, buildingFloor, streetName, city, state, postalCode, country};
    }

    private static String activeStatus(String availability) {
        return "Yes".equalsIgnoreCase(availability) || "Available".equalsIgnoreCase(availability) ? "Active" : availability;
    }

    private static int parseInt(String value) {
        return parseInt(value, 0);
    }

    private static int parseInt(String value, int fallback) {
        try { return Integer.parseInt(value); } catch (RuntimeException ex) { return fallback; }
    }

    private static double parseDouble(String value) {
        try { return Double.parseDouble(value); } catch (RuntimeException ex) { return 0; }
    }

    private static LocalTime parseTime(String value, LocalTime fallback) {
        try { return LocalTime.parse(value); } catch (RuntimeException ex) { return fallback; }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(double consultationFee) { this.consultationFee = consultationFee; }
    public String getJoiningDate() { return joiningDate; }
    public void setJoiningDate(String joiningDate) { this.joiningDate = joiningDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getExperience() { return experience; }
    public void setExperience(int experience) { this.experience = experience; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
    public String getWorkingDays() { return workingDays; }
    public void setWorkingDays(String workingDays) { this.workingDays = workingDays; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public LocalTime getBreakStart() { return breakStart; }
    public void setBreakStart(LocalTime breakStart) { this.breakStart = breakStart; }
    public LocalTime getBreakEnd() { return breakEnd; }
    public void setBreakEnd(LocalTime breakEnd) { this.breakEnd = breakEnd; }
    public int getSlotDuration() { return slotDuration; }
    public void setSlotDuration(int slotDuration) { this.slotDuration = slotDuration; }
    public String getUnitNo() { return unitNo; }
    public void setUnitNo(String unitNo) { this.unitNo = unitNo; }
    public String getBuildingFloor() { return buildingFloor; }
    public void setBuildingFloor(String buildingFloor) { this.buildingFloor = buildingFloor; }
    public String getStreetName() { return streetName; }
    public void setStreetName(String streetName) { this.streetName = streetName; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
