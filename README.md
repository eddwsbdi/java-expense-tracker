# Java Expense Tracker

A command-line expense tracker written in Java. Add expenses, view them by category or month, and keep your data saved between runs.

## Features
- Add expenses with date, category, description, and amount
- List all expenses sorted by date
- Delete an expense by ID
- View totals grouped by category
- View the total for any month
- Data saved automatically to `expenses.csv`

## Requirements
- Java 17 or newer

## How to Run
```bash
javac ExpenseTracker.java
java ExpenseTracker
```

## Example
```
=== Expense Tracker ===
1. Add expense
2. List expenses
3. Delete expense
4. Totals by category
5. Monthly total
6. Quit
Choose: 2

ID   Date         Category       Description                  Amount
--------------------------------------------------------------------
1    2026-12-01   Food           Lunch with friends            18.50
2    2026-12-03   Transport      Bus ticket                     4.00
```

## Concepts Used
- Records and switch expressions
- Streams and collectors
- `LocalDate` and `YearMonth`
- File I/O with `java.nio.file`
- Input validation

## Project Structure
```
java-expense-tracker/
├── ExpenseTracker.java
├── expenses.csv      (created automatically)
└── README.md
```

## Possible Improvements
- Monthly budget limits with warnings
- Edit an existing expense
- Export a monthly report
- Unit tests with JUnit

## License
MIT
