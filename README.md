# Expense Tracker CLI

A simple, dependency-free **Java command-line expense tracker** with CSV persistence. Add, delete, list, and report expenses directly from your terminal.

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk)
![Platform](https://img.shields.io/badge/Platform-CLI-blue)
![Dependencies](https://img.shields.io/badge/Dependencies-none-success)

## Features

- Add expenses interactively or with a single command
- Delete expenses by ID
- List all saved expenses in a formatted table
- Generate reports with totals by category and month
- Filter reports by month (`yyyy-MM`)
- Automatically save data to `expenses.csv`
- Load saved expenses when the application starts
- No external libraries or build tools required

## Project Structure

```text
expense-tracker-cli/
├── src/
│   └── expensetracker/
│       ├── Expense.java
│       ├── ExpenseRepository.java
│       └── Main.java
```

### Source Files

| File | Responsibility |
|---|---|
| `Expense.java` | Expense data model |
| `ExpenseRepository.java` | Loads, saves, adds, deletes, and retrieves expenses from CSV |
| `Main.java` | Command-line interface and report generation |

## Requirements

- Java JDK 17 or later
- Terminal, Command Prompt, or PowerShell

No Maven, Gradle, database, or third-party dependency is required.

## Getting Started

### 1. Clone the repository

Replace `<your-username>` with your GitHub username:

```bash
git clone https://github.com/<your-username>/expense-tracker-cli.git
cd expense-tracker-cli
```

### 2. Compile

```bash
javac -d out src/expensetracker/*.java
```

### 3. Run

```bash
java -cp out expensetracker.Main
```

The application creates `expenses.csv` in the current working directory when the first expense is saved.

The compile and run commands are the same on Windows, macOS, and Linux.

## Usage

Start the application and enter `help` to display the available commands.

| Command | Description |
|---|---|
| `add` | Add an expense interactively |
| `add <date\|today> <category> "<description>" <amount>` | Add an expense in one line |
| `delete <id>` | Delete an expense by ID |
| `list` | Display all expenses |
| `report` | Display totals, category totals, and month totals |
| `report <yyyy-MM>` | Display a report for a specific month |
| `help` | Display available commands |
| `exit` or `quit` | Close the application |

### Example Session

```text
=== Expense Tracker CLI ===
Type 'help' for commands.

> add 2026-12-20 Food "Lunch with team" 850.50
Added: #1 2026-12-20 [Food] Lunch with team - 850.50

> add today Transport Uber 320
Added: #2 2026-12-28 [Transport] Uber - 320.00

> list
ID   DATE         CATEGORY       DESCRIPTION                    AMOUNT
----------------------------------------------------------------------
1    2026-12-20   Food           Lunch with team                850.50
2    2026-12-28   Transport      Uber                           320.00

> report
Total: 1170.50

By category:
  Food                  850.50
  Transport             320.00

By month:
  2026-12            1170.50

> report 2026-12
Report for 2026-12
Total: 1170.50

> delete 2
Deleted id 2

> exit
Bye!
```

### Interactive Add

You can also enter `add` without arguments. The application will ask for the date, category, description, and amount. Leave the date blank to use today's date.

## CSV Data

The application stores expenses in `expenses.csv`:

```csv
id,date,category,description,amount
1,2026-12-20,Food,Lunch with team,850.5
2,2026-12-28,Transport,Uber,320.0
```

The CSV writer quotes values containing commas or quotation marks. The file is saved automatically after adding or deleting an expense.

## Notes

- Keep `expenses.csv` in the working directory from which you launch the application.
- The `out/` directory contains compiled `.class` files and is excluded from Git.
- The application uses Java's built-in date/time and collection APIs.

## Possible Improvements

- Date-range filtering for reports
- Edit an existing expense
- Category budgets and overspending warnings
- Sort expenses by amount or date
- Automated unit tests
- JSON or SQLite storage

## Contributing

Contributions and suggestions are welcome.

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/my-feature`
3. Commit your changes: `git commit -m "Add my feature"`
4. Push your branch: `git push origin feature/my-feature`
5. Open a Pull Request.

## Author

KB & Deepseek
