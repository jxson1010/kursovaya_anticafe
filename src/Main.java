import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

class Table {
    private final int number;
    private boolean occupied;
    private LocalDateTime startTime;
    private long totalMinutes;
    private double totalRevenue;
    private int usageCount;

    public Table(int number) {
        this.number = number;
        this.occupied = false;
        this.totalMinutes = 0;
        this.totalRevenue = 0.0;
        this.usageCount = 0;
    }

    public int getNumber() {
        return number;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void occupy(LocalDateTime now) {
        if (occupied) {
            throw new IllegalStateException("Table is already occupied.");
        }
        occupied = true;
        startTime = now;
    }

    public double free(LocalDateTime now, double pricePerMinute) {
        if (!occupied) {
            throw new IllegalStateException("Table is not occupied.");
        }
        long minutes = Duration.between(startTime, now).toMinutes();
        if (minutes < 0) {
            throw new IllegalArgumentException("End time cannot be before start time.");
        }
        double revenue = minutes * pricePerMinute;
        totalMinutes += minutes;
        totalRevenue += revenue;
        usageCount++;
        occupied = false;
        startTime = null;
        return revenue;
    }

    public long getCurrentMinutes(LocalDateTime now) {
        if (!occupied) {
            return 0;
        }
        return Duration.between(startTime, now).toMinutes();
    }

    public double getCurrentToPay(LocalDateTime now, double pricePerMinute) {
        return getCurrentMinutes(now) * pricePerMinute;
    }

    public long getTotalMinutes() {
        return totalMinutes;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public int getUsageCount() {
        return usageCount;
    }
}

class Cafe {
    private static final int NUM_TABLES = 10;
    private final List<Table> tables;
    private double pricePerMinute;
    private double totalEarned;

    public Cafe(double pricePerMinute) {
        this.tables = new ArrayList<>();
        for (int i = 1; i <= NUM_TABLES; i++) {
            tables.add(new Table(i));
        }
        this.pricePerMinute = pricePerMinute;
        this.totalEarned = 0.0;
    }

    public void setPricePerMinute(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price per minute must be positive.");
        }
        this.pricePerMinute = price;
    }

    public double getPricePerMinute() {
        return pricePerMinute;
    }

    public void occupyTable(int tableNumber, LocalDateTime now) {
        Table table = getTableByNumber(tableNumber);
        table.occupy(now);
    }

    public void freeTable(int tableNumber, LocalDateTime now) {
        Table table = getTableByNumber(tableNumber);
        double revenue = table.free(now, pricePerMinute);
        totalEarned += revenue;
    }

    public String getCurrentStatistics(LocalDateTime now) {
        StringBuilder sb = new StringBuilder();
        double totalToPay = 0.0;
        sb.append("Current Statistics:\n");
        for (Table table : tables) {
            sb.append("Table ").append(table.getNumber()).append(": ");
            if (table.isOccupied()) {
                long minutes = table.getCurrentMinutes(now);
                double toPay = table.getCurrentToPay(now, pricePerMinute);
                sb.append("Occupied, ").append(minutes).append(" minutes, To pay: ").append(toPay).append("\n");
                totalToPay += toPay;
            } else {
                sb.append("Free\n");
            }
        }
        sb.append("Total to pay if all leave now: ").append(totalToPay).append("\n");
        return sb.toString();
    }

    public String getArchiveStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("Archive Statistics:\n");
        sb.append("Total earned: ").append(totalEarned).append("\n");

        long overallTotalMinutes = 0;
        int overallUsageCount = 0;
        Table mostUsedTable = null;
        int maxUsage = -1;
        Table mostRevenueTable = null;
        double maxRevenue = -1.0;

        for (Table table : tables) {
            overallTotalMinutes += table.getTotalMinutes();
            overallUsageCount += table.getUsageCount();
            if (table.getUsageCount() > maxUsage) {
                maxUsage = table.getUsageCount();
                mostUsedTable = table;
            }
            if (table.getTotalRevenue() > maxRevenue) {
                maxRevenue = table.getTotalRevenue();
                mostRevenueTable = table;
            }
        }

        double averageTime = (overallUsageCount > 0) ? (double) overallTotalMinutes / overallUsageCount : 0.0;
        sb.append("Average occupation time per table (minutes): ").append(averageTime).append("\n");

        if (mostUsedTable != null) {
            sb.append("Most frequently chosen table: ").append(mostUsedTable.getNumber()).append(" (").append(maxUsage).append(" times)\n");
        } else {
            sb.append("No tables used yet.\n");
        }

        if (mostRevenueTable != null) {
            sb.append("Table with most revenue: ").append(mostRevenueTable.getNumber()).append(" (").append(maxRevenue).append(")\n");
        } else {
            sb.append("No revenue yet.\n");
        }

        return sb.toString();
    }

    private Table getTableByNumber(int number) {
        if (number < 1 || number > NUM_TABLES) {
            throw new IllegalArgumentException("Invalid table number.");
        }
        return tables.get(number - 1);
    }
}

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        double pricePerMinute = readPricePerMinute();
        Cafe cafe = new Cafe(pricePerMinute);

        while (true) {
            displayMenu();
            int choice = readIntInput("Enter choice: ");
            try {
                switch (choice) {
                    case 1:
                        int tableToOccupy = readTableNumber();
                        cafe.occupyTable(tableToOccupy, LocalDateTime.now());
                        System.out.println("Table " + tableToOccupy + " occupied.");
                        break;
                    case 2:
                        int tableToFree = readTableNumber();
                        cafe.freeTable(tableToFree, LocalDateTime.now());
                        System.out.println("Table " + tableToFree + " freed.");
                        break;
                    case 3:
                        System.out.println(cafe.getCurrentStatistics(LocalDateTime.now()));
                        break;
                    case 4:
                        System.out.println(cafe.getArchiveStatistics());
                        break;
                    case 5:
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void displayMenu() {
        System.out.println("Menu:");
        System.out.println("1. Occupy table");
        System.out.println("2. Free table");
        System.out.println("3. Current statistics");
        System.out.println("4. Archive statistics");
        System.out.println("5. Exit");
    }

    private static double readPricePerMinute() {
        while (true) {
            try {
                System.out.print("Enter price per minute: ");
                double price = scanner.nextDouble();
                if (price > 0) {
                    return price;
                }
                System.out.println("Price must be positive.");
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Enter a number.");
                scanner.next(); // Clear invalid input
            }
        }
    }

    private static int readTableNumber() {
        while (true) {
            try {
                System.out.print("Enter table number (1-10): ");
                int num = scanner.nextInt();
                if (num >= 1 && num <= 10) {
                    return num;
                }
                System.out.println("Table number must be between 1 and 10.");
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Enter an integer.");
                scanner.next(); // Clear invalid input
            }
        }
    }

    private static int readIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Enter an integer.");
                scanner.next(); // Clear invalid input
            }
        }
    }
}
