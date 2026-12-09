# 💰 Personal Expense Tracker

A desktop application built with **Java Swing** and **MySQL (JDBC)** that helps you record income and expenses, set monthly budgets, and view daily / weekly / monthly / yearly reports with a chart.

## ✨ Features

- **User accounts** – register and log in; every user sees only their own data
- **Income management** – add, update, delete and list income records by source (Salary, Business, Freelance, etc.)
- **Expense management** – add, update, delete and list expenses by category (Food, Transport, Rent, etc.)
- **Monthly budgets** – set a budget per category and month; the table shows *Spent* and *Remaining* automatically
- **Reports** – Daily, Weekly, Monthly and Yearly reports with total income, total expense and balance
- **Bar chart** – expense distribution by category (custom drawn with Java 2D)

## 📸 Screenshots

| Login | Register |
|:---:|:---:|
| ![Login](docs/screenshots/login.png) | ![Register](docs/screenshots/register.png) |

| Income | Expenses |
|:---:|:---:|
| ![Income](docs/screenshots/income.png) | ![Expenses](docs/screenshots/expenses.png) |

| Budget | Reports |
|:---:|:---:|
| ![Budget](docs/screenshots/budget.png) | ![Reports](docs/screenshots/reports.png) |

## 🛠️ Tech Stack

| Layer      | Technology                         |
|------------|------------------------------------|
| Language   | Java (JDK 8 or higher)             |
| UI         | Java Swing / AWT                   |
| Database   | MySQL 8.x                          |
| Connectivity | JDBC (MySQL Connector/J)         |
| Pattern    | DAO + Model + UI layers            |

## 📁 Project Structure

```
expense-tracker/
├── src/expensetracker/
│   ├── main/      MainApp.java            (entry point)
│   ├── db/        DBConnection.java       (JDBC connection)
│   ├── model/     User, Income, Expense, Budget, IncomeSource, ExpenseSource
│   ├── dao/       UserDAO, IncomeDAO, ExpenseDAO, BudgetDAO, SourceDAO
│   └── ui/        LoginForm, RegisterForm, DashboardForm,
│                  IncomePanel, ExpensePanel, BudgetPanel,
│                  ReportPanel, ChartPanel
├── database/expense_tracker_db.sql        (schema + default data)
├── docs/screenshots/                      (app screenshots used in README)
├── lib/                                   (place MySQL connector JAR here)
├── .gitignore
├── LICENSE
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- JDK 8+ (`java -version` and `javac -version` should both work)
- MySQL Server 8.x running locally
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (platform independent `.jar`)

### 1. Clone the repository

```bash
git clone https://github.com/Nandhanasri-codes/expense-tracker.git
cd expense-tracker
```

### 2. Create the database

```bash
mysql -u root -p < database/expense_tracker_db.sql
```

(or open the file in MySQL Workbench and run it)

### 3. Configure the database connection

Open `src/expensetracker/db/DBConnection.java` and set your MySQL password:

```java
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password";
```

> ⚠️ Never commit your real password to GitHub. Change it locally only, or keep the placeholder in the committed version.

### 4. Add the MySQL connector

Download `mysql-connector-j-x.x.x.jar` and copy it into the `lib/` folder.

### 5. Compile and run

**Linux / macOS**
```bash
mkdir -p bin
javac -cp "lib/*" -d bin $(find src -name "*.java")
java -cp "bin:lib/*" expensetracker.main.MainApp
```

**Windows (Command Prompt)**
```bat
mkdir bin
dir /s /b src\*.java > sources.txt
javac -cp "lib/*" -d bin @sources.txt
java -cp "bin;lib/*" expensetracker.main.MainApp
```

**IDE (Eclipse / IntelliJ / NetBeans):** create a Java project, copy `src/` into it, add the MySQL connector JAR to the build path, and run `MainApp`.

## 📖 How to Use

1. Run the app and click **Register** to create an account, then **Login**.
2. **Income / Expenses tabs** – choose a source, enter amount, date (`yyyy-MM-dd`) and description, then click *Add*. Select a row in the table to update or delete it.
3. **Budget tab** – choose a category, enter the budget amount and month (`yyyy-MM`).
4. **Reports tab** – choose Daily/Weekly/Monthly/Yearly, enter a date and click *Generate Report*.

## 🗄️ Database Schema

`users`, `income_source`, `expense_source`, `income`, `expense`, `budget` – income, expense and budget rows are linked to `users` with `ON DELETE CASCADE`.

## ⚠️ Known Limitations / Future Improvements

- Passwords are stored as **plain text** – should be hashed (e.g. BCrypt / SHA-256 with salt)
- Database credentials are hard-coded – move to a config file or environment variables
- Dates are typed manually – a date picker would be friendlier
- A new DB connection is opened for every query – connection pooling would be faster
- Add input validation (negative amounts, email format) and export to CSV/PDF

## 📄 License

Released under the [MIT License](LICENSE).

## 👤 Author

**Nandhanasri** – [GitHub](https://github.com/Nandhanasri-codes)
