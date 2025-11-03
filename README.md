# Banking Management System

A comprehensive banking management system built with Java, MySQL, and web technologies.

## 🚀 Quick Start

**For detailed setup instructions, see [SETUP.md](SETUP.md)**

1. **Setup Database:** `mysql -u root -p < database\setup-complete.sql`
2. **Configure:** Update `src/main/resources/db.properties` with MySQL password
3. **Build:** `mvn clean package`
4. **Run:** `.\run-embedded.bat` (Windows) or `mvn exec:java`
5. **Access:** http://localhost:8080/banking-system
6. **Login:** admin / virtusa@123

---

## Features

### User Capabilities
- Create and manage bank accounts
- Send and receive money from other users
- View transaction history with pagination (10 transactions per page)
- Request deposit approvals from admin
- Color-coded transactions (green for incoming, red for outgoing)

### Admin Capabilities
- View all user details and accounts
- Approve or reject deposit requests
- Monitor all transactions
- Manage user accounts

## Technology Stack

- **Backend**: Java 11, Servlets
- **Frontend**: JSP, HTML, CSS, JavaScript
- **Database**: MySQL
- **Logging**: Log4j2
- **Testing**: JUnit, Mockito
- **Build Tool**: Maven
- **Security**: BCrypt password hashing

## Project Structure

```
banking-management-system/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── bankingsystem/
│   │   │           ├── model/          # Entity classes
│   │   │           ├── dao/            # Data Access Objects
│   │   │           ├── service/        # Business logic
│   │   │           ├── servlet/        # Web servlets
│   │   │           ├── exception/      # Custom exceptions
│   │   │           └── util/           # Utility classes
│   │   ├── resources/
│   │   │   ├── log4j2.xml             # Logging configuration
│   │   │   └── db.properties          # Database configuration
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   └── web.xml            # Web application descriptor
│   │       ├── css/                   # Stylesheets
│   │       ├── js/                    # JavaScript files
│   │       └── *.jsp                  # JSP pages
│   └── test/
│       └── java/                      # Unit tests
├── database/
│   ├── schema.sql                     # Database schema
│   ├── sample_data.sql                # Sample data
│   └── ER_Diagram.png                 # ER diagram
└── pom.xml                            # Maven configuration
```

## Database Setup

### 🎯 Recommended: One-Command Setup

**Windows (PowerShell/CMD):**
```bash
# Option 1: Double-click the setup file
setup-database.bat

# Option 2: Run manually
mysql -u root -p < database\setup-complete.sql
```

**Linux/Mac:**
```bash
mysql -u root -p < database/setup-complete.sql
```

This creates:
- ✅ `banking_system` database
- ✅ All 5 tables (users, accounts, transactions, deposit_requests, audit_logs)
- ✅ 3 views and 2 triggers
- ✅ Admin account: `admin` / `virtusa@123` with ₹100,000 balance

> 💡 **Automatic Fallback:** If admin doesn't exist, the application will attempt to create it automatically on first startup!

---

### Alternative: Manual Setup

If you prefer step-by-step:

1. Create database:
```sql
CREATE DATABASE banking_system;
USE banking_system;
```

2. Run schema script:
```bash
mysql -u root -p banking_system < database/schema.sql
```

3. Create admin account:
```bash
mysql -u root -p banking_system < database/create-admin.sql
```

4. (Optional) Load sample data:
```bash
mysql -u root -p banking_system < database/sample_data.sql
```

## Configuration

Update `src/main/resources/db.properties` with your MySQL credentials:
```properties
db.url=jdbc:mysql://localhost:3306/banking_system
db.username=your_username
db.password=your_password
```

## Build and Run

### Prerequisites
- Java 11 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

### Configuration

1. **Database Setup:** Run the complete setup script (see Database Setup section above)

2. **Update Database Credentials:** 
   Edit `src/main/resources/db.properties` with your MySQL credentials:
   ```properties
   db.url=jdbc:mysql://localhost:3306/banking_system
   db.username=root
   db.password=your_mysql_password
   ```

### Running the Application

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Run with embedded Tomcat (Recommended):**
   
   **Windows:**
   ```bash
   .\run-embedded.bat
   ```
   
   **Or using Maven:**
   ```bash
   mvn exec:java
   ```

3. **Access the application:**
   - URL: **http://localhost:8080/banking-system**
   - Login with admin credentials (see below)

### Alternative Deployment

Deploy to external Tomcat server:
- Copy `target/banking-system.war` to Tomcat's `webapps` directory
- Start Tomcat server
- Access: http://localhost:8080/banking-system

## Default Credentials

⚠️ **IMPORTANT SECURITY NOTE:** Change the admin password after first login!

### Admin Account
- **Username:** `admin`
- **Password:** `virtusa@123`
- **Email:** admin@bankingsystem.com
- **Initial Balance:** ₹100,000.00

### Sample Users (if sample_data.sql was loaded)
- **Username:** `john_doe` / **Password:** `user123`
- **Username:** `jane_smith` / **Password:** `user123`

## Testing

Run unit tests:
```bash
mvn test
```

Run with coverage:
```bash
mvn test jacoco:report
```

## Troubleshooting

### Issue: Admin account doesn't exist or can't login
**Solution:** Run the setup script again:
```bash
mysql -u root -p < database\setup-complete.sql
```

### Issue: Database connection failed
**Solution:** 
1. Verify MySQL is running
2. Check credentials in `src/main/resources/db.properties`
3. Ensure `banking_system` database exists

### Issue: Port 8080 already in use
**Solution:** 
1. Stop other applications using port 8080
2. Or modify port in `EmbeddedServer.java`

### Issue: Password doesn't work
**Solution:** 
- Admin password is: `virtusa@123` (not admin123)
- Password is case-sensitive

## Project Features Checklist

- ✅ User registration and authentication (BCrypt hashing)
- ✅ Admin and user role management
- ✅ Multiple accounts per user
- ✅ Money transfers between accounts
- ✅ Deposit request workflow (user requests → admin approves)
- ✅ Transaction history with pagination (10 per page)
- ✅ Color-coded transactions (green: incoming, red: outgoing)
- ✅ Password visibility toggle
- ✅ Phone number validation (10 digits only)
- ✅ Currency in Indian Rupees (₹)
- ✅ Comprehensive logging (Log4j2)
- ✅ Unit tests with Mockito
- ✅ Custom exception handling
- ✅ Audit trails for all operations
- ✅ Database triggers and views
- ✅ Embedded Tomcat for easy deployment

## Logging

The application uses Log4j2 for comprehensive logging:

### Log Files Location:
- `logs/application.log` - General application logs
- `logs/transactions.log` - Transaction-specific logs  
- `logs/error.log` - Error logs

### Log Levels:
- **INFO** - General information about application flow
- **DEBUG** - Detailed database connection and query information
- **ERROR** - Exceptions and error conditions
- **WARN** - Warning messages

Logs are automatically rotated daily and archived.

## Database Schema

### Tables:
1. **users** - User account information and credentials
2. **accounts** - Bank accounts linked to users
3. **transactions** - All financial transactions
4. **deposit_requests** - Pending/processed deposit approval requests
5. **audit_logs** - Complete audit trail of all operations

### Views:
- **account_summary** - Consolidated account information
- **pending_deposit_requests** - All pending approval requests
- **transaction_history** - Detailed transaction records

### Triggers:
- **after_transaction_insert** - Automatic audit logging for transactions
- **after_deposit_request_update** - Audit logging for deposit status changes

## ER Diagram

See `database/ER_Diagram.png` for the database entity relationship diagram.

## License

This project is created for educational purposes.
