import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Path FILE = Path.of("expenses.csv");

    record Expense(BigDecimal amount, String category, LocalDate date) {
        String toCsv() {
            return date + "," + amount.toPlainString() + "," + category;
        }

        static Expense fromCsv(String line) {
            // Limit of 3 keeps any commas inside the category
            String[] parts = line.split(",", 3);
            return new Expense(new BigDecimal(parts[1]), parts[2], LocalDate.parse(parts[0]));
        }
    }

    public static void main(String[] args) throws IOException {
        List<Expense> expenses = load();
        Scanner in = new Scanner(System.in);

        while (true) {
            System.out.print("\n1) Add  2) List  3) Delete  4) Monthly total  5) Exit: ");
            if (!in.hasNextLine()) return;

            switch (in.nextLine().trim()) {
                case "1" -> add(in, expenses);
                case "2" -> list(expenses);
                case "3" -> delete(in, expenses);
                case "4" -> monthlyTotal(expenses);
                case "5" -> { return; }
                default -> System.out.println("Please enter 1, 2, 3, 4 or 5.");
            }
        }
    }

    private static void add(Scanner in, List<Expense> expenses) throws IOException {
        try {
            System.out.print("Amount: ");
            BigDecimal amount = new BigDecimal(in.nextLine().trim());
            System.out.print("Category: ");
            String category = in.nextLine().trim();
            if (category.isEmpty() || amount.signum() <= 0) {
                System.out.println("Enter a category and an amount above zero.");
                return;
            }
            Expense expense = new Expense(amount, category, LocalDate.now());
            Files.writeString(FILE, expense.toCsv() + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            expenses.add(expense);
            System.out.println("Saved.");
        } catch (NumberFormatException e) {
            System.out.println("That is not a valid amount.");
        }
    }

    private static void list(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            System.out.println("No expenses yet.");
        }
        for (int i = 0; i < expenses.size(); i++) {
            Expense e = expenses.get(i);
            System.out.println((i + 1) + ". " + e.date() + "  " + e.amount().toPlainString() + "  " + e.category());
        }
    }

    private static void delete(Scanner in, List<Expense> expenses) throws IOException {
        list(expenses);
        if (expenses.isEmpty()) return;

        System.out.print("Number to delete: ");
        try {
            int number = Integer.parseInt(in.nextLine().trim());
            if (number < 1 || number > expenses.size()) {
                System.out.println("There is no expense with that number.");
                return;
            }
            // Java lists count from 0, the screen counts from 1
            expenses.remove(number - 1);
            List<String> lines = new ArrayList<>();
            for (Expense e : expenses) {
                lines.add(e.toCsv());
            }
            Files.write(FILE, lines);
            System.out.println("Deleted.");
        } catch (NumberFormatException e) {
            System.out.println("That is not a valid number.");
        }
    }

    private static void monthlyTotal(List<Expense> expenses) {
        YearMonth thisMonth = YearMonth.now();
        BigDecimal total = BigDecimal.ZERO;
        for (Expense e : expenses) {
            if (YearMonth.from(e.date()).equals(thisMonth)) {
                total = total.add(e.amount());
            }
        }
        System.out.println("Total for " + thisMonth + ": " + total.toPlainString());
    }

    private static List<Expense> load() throws IOException {
        List<Expense> expenses = new ArrayList<>();
        if (Files.exists(FILE)) {
            for (String line : Files.readAllLines(FILE)) {
                if (line.isBlank()) continue;
                try {
                    expenses.add(Expense.fromCsv(line));
                } catch (RuntimeException e) {
                    System.out.println("Cannot read this line in " + FILE + ": " + line);
                    System.exit(1);
                }
            }
        }
        return expenses;
    }
}
