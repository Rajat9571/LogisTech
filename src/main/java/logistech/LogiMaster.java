package logistech;

import java.sql.*;
import java.util.*;

public class LogiMaster {

    private static LogiMaster instance;

    public static synchronized LogiMaster getInstance() throws SQLException {
        if (instance == null) {
            instance = new LogiMaster();
        }
        return instance;
    }

    private final Connection db_Connection;
    private final List<StorageBin> bin_Inventory;    // sorted by capacity
    private final Queue<PackageItem> conveyor_Queue; // FIFO
    private final Deque<PackageItem> loading_Stack;  // LIFO


    private LogiMaster() throws SQLException {
        this.db_Connection = Database.getConnection();
        this.db_Connection.setAutoCommit(false);

        this.bin_Inventory = new ArrayList<>();
        this.conveyor_Queue = new LinkedList<>();
        this.loading_Stack = new ArrayDeque<>();

        loadBinsFromDatabase();
    }

    //  Load bins from DB
    private void loadBinsFromDatabase() throws SQLException {
        String sql = "SELECT bin_id, capacity, used_space, location_code FROM bins";
        try (Statement stmt = db_Connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            bin_Inventory.clear();
            while (rs.next()) {
                int id = rs.getInt("bin_id");
                int cap = rs.getInt("capacity");
                int used = rs.getInt("used_space");
                String loc = rs.getString("location_code");

                StorageBin bin = new StorageBin(id, cap, used, loc);
                bin_Inventory.add(bin);
            }
            Collections.sort(bin_Inventory); // sort
        }
    }

    public List<StorageBin> getBinInventory() {
        return Collections.unmodifiableList(bin_Inventory);
    }

    //  Queue operations
    public void enqueuePackage(PackageItem pkg) {
        conveyor_Queue.offer(pkg);
        System.out.println("[Conveyor] Enqueued: " + pkg);
    }

    public boolean hasPendingPackages() {
        return !conveyor_Queue.isEmpty();
    }

    // Binary Search Best-Fit
    private StorageBin findBestFitBin(int packageSize) {
        int left = 0;
        int right = bin_Inventory.size() - 1;
        StorageBin result = null;

        while (left <= right) {
            int mid = (left + right) / 2;
            StorageBin bin = bin_Inventory.get(mid);

            if (bin.getRemainingSpace() >= packageSize) {
                result = bin;
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }
        return result;
    }


    public void processNextPackage() {
        if (conveyor_Queue.isEmpty()) {
            System.out.println("[Process] No packages to process.");
            return;
        }

        PackageItem pkg = conveyor_Queue.poll();
        System.out.println("[Process] Handling: " + pkg.getTrackingId());

        try {
            StorageBin bin = findBestFitBin(pkg.getSize());
            if (bin == null) {
                System.out.println("[Process] No suitable bin for " + pkg.getTrackingId());
                return;
            }

            bin.occupy_Space(pkg.getSize());

            try (PreparedStatement updateBin = db_Connection.prepareStatement(
                    "UPDATE bins SET used_space = ? WHERE bin_id = ?"
            );
                 PreparedStatement insertLog = db_Connection.prepareStatement(
                         "INSERT INTO shipment_logs (tracking_id, bin_id, status) VALUES (?, ?, ?)"
                 )) {

                updateBin.setInt(1, bin.getUsedSpace());
                updateBin.setInt(2, bin.getBinId());
                updateBin.executeUpdate();

                insertLog.setString(1, pkg.getTrackingId());
                insertLog.setInt(2, bin.getBinId());
                insertLog.setString(3, "BIN_ASSIGNED");
                insertLog.executeUpdate();

                db_Connection.commit();
            }

            System.out.println("[Process] Assigned " + pkg.getTrackingId() +
                    " to Bin " + bin.getBinId() +
                    " (" + bin.getLocationCode() + "), remaining=" + bin.getRemainingSpace());

        } catch (Exception e) {
            try {
                db_Connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("[ERROR] processNextPackage: " + e.getMessage());
        }
    }

    public void loadPackageOntoTruck(PackageItem pkg, Truck truck) {
        System.out.println("[TruckLoad] Trying to load " + pkg.getTrackingId() +
                " onto truck " + truck.getTruckId());

        try {
            if (truck.getRemainingSpace() < pkg.getSize()) {
                System.out.println("[TruckLoad] Not enough truck space.");
                return;
            }


            truck.occupy_Space(pkg.getSize());
            loading_Stack.push(pkg); // LIFO stack

            try (PreparedStatement insertLog = db_Connection.prepareStatement(
                    "INSERT INTO shipment_logs (tracking_id, truck_id, status) VALUES (?, ?, ?)"
            )) {
                insertLog.setString(1, pkg.getTrackingId());
                insertLog.setInt(2, truck.getTruckId());
                insertLog.setString(3, "TRUCK_LOADED");
                insertLog.executeUpdate();
                db_Connection.commit();
            }

            System.out.println("[TruckLoad] Loaded " + pkg.getTrackingId() +
                    ", truck remaining=" + truck.getRemainingSpace());

        } catch (Exception e) {
            try {
                db_Connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("[ERROR] loadPackageOntoTruck: " + e.getMessage());
        }
    }

    // Rollback Load (LIFO)
    public void rollbackLoad(String untilTrackingId, Truck truck) {
        System.out.println("[Rollback] Rolling back until " + untilTrackingId);

        try {
            while (!loading_Stack.isEmpty()) {
                PackageItem top = loading_Stack.pop();

                // free truck space
                truck.free_Space(top.getSize());

                // log rollback
                try (PreparedStatement insertLog = db_Connection.prepareStatement(
                        "INSERT INTO shipment_logs (tracking_id, truck_id, status) VALUES (?, ?, ?)"
                )) {
                    insertLog.setString(1, top.getTrackingId());
                    insertLog.setInt(2, truck.getTruckId());
                    insertLog.setString(3, "ROLLBACK");
                    insertLog.executeUpdate();
                }

                System.out.println("[Rollback] Unloaded " + top.getTrackingId());

                if (top.getTrackingId().equals(untilTrackingId)) {
                    break;
                }
            }
            db_Connection.commit();
            System.out.println("[Rollback] Done. Truck remaining=" + truck.getRemainingSpace());

        } catch (Exception e) {
            try {
                db_Connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("[ERROR] rollbackLoad: " + e.getMessage());
        }
    }


    public void resetBins() {
        try (Statement stmt = db_Connection.createStatement()) {
            stmt.executeUpdate("UPDATE bins SET used_space = 0");
            db_Connection.commit();
            loadBinsFromDatabase();
            System.out.println("✅ Bins reset to empty state");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}
