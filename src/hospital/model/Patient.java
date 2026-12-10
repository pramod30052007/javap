package hospital.model;

import java.time.LocalDate;

/**
 * Stores demographic, contact, and emergency contact details of a registered patient.
 */
public class Patient {
    private final String patientId;
    private String name;
    private int age;
    private Gender gender;
    private String contactNumber;
    private String address;
    private String emergencyContactName;
    private String emergencyContactNumber;
    private final LocalDate registrationDate;

    public Patient(
            String patientId,
            String name,
            int age,
            Gender gender,
            String contactNumber,
            String address,
            String emergencyContactName,
            String emergencyContactNumber,
            LocalDate registrationDate) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contactNumber = contactNumber;
        this.address = address;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactNumber = emergencyContactNumber;
        this.registrationDate = registrationDate;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getEmergencyContactNumber() {
        return emergencyContactNumber;
    }

    public void setEmergencyContactNumber(String emergencyContactNumber) {
        this.emergencyContactNumber = emergencyContactNumber;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public String getEmergencyContactSummary() {
        return emergencyContactName + " (" + emergencyContactNumber + ")";
    }

    @Override
    public String toString() {
        return patientId + " - " + name + " (" + age + " yrs, " + gender.getLabel() + ")";
    }
}
