import java.util.*;

public class ParkingManager {
    private ArrayList<Vehicle> parkedVehicles = new ArrayList<>();
    private ArrayList<Vehicle> recentExits = new ArrayList<>();
    private Queue<Vehicle> waitingQueue = new LinkedList<>();
    private int totalSlots = 10; // Can be configurable

    public ParkingManager() {
    }

    public ParkingManager(int totalSlots) {
        this.totalSlots = totalSlots;
    }

    // Add vehicle
    public boolean addVehicle(Vehicle vehicle) {
        if (parkedVehicles.size() < totalSlots) {
            parkedVehicles.add(vehicle);
            return true;
        } else {
            // Optional: add to queue
            waitingQueue.add(vehicle);
            return false; // Added to queue
        }
    }

    // Remove vehicle by vehicleNumber
    public Vehicle removeVehicle(String vehicleNumber) {
        for (int i = 0; i < parkedVehicles.size(); i++) {
            if (parkedVehicles.get(i).getVehicleNumber().equals(vehicleNumber)) {
                Vehicle v = parkedVehicles.remove(i);
                v.setExitTime(System.currentTimeMillis());
                v.setParkingDuration(v.getExitTime() - v.getArrivalTime());
                recentExits.add(0, v);
                if (recentExits.size() > 5) {
                    recentExits.remove(5);
                }
                return v;
            }
        }
        return null;
    }

    // Search vehicle (Linear Search)
    public Vehicle searchVehicle(String vehicleNumber) {
        for (Vehicle v : parkedVehicles) {
            if (v.getVehicleNumber().equals(vehicleNumber)) {
                return v;
            }
        }
        return null;
    }

    // Sort by arrival time (Selection Sort)
    public void sortByArrivalTime() {
        for (int i = 0; i < parkedVehicles.size() - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < parkedVehicles.size(); j++) {
                if (parkedVehicles.get(j).getArrivalTime() < parkedVehicles.get(minIndex).getArrivalTime()) {
                    minIndex = j;
                }
            }
            Vehicle temp = parkedVehicles.get(minIndex);
            parkedVehicles.set(minIndex, parkedVehicles.get(i));
            parkedVehicles.set(i, temp);
        }
    }

    // Sort by slot number (Selection Sort)
    public void sortBySlotNumber() {
        for (int i = 0; i < parkedVehicles.size() - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < parkedVehicles.size(); j++) {
                if (parkedVehicles.get(j).getSlotNumber() < parkedVehicles.get(minIndex).getSlotNumber()) {
                    minIndex = j;
                }
            }
            Vehicle temp = parkedVehicles.get(minIndex);
            parkedVehicles.set(minIndex, parkedVehicles.get(i));
            parkedVehicles.set(i, temp);
        }
    }

    // Sort by vehicle number (Selection Sort)
    public void sortByVehicleNumber() {
        for (int i = 0; i < parkedVehicles.size() - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < parkedVehicles.size(); j++) {
                String current = parkedVehicles.get(j).getVehicleNumber();
                String min = parkedVehicles.get(minIndex).getVehicleNumber();
                // Try numeric comparison first, fall back to string comparison
                try {
                    int currentNum = Integer.parseInt(current);
                    int minNum = Integer.parseInt(min);
                    if (currentNum < minNum) {
                        minIndex = j;
                    }
                } catch (NumberFormatException e) {
                    // Fall back to string comparison
                    if (current.compareTo(min) < 0) {
                        minIndex = j;
                    }
                }
            }
            Vehicle temp = parkedVehicles.get(minIndex);
            parkedVehicles.set(minIndex, parkedVehicles.get(i));
            parkedVehicles.set(i, temp);
        }
    }

    // Getters
    public ArrayList<Vehicle> getParkedVehicles() {
        return parkedVehicles;
    }

    public ArrayList<Vehicle> getRecentExits() {
        return recentExits;
    }

    public Queue<Vehicle> getWaitingQueue() {
        return waitingQueue;
    }

    public int getTotalSlots() {
        return totalSlots;
    }

    public int getOccupiedSlots() {
        return parkedVehicles.size();
    }

    public int getAvailableSlots() {
        return totalSlots - parkedVehicles.size();
    }

    public int getWaitingCount() {
        return waitingQueue.size();
    }

    // Assign slot number
    public int assignSlot() {
        Set<Integer> occupied = new HashSet<>();
        for (Vehicle v : parkedVehicles) {
            occupied.add(v.getSlotNumber());
        }
        for (int i = 1; i <= totalSlots; i++) {
            if (!occupied.contains(i)) {
                return i;
            }
        }
        return -1; // No slot available
    }

    // Assign specific slot if available
    public int assignSpecificSlot(int slot) {
        if (slot < 1 || slot > totalSlots) {
            return -1; // Invalid slot
        }
        for (Vehicle v : parkedVehicles) {
            if (v.getSlotNumber() == slot) {
                return -1; // Slot occupied
            }
        }
        return slot; // Available
    }
}