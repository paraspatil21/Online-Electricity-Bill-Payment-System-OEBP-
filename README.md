# Online Electricity Bill Payment System (OEBP)

A premium Java Swing desktop application for managing electricity bills and payments with Razorpay integration.

## Features
- **Admin Dashboard**: Manage consumers, generate bills, and monitor transactions.
- **Customer Dashboard**: View bills, pay online via Razorpay (mocked), and download receipts.
- **Secure Authentication**: Role-based access for Admins and Customers.
- **Database Integrated**: MySQL backend for persistent storage.
- **Receipt Generation**: Downloadable text receipts for payments.

## Prerequisites
1. **Java Development Kit (JDK 11 or higher)**.
2. **MySQL Server** (XAMPP/WAMP or standalone).
3. **MySQL Connector J** (already included in `lib/`).

## Setup Instructions

### 1. Database Setup
1. Open MySQL and create a database named `oebp_db`.
2. Run the SQL script located at `db/schema.sql` to create tables.
3. Use the PowerShell script `scripts/setup_db.ps1` for automatic setup:
   ```powershell
   ./scripts/setup_db.ps1
   ```

### 2. Compile and Run
Run the included batch file:
```cmd
run.bat
```

## Default Credentials
- **Admin**: `admin@oebp.com` / `admin123`
- **Customer**: Register a new account or use `customer@oebp.com` (if created).

## Project Structure
- `frontend/`: Java Swing UI source files (`com.oebp.view`).
- `backend/`: Core logic, models, DAOs, and utilities.
- `database/`: SQL schema files.
- `lib/`: External libraries (MySQL Connector).
- `scripts/`: Automation scripts.
- `bin/`: Compiled classes (generated after run).

## Technologies Used
- Java Swing & AWT (Frontend)
- JDBC (Database Connectivity)
- MySQL (Backend)
- Razorpay API (Mocked integration)
