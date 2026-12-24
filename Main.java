import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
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
            System.out.print("\n1) Add  2) List  3) Exit: ");
            if (!in.hasNextLine()) return;

            switch (in.nextLine().trim()) {
                case "1" -> add(in, expenses);
                case "2" -> list(expenses);
                case "3" -> { return; }
                default -> System.out.println("Please enter 1, 2 or 3.");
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
        for (Expense e : expenses) {
            System.out.println(e.date() + "  " + e.amount().toPlainString() + "  " + e.category());
        }
    }

    private static List<Expense> load() throws IOException {
        List<Expense> expenses = new ArrayList<>();
        if (Files.exists(FILE)) {
            for (String line : Files.readAllLines(FILE)) {
                if (!line.isBlank()) expenses.add(Expense.fromCsv(line));
            }
        }
        return expenses;
    }
}
