package logistech;

public class StorageBin extends StorageUnit implements Comparable<StorageBin> {

    private final int bin_Id;
    private final String location_Code;

    public StorageBin(int bin_Id, int capacity, int usedSpace, String location_Code) {
        super(capacity, usedSpace);
        this.bin_Id = bin_Id;
        this.location_Code = location_Code;
    }

    public int getBinId() {
        return bin_Id;
    }

    public String getLocationCode() {
        return location_Code;
    }

    @Override
    public int compareTo(StorageBin other) {
        // sort by capacity (needed for binary search)
        return Integer.compare(this.capacity, other.capacity);
    }

    @Override
    public String toString() {
        return "StorageBin{" +
                "bin_Id=" + bin_Id +
                ", capacity=" + capacity +
                ", usedSpace=" + usedSpace +
                ", location_Code='" + location_Code + '\'' +
                '}';
    }
}
