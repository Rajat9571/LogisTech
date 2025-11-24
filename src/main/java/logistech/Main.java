package logistech;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {

            LogiMaster system = LogiMaster.getInstance();

            system.resetBins();   // Fresh warehouse


            System.out.println("[Startup] Bins from DB:");
            for (StorageBin bin : system.getBinInventory()) {
                System.out.println("  " + bin);
            }




            // 1) Incoming packages via queue
            PackageItem p1 = new PackageItem("PKG-001", 40, "Delhi");
            PackageItem p2 = new PackageItem("PKG-002", 60, "Mumbai");
            PackageItem p3 = new PackageItem("PKG-003", 120, "Bangalore");

            system.enqueuePackage(p1);
            system.enqueuePackage(p2);
            system.enqueuePackage(p3);

            System.out.println("\n[Processing] Assigning packages to bins...");
            while (system.hasPendingPackages()) {
                system.processNextPackage();
            }

            // 2) Truck + backtracking + stack
            Truck truck = new Truck(1, 150);
            List<PackageItem> fragile = Arrays.asList(
                    new PackageItem("FRAG-101", 30, "Chennai"),
                    new PackageItem("FRAG-102", 60, "Pune"),
                    new PackageItem("FRAG-103", 80, "Kolkata")
            );

            CargoLoader planner = new CargoLoader();
            List<PackageItem> selected = planner.planShipment(fragile, truck.getRemainingSpace());

            System.out.println("\n[Planner] Selected fragile packages for truck:");
            if (selected.isEmpty()) {
                System.out.println("  No valid combination fits.");
            } else {
                for (PackageItem pkg : selected) {
                    System.out.println("  " + pkg.getTrackingId() + " size=" + pkg.getSize());
                    system.loadPackageOntoTruck(pkg, truck);
                }
            }

            System.out.println("\n[Truck] Rolling back load up to FRAG-102...");
            system.rollbackLoad("FRAG-102", truck);

            System.out.println("\n[Done] Final truck state: " + truck);

        } catch (SQLException e) {
            System.err.println("[FATAL] DB error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("[FATAL] Error: " + e.getMessage());
        }finally {
            Database.closeConnection();
        }

    }
}
