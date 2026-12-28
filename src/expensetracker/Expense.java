package expensetracker;

import java.time.LocalDate;

public class Expense {
    private final int id;
    private final LocalDate date;
    private final String category;
    private final String description;
    private final double amount;

    public Expense(int id, LocalDate date, String category, String description, double amount) {
        this.id = id;
        this.date = date;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    public int getId()             { return id; }
    public LocalDate getDate()     { return date; }
    public String getCategory()    { return category; }
    public String getDescription() { return description; }
    public double getAmount()      { return amount; }

    @Override
    public String toString() {
        return String.format("#%d %s [%s] %s - %.2f",
                id, date, category, description, amount);
    }
}
