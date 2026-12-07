# Bank Management System (Java + HTML/CSS)

A socket-based **Bank Management System** written in Java with an added **HTML & CSS Web Dashboard** (`web/index.html` & `web/style.css`) connected via `WebServer.java`, while preserving all original Java classes untouched.

## Project Structure

```text
bank-management-system/
├── src/
│   ├── Account.java          # Abstract base account model
│   ├── SavingAccount.java    # Savings account (min balance: 500)
│   ├── CurrentAccount.java   # Current account (min balance: 1000)
│   ├── Bank.java             # Account storage & banking operations
│   ├── Server.java           # Original TCP Socket Server (port 5000)
│   ├── Client.java           # Original TCP Console Client
│   └── WebServer.java        # HTTP bridge serving the HTML/CSS UI (port 8080)
├── web/
│   ├── index.html            # Web banking dashboard UI
│   └── style.css             # Responsive styling
├── .gitignore
└── README.md
```

## Features

1. **Create Account** — Savings (`S`) or Current (`C`), minimum initial balance of `500`
2. **Deposit Money** — PIN-verified deposit
3. **Withdraw Money** — Enforces minimum balance (`500` for Savings, `1000` for Current)
4. **Check Balance** — PIN-verified balance inquiry
5. **Account Details** — Displays account number, holder name, account type, and balance

## How to Run

### Option 1: Run with the HTML/CSS Web UI
1. Compile all Java files:
   ```bash
   javac -d out src/*.java
   ```
2. Start the Web Server:
   ```bash
   java -cp out WebServer
   ```
3. Open your browser and visit:
   ```text
   http://localhost:8080
   ```

### Option 2: Run the Original Console Socket Server & Client
1. Compile all Java files:
   ```bash
   javac -d out src/*.java
   ```
2. Start the Socket Server in Terminal 1:
   ```bash
   java -cp out Server
   ```
3. Start the Socket Client in Terminal 2:
   ```bash
   java -cp out Client
   ```

> **Note:** `Server.java` and `Client.java` use `static void main(String[] args)` as written in the original code (supported directly in Java 25+). If you run on an older JDK, run `WebServer` (`public static void main`) or run on JDK 25+.

## Static Preview (GitHub Pages)
If you open `web/index.html` directly or host the `web/` folder on GitHub Pages without running `WebServer`, the page automatically runs in **Preview Mode** in the browser with the same banking rules.
