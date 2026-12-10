package hospital.model;

/**
 * Represents an individual bed inside a hospital ward.
 */
public class Bed {
    private final String bedNumber;
    private final String wardNumber;
    private boolean occupied;
    private String currentAdmissionId;

    public Bed(String bedNumber, String wardNumber) {
        this.bedNumber = bedNumber;
        this.wardNumber = wardNumber;
        this.occupied = false;
        this.currentAdmissionId = null;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public String getWardNumber() {
        return wardNumber;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void assignAdmission(String admissionId) {
        this.occupied = true;
        this.currentAdmissionId = admissionId;
    }

    public void release() {
        this.occupied = false;
        this.currentAdmissionId = null;
    }

    public String getCurrentAdmissionId() {
        return currentAdmissionId;
    }

    @Override
    public String toString() {
        return bedNumber + (occupied ? " [Occupied]" : " [Available]");
    }
}
