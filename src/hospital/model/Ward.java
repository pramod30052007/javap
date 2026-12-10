package hospital.model;

import java.util.ArrayList;

/**
 * Represents a hospital ward containing a fixed number of beds.
 */
public class Ward {
    private final String wardNumber;
    private String wardName;
    private String department;
    private final ArrayList<Bed> beds;

    public Ward(String wardNumber, String wardName, String department, int totalCapacity) {
        this.wardNumber = wardNumber;
        this.wardName = wardName;
        this.department = department;
        this.beds = new ArrayList<>();
        for (int i = 1; i <= totalCapacity; i++) {
            String bedCode = wardNumber + "-B" + (i < 10 ? "0" + i : String.valueOf(i));
            this.beds.add(new Bed(bedCode, wardNumber));
        }
    }

    public String getWardNumber() {
        return wardNumber;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public ArrayList<Bed> getBeds() {
        return beds;
    }

    public int getTotalCapacity() {
        return beds.size();
    }

    public int getOccupiedBeds() {
        int count = 0;
        for (Bed bed : beds) {
            if (bed.isOccupied()) {
                count++;
            }
        }
        return count;
    }

    public int getAvailableBedsCount() {
        return getTotalCapacity() - getOccupiedBeds();
    }

    public ArrayList<Bed> getAvailableBeds() {
        ArrayList<Bed> available = new ArrayList<>();
        for (Bed bed : beds) {
            if (!bed.isOccupied()) {
                available.add(bed);
            }
        }
        return available;
    }

    public Bed findBedByNumber(String bedNumber) {
        for (Bed bed : beds) {
            if (bed.getBedNumber().equalsIgnoreCase(bedNumber)) {
                return bed;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return wardNumber + " - " + wardName + " (" + getAvailableBedsCount() + "/" + getTotalCapacity() + " free)";
    }
}
