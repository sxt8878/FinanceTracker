import java.util.List;
import java.util.Scanner;

/**
 * Main - Entry point for the Personal Finance & Budget Tracker.
 * Runs an interactive menu so the user can manage accounts,
 * log transactions, and view reports.
 *
 * All bad inputs are caught gracefully using our custom exceptions
 * so the program never crashes.
 */
public class Main {

    private static FinanceManager manager = new FinanceManager();
    private static Scanner scanner = new Scanner(System.in);
    private static int nextId = 1; // auto-generates unique account IDs

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║  Personal Finance & Budget Tracker   ║");
        System.out.println("║        Max, Tayo, Sahil              ║");
        System.out.println("╚══════════════════════════════════════╝\n");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            System.out.println();

            switch (choice) {
                case 1:  addSavingAccount();     break;
                case 2:  addExpenseAccount();    break;
                case 3:  depositIncome();        break;
                case 4:  logExpense();           break;
                case 5:  applyInterest();        break;
                case 6:  viewSummary();          break;
                case 7:  viewDetailedReports();  break;
                case 8:  checkAlerts();          break;
                case 9:  resetMonth();           break;
                case 10: runDemo();              break;
                case 0:
                    System.out.println("Goodbye! Stay on budget!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Enter 0-10.\n");
            }
        }
        scanner.close();
    }

    // ─────────────────────────────────────────────
    //  MENU HANDLERS
    // ─────────────────────────────────────────────

    private static void addSavingAccount() {
        System.out.print("Account name: ");
        String name = scanner.nextLine().trim();
        double balance = readDouble("Starting balance ($): ");
        double rate    = readDouble("Monthly interest rate (ex: 0.03 for 3%): ");
        String id = "SAV-" + String.format("%03d", nextId++);
        SavingAccount sa = new SavingAccount(id, name, balance, rate);
        manager.addAccount(sa);
        System.out.println();
    }

    private static void addExpenseAccount() {
        System.out.print("Category name (ex: Food, Rent): ");
        String name  = scanner.nextLine().trim();
        double limit = readDouble("Monthly budget limit ($): ");
        String id = "EXP-" + String.format("%03d", nextId++);
        ExpenseAccount ea = new ExpenseAccount(id, name, limit);
        manager.addAccount(ea);
        System.out.println();
    }

    private static void depositIncome() {
        System.out.print("Savings account name: ");
        String name   = scanner.nextLine().trim();
        double amount = readDouble("Amount to deposit ($): ");
        manager.depositIncome(name, amount);
        System.out.println();
    }

    private static void logExpense() {
        System.out.print("Expense category name: ");
        String name   = scanner.nextLine().trim();
        double amount = readDouble("Amount spent ($): ");
        manager.logExpense(name, amount);
        System.out.println();
    }

    private static void applyInterest() {
        manager.applyInterestToAll();
        System.out.println();
    }

    private static void viewSummary() {
        System.out.println(manager.viewSummary());
    }

    private static void viewDetailedReports() {
        manager.generateDetailedReports();
    }

    private static void checkAlerts() {
        List<String> alerts = manager.checkLowBudgetAlerts();
        if (alerts.isEmpty()) {
            System.out.println("All budgets are healthy — no alerts.\n");
        } else {
            System.out.println("--- Budget Alerts ---");
            for (String alert : alerts) {
                System.out.println(alert);
            }
            System.out.println();
        }
    }

    private static void resetMonth() {
        manager.resetMonth();
        System.out.println();
    }

    // ─────────────────────────────────────────────
    //  DEMO - runs a full preset scenario
    //  Shows all OOP concepts and both exceptions
    // ─────────────────────────────────────────────

    private static void runDemo() {
        System.out.println("═══════════════ DEMO ═══════════════");

        // create accounts
        SavingAccount main      = new SavingAccount("SAV-001", "Main Savings", 1000.00, 0.03);
        SavingAccount emergency = new SavingAccount("SAV-002", "Emergency Fund", 500.00, 0.01);
        ExpenseAccount food     = new ExpenseAccount("EXP-001", "Food", 400.00);
        ExpenseAccount rent     = new ExpenseAccount("EXP-002", "Rent", 1200.00);
        ExpenseAccount fun      = new ExpenseAccount("EXP-003", "Entertainment", 150.00);

        manager.addAccount(main);
        manager.addAccount(emergency);
        manager.addAccount(food);
        manager.addAccount(rent);
        manager.addAccount(fun);

        // deposit income
        manager.depositIncome("Main Savings", 2500.00);
        manager.depositIncome("Emergency Fund", 200.00);

        // log normal expenses
        manager.logExpense("Food", 90.00);
        manager.logExpense("Food", 120.00);
        manager.logExpense("Rent", 1200.00);
        manager.logExpense("Entertainment", 130.00);

        // apply interest to all savings
        manager.applyInterestToAll();

        // view summary
        System.out.println(manager.viewSummary());

        // check alerts (Entertainment at 130/150 = 87%, should trigger warning)
        System.out.println("--- Checking budget alerts ---");
        List<String> alerts = manager.checkLowBudgetAlerts();
        for (String alert : alerts) System.out.println(alert);
        System.out.println();

        // ── Trigger OverBudgetException ──────────────────────────────
        System.out.println("--- Testing OverBudgetException ---");
        manager.logExpense("Entertainment", 50.00); // 130+50=180 > 150 limit
        System.out.println();

        // ── Trigger InsufficientFundsException ───────────────────────
        System.out.println("--- Testing InsufficientFundsException ---");
        try {
            main.withdraw(9999.00); // way more than the balance
        } catch (InsufficientFundsException e) {
            System.out.println("Caught InsufficientFundsException: " + e.getMessage());
        }
        System.out.println();

        // detailed reports
        manager.generateDetailedReports();

        System.out.println("═══════════════ END DEMO ═══════════════\n");
    }

    // ─────────────────────────────────────────────
    //  UTILITY HELPERS
    // ─────────────────────────────────────────────

    private static void printMenu() {
        System.out.println("──────────── MENU ────────────");
        System.out.println(" 1.  Add Savings Account");
        System.out.println(" 2.  Add Expense Account");
        System.out.println(" 3.  Deposit Income");
        System.out.println(" 4.  Log Expense");
        System.out.println(" 5.  Apply Monthly Interest");
        System.out.println(" 6.  View Monthly Summary");
        System.out.println(" 7.  View Detailed Reports");
        System.out.println(" 8.  Check Budget Alerts");
        System.out.println(" 9.  Reset Month");
        System.out.println(" 10. Run Full Demo");
        System.out.println(" 0.  Exit");
        System.out.println("──────────────────────────────");
    }

    /** Reads an integer, reprompts if input is not a number. */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    /**
     * Reads a double, reprompts if input is not a number.
     * NumberFormatException from Java is caught here and turned into
     * a friendly message — this covers our numeric validation requirement.
     */
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("\"" + input + "\" is not a valid number. Try again.");
            }
        }
    }
}
