import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

record Expense(BigDecimal amount, String category, LocalDate date) {}

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        List<Expense> expenses = new ArrayList<>();

        while (true) {
            System.out.print("\n1) Add  2) List  3) Exit: ");
            String choice = in.nextLine().trim();

            if (choice.equals("1")) {
                try {
                    System.out.print("Amount: ");
                    BigDecimal amount = new BigDecimal(in.nextLine().trim());
                    System.out.print("Category: ");
                    String category = in.nextLine().trim();
                    System.out.print("Date (YYYY-MM-DD): ");
                    LocalDate date = LocalDate.parse(in.nextLine().trim());
                    expenses.add(new Expense(amount, category, date));
                    System.out.println("Added.");
                } catch (RuntimeException e) {
                    System.out.println("Invalid input, try again.");
                }
            } else if (choice.equals("2")) {
                expenses.forEach(x -> System.out.println(
                        x.date() + " | " + x.category() + " | " + x.amount()));
            } else if (choice.equals("3")) {
                break;
            }
        }
    }
}
