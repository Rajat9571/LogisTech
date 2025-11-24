package logistech;

public class Truck extends StorageUnit {

    private final int truckId;

    public Truck(int truckId, int capacity) {
        super(capacity, 0);
        this.truckId = truckId;
    }

    public int getTruckId() {
        return truckId;
    }

    @Override
    public String toString() {
        return "Truck{" +
                "truckId=" + truckId +
                ", capacity=" + capacity +
                ", usedSpace=" + usedSpace +
                '}';
    }
}
