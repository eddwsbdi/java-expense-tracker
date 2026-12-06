// Expense Tracker in Java (data is saved to expenses.csv)

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ExpenseTracker {

    record Expense(int id, LocalDate date, String category, String description, double amount) {

        String toCsv() {
            return id + "," + date + "," + category + "," + description + "," + amount;
        }

        static Expense fromCsv(String line) {
            String[] p = line.split(",", 5);
            return new Expense(
                    Integer.parseInt(p[0]),
                    LocalDate.parse(p[1]),
                    p[2],
                    p[3],
                    Double.parseDouble(p[4]));
        }
    }

    static class ExpenseManager {
        private final List<Expense> expenses = new ArrayList<>();
        private final Path file;
        private int nextId = 1;

        ExpenseManager(Path file) {
            this.file = file;
            load();
        }

        private void load() {
            if (!Files.exists(file)) {
                return;
            }
            try {
                for (String line : Files.readAllLines(file)) {
                    if (line.isBlank()) continue;
                    Expense e = Expense.fromCsv(line);
                    expenses.add(e);
                    nextId = Math.max(nextId, e.id() + 1);
                }
            } catch (IOException | RuntimeException ex) {
                System.out.println("Warning: could not read saved data (" + ex.getMessage() + ")");
            }
        }

        private void save() {
            List<String> lines = expenses.stream().map(Expense::toCsv).collect(Collectors.toList());
            try {
                Files.write(file, lines);
            } catch (IOException ex) {
                System.out.println("Error: could not save data (" + ex.getMessage() + ")");
            }
        }

        Expense add(LocalDate date, String category, String description, double amount) {
            // Commas would break the CSV format, so replace them
            Expense e = new Expense(nextId++, date,
                    category.replace(",", " "), description.replace(",", " "), amount);
            expenses.add(e);
            save();
            return e;
        }

        boolean remove(int id) {
            boolean removed = expenses.removeIf(e -> e.id() == id);
            if (removed) save();
            return removed;
        }

        List<Expense> all() {
            return expenses.stream()
                    .sorted((a, b) -> a.date().compareTo(b.date()))
                    .collect(Collectors.toList());
        }

        Map<String, Double> totalsByCategory() {
            return expenses.stream().collect(Collectors.groupingBy(
                    Expense::category, TreeMap::new, Collectors.summingDouble(Expense::amount)));
        }

        double totalForMonth(YearMonth month) {
            return expenses.stream()
                    .filter(e -> YearMonth.from(e.date()).equals(month))
                    .mapToDouble(Expense::amount)
                    .sum();
        }
    }

    private static final Scanner in = new Scanner(System.in);

    private static String ask(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private static double askAmount() {
        while (true) {
            try {
                double value = Double.parseDouble(ask("Amount: "));
                if (value > 0) return value;
                System.out.println("Amount must be greater than zero.");
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static LocalDate askDate() {
        while (true) {
            String text = ask("Date (YYYY-MM-DD, Enter = today): ");
            if (text.isEmpty()) return LocalDate.now();
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date format.");
            }
        }
    }

    private static void printExpenses(List<Expense> list) {
        if (list.isEmpty()) {
            System.out.println("No expenses yet.");
            return;
        }
        System.out.printf("%n%-4s %-12s %-14s %-24s %10s%n",
                "ID", "Date", "Category", "Description", "Amount");
        System.out.println("-".repeat(68));
        for (Expense e : list) {
            System.out.printf(Locale.US, "%-4d %-12s %-14s %-24s %10.2f%n",
                    e.id(), e.date(), e.category(), e.description(), e.amount());
        }
    }

    public static void main(String[] args) {
        ExpenseManager manager = new ExpenseManager(Path.of("expenses.csv"));

        while (true) {
            System.out.println("\n=== Expense Tracker ===");
            System.out.println("1. Add expense");
            System.out.println("2. List expenses");
            System.out.println("3. Delete expense");
            System.out.println("4. Totals by category");
            System.out.println("5. Monthly total");
            System.out.println("6. Quit");

            switch (ask("Choose: ")) {
                case "1" -> {
                    LocalDate date = askDate();
                    String category = ask("Category (e.g. Food, Transport): ");
                    String description = ask("Description: ");
                    double amount = askAmount();
                    if (category.isEmpty()) category = "Other";
                    Expense e = manager.add(date, category, description, amount);
                    System.out.println("Added expense #" + e.id());
                }
                case "2" -> printExpenses(manager.all());
                case "3" -> {
                    try {
                        int id = Integer.parseInt(ask("Expense ID to delete: "));
                        System.out.println(manager.remove(id) ? "Expense deleted." : "Expense not found.");
                    } catch (NumberFormatException ex) {
                        System.out.println("Invalid ID.");
                    }
                }
                case "4" -> {
                    Map<String, Double> totals = manager.totalsByCategory();
                    if (totals.isEmpty()) {
                        System.out.println("No expenses yet.");
                    } else {
                        totals.forEach((cat, sum) ->
                                System.out.printf(Locale.US, "%-14s %10.2f%n", cat, sum));
                    }
                }
                case "5" -> {
                    try {
                        YearMonth month = YearMonth.parse(ask("Month (YYYY-MM): "));
                        System.out.printf(Locale.US, "Total for %s: %.2f%n",
                                month, manager.totalForMonth(month));
                    } catch (DateTimeParseException ex) {
                        System.out.println("Invalid month format.");
                    }
                }
                case "6" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
