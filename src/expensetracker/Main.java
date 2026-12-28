package expensetracker;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final ExpenseRepository repo = new ExpenseRepository("expenses.csv");

    public static void main(String[] args) {
        System.out.println("=== Expense Tracker CLI ===");
        System.out.println("Type 'help' for commands.");

        while (true) {
            System.out.print("\n> ");
            if (!sc.hasNextLine()) break;

            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+", 2);
            String cmd = parts[0].toLowerCase();
            String rest = parts.length > 1 ? parts[1] : "";

            switch (cmd) {
                case "add":    handleAdd(rest);    break;
                case "delete": handleDelete(rest); break;
                case "list":   handleList();       break;
                case "report": handleReport(rest); break;
                case "help":   printHelp();        break;
                case "exit":
                case "quit":
                    System.out.println("Bye!");
                    return;
                default:
                    System.out.println("Unknown command. Try 'help'.");
            }
        }
    }

    private static void handleAdd(String rest) {
        try {
            if (rest.isEmpty()) {
                System.out.print("Date (yyyy-MM-dd, blank for today): ");
                String d = sc.nextLine().trim();
                LocalDate date = d.isEmpty() ? LocalDate.now() : LocalDate.parse(d);

                System.out.print("Category: ");
                String cat = sc.nextLine().trim();

                System.out.print("Description: ");
                String desc = sc.nextLine().trim();

                System.out.print("Amount: ");
                double amt = Double.parseDouble(sc.nextLine().trim());

                Expense e = new Expense(repo.nextId(), date, cat, desc, amt);
                repo.add(e);
                System.out.println("Added: " + e);
            } else {
                List<String> t = tokenize(rest);
                if (t.size() < 4) {
                    System.out.println("Usage: add <yyyy-MM-dd|today> <cat> <description> <amount>");
                    return;
                }

                LocalDate date = t.get(0).equalsIgnoreCase("today")
                        ? LocalDate.now() : LocalDate.parse(t.get(0));
                Expense e = new Expense(repo.nextId(), date, t.get(1), t.get(2),
                        Double.parseDouble(t.get(3)));
                repo.add(e);
                System.out.println("Added: " + e);
            }
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private static List<String> tokenize(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQ = false;

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inQ) {
                if (c == '"') inQ = false;
                else cur.append(c);
            } else {
                if (c == '"') inQ = true;
                else if (Character.isWhitespace(c)) {
                    if (cur.length() > 0) {
                        out.add(cur.toString());
                        cur.setLength(0);
                    }
                } else {
                    cur.append(c);
                }
            }
        }

        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    private static void handleDelete(String rest) {
        try {
            int id = Integer.parseInt(rest.trim());
            System.out.println(repo.delete(id)
                    ? "Deleted id " + id
                    : "No expense with id " + id);
        } catch (NumberFormatException e) {
            System.out.println("Usage: delete <id>");
        }
    }

    private static void handleList() {
        List<Expense> all = repo.findAll();
        if (all.isEmpty()) {
            System.out.println("(no expenses)");
            return;
        }

        System.out.printf("%-4s %-12s %-14s %-24s %10s%n",
                "ID", "DATE", "CATEGORY", "DESCRIPTION", "AMOUNT");
        System.out.println("-".repeat(70));

        for (Expense e : all) {
            System.out.printf("%-4d %-12s %-14s %-24s %10.2f%n",
                    e.getId(), e.getDate(), e.getCategory(),
                    e.getDescription(), e.getAmount());
        }
    }

    private static void handleReport(String rest) {
        List<Expense> list = repo.findAll();
        if (!rest.isEmpty()) {
            try {
                YearMonth ym = YearMonth.parse(rest.trim());
                list = list.stream()
                        .filter(e -> YearMonth.from(e.getDate()).equals(ym))
                        .collect(Collectors.toList());
                System.out.println("Report for " + ym);
            } catch (Exception e) {
                System.out.println("Usage: report [yyyy-MM]");
                return;
            }
        }

        if (list.isEmpty()) {
            System.out.println("(no expenses)");
            return;
        }

        double total = list.stream().mapToDouble(Expense::getAmount).sum();
        System.out.printf("Total: %.2f%n", total);

        Map<String, Double> byCat = new TreeMap<>();
        for (Expense e : list) {
            byCat.merge(e.getCategory(), e.getAmount(), Double::sum);
        }
        System.out.println("\nBy category:");
        byCat.forEach((c, amt) -> System.out.printf("  %-16s %10.2f%n", c, amt));

        Map<YearMonth, Double> byMonth = new TreeMap<>();
        for (Expense e : list) {
            byMonth.merge(YearMonth.from(e.getDate()), e.getAmount(), Double::sum);
        }
        if (byMonth.size() > 1 || rest.isEmpty()) {
            System.out.println("\nBy month:");
            byMonth.forEach((m, amt) -> System.out.printf("  %-10s %10.2f%n", m, amt));
        }
    }

    private static void printHelp() {
        System.out.println("""
                Commands:
                  add                                  - interactive add
                  add <date|today> <cat> "desc" <amt>  - one-line add
                  delete <id>                          - remove expense
                  list                                 - show all
                  report [yyyy-MM]                     - totals / month filter
                  help                                 - this
                  exit                                 - quit
                """);
    }
}
