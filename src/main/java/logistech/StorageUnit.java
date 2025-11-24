package logistech;

public abstract class StorageUnit {
    protected int capacity;
    protected int usedSpace;

    public StorageUnit(int capacity, int usedSpace) {
        this.capacity = capacity;
        this.usedSpace = usedSpace;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getUsedSpace() {
        return usedSpace;
    }

    public int getRemainingSpace() {
        return capacity - usedSpace;
    }

    public void occupy_Space(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amount > getRemainingSpace()) {
            throw new IllegalStateException("Not enough space");
        }
        usedSpace += amount;
    }

    public void free_Space(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amount > usedSpace) {
            throw new IllegalStateException("Cannot free more than used");
        }
        usedSpace -= amount;
    }
}
