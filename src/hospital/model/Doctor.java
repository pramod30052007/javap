package hospital.model;

/**
 * Represents a hospital doctor who can be assigned to admitted patients.
 */
public class Doctor {
    private final String doctorId;
    private String name;
    private String specialization;
    private String contactNumber;

    public Doctor(String doctorId, String name, String specialization, String contactNumber) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
        this.contactNumber = contactNumber;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    @Override
    public String toString() {
        return doctorId + " - " + name + " (" + specialization + ")";
    }
}
