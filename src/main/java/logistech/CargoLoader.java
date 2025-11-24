package logistech;

import java.util.ArrayList;
import java.util.List;

public class CargoLoader {

    // Backtracking: find subset of packages that fits into remainingSpace
    public List<PackageItem> planShipment(List<PackageItem> candidates, int remainingSpace) {
        List<PackageItem> chosen = new ArrayList<>();
        boolean possible = backtrack(candidates, 0, remainingSpace, chosen);
        if (possible) {
            return chosen;
        }
        return new ArrayList<>();
    }

    private boolean backtrack(List<PackageItem> pkgs, int index, int remainingSpace, List<PackageItem> chosen) {
        if (remainingSpace == 0) {
            return true;
        }
        if (remainingSpace < 0 || index >= pkgs.size()) {
            return false;
        }

        // Option 1: include current package
        PackageItem current = pkgs.get(index);
        chosen.add(current);
        if (backtrack(pkgs, index + 1, remainingSpace - current.getSize(), chosen)) {
            return true;
        }
        // backtrack
        chosen.remove(chosen.size() - 1);

        // Option 2: skip current package
        return backtrack(pkgs, index + 1, remainingSpace, chosen);
    }
}
