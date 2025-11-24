package logistech;

public class PackageItem {
    private final String tracking_Id;
    private final int size;
    private final String destination;

    public PackageItem(String tracking_Id, int size, String destination) {
        this.tracking_Id = tracking_Id;
        this.size = size;
        this.destination = destination;
    }

    public String getTrackingId() {
        return tracking_Id;
    }

    public int getSize() {
        return size;
    }

    public String getDestination() {
        return destination;
    }

    @Override
    public String toString() {
        return "PackageItem{" +
                "tracking_Id='" + tracking_Id + '\'' +
                ", size=" + size +
                ", destination='" + destination + '\'' +
                '}';
    }
}
