# Banking Management System - Setup Guide

## Prerequisites

1. **Java Development Kit (JDK) 11 or higher**
   - Download from: https://www.oracle.com/java/technologies/javase-downloads.html
   - Verify installation: `java -version`

2. **Apache Maven 3.6+**
   - Download from: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

3. **MySQL 8.0+**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Verify installation: `mysql --version`

4. **Apache Tomcat 9.0+**
   - Download from: https://tomcat.apache.org/download-90.cgi

## Step-by-Step Setup

### 1. Database Setup

Open MySQL command line or MySQL Workbench and execute:

```sql
-- Create database
CREATE DATABASE banking_system;
USE banking_system;

-- Run the schema script
source C:/Users/dell/Desktop/bank management java app/database/schema.sql;

-- (Optional) Load sample data
source C:/Users/dell/Desktop/bank management java app/database/sample_data.sql;
```

Or use PowerShell:
```powershell
# Navigate to project directory
cd "C:\Users\dell\Desktop\bank management java app"

# Create database and run schema
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS banking_system;"
mysql -u root -p banking_system < database/schema.sql

# (Optional) Load sample data
mysql -u root -p banking_system < database/sample_data.sql
```

### 2. Configure Database Connection

Edit `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/banking_system?useSSL=false&serverTimezone=UTC
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

Replace `YOUR_MYSQL_PASSWORD` with your actual MySQL password.

### 3. Build the Project

```powershell
# Navigate to project directory
cd "C:\Users\dell\Desktop\bank management java app"

# Clean and build
mvn clean package
```

This will:
- Compile all Java files
- Run unit tests
- Create a WAR file in `target/banking-system.war`

### 4. Deploy to Tomcat

**Option A: Manual Deployment**
1. Copy `target/banking-system.war` to `TOMCAT_HOME/webapps/`
2. Start Tomcat:
   ```powershell
   # Navigate to Tomcat bin directory
   cd C:\path\to\tomcat\bin
   
   # Start Tomcat
   .\startup.bat
   ```

**Option B: IDE Deployment (Eclipse/IntelliJ)**
1. Configure Tomcat server in your IDE
2. Add the project to the server
3. Start the server from IDE

### 5. Access the Application

Open your browser and navigate to:
```
http://localhost:8080/banking-system
```

## Default Login Credentials

### Admin Account
- **Username:** admin
- **Password:** admin123

### User Accounts
- **Username:** john_doe
- **Password:** user123

- **Username:** jane_smith
- **Password:** user123

## Testing the Application

### Run Unit Tests

```powershell
mvn test
```

### Test Coverage

The project includes tests for:
- Authentication service
- Transaction service
- Password utilities
- Account number generation

## Project Structure

```
bank management java app/
├── src/
│   ├── main/
│   │   ├── java/com/bankingsystem/
│   │   │   ├── dao/              # Data Access Layer
│   │   │   ├── model/            # Entity Classes
│   │   │   ├── service/          # Business Logic
│   │   │   ├── servlet/          # Web Controllers
│   │   │   ├── exception/        # Custom Exceptions
│   │   │   └── util/             # Utility Classes
│   │   ├── resources/
│   │   │   ├── db.properties     # Database Config
│   │   │   └── log4j2.xml        # Logging Config
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   └── web.xml       # Web App Config
│   │       ├── css/              # Stylesheets
│   │       └── *.jsp             # JSP Pages
│   └── test/
│       └── java/                 # Unit Tests
├── database/
│   ├── schema.sql                # Database Schema
│   ├── sample_data.sql           # Sample Data
│   └── ER_Diagram.md             # ER Diagram
├── logs/                         # Application Logs
├── pom.xml                       # Maven Config
└── README.md                     # Documentation
```

## Features

### User Features
1. **Account Management**
   - View account balance
   - Check account status

2. **Transactions**
   - Transfer money to other accounts
   - View transaction history with pagination (10 per page)
   - Color-coded transactions (green=incoming, red=outgoing)

3. **Deposit Requests**
   - Submit deposit requests
   - Track request status

### Admin Features
1. **User Management**
   - View all users
   - View user details
   - Activate/Deactivate users

2. **Account Management**
   - View all accounts
   - Monitor account balances

3. **Deposit Request Management**
   - View pending requests
   - Approve/Reject requests
   - Add admin notes

4. **Dashboard**
   - Overview statistics
   - Pending request count

## Logging

Application logs are stored in:
- `logs/application.log` - General application logs
- `logs/transactions.log` - Transaction-specific logs
- `logs/error.log` - Error logs

## Troubleshooting

### Port Already in Use
If port 8080 is already in use, edit Tomcat's `server.xml`:
```xml
<Connector port="8081" protocol="HTTP/1.1" .../>
```

### Database Connection Issues
1. Verify MySQL is running
2. Check credentials in `db.properties`
3. Ensure database `banking_system` exists

### Build Failures
1. Ensure JDK 11+ is installed
2. Clear Maven cache: `mvn clean`
3. Update dependencies: `mvn clean install -U`

## Security Notes

⚠️ **Important for Production:**
1. Change default passwords
2. Use environment variables for sensitive data
3. Enable HTTPS
4. Implement CSRF protection
5. Add input validation
6. Use prepared statements (already implemented)
7. Implement session management best practices

## Support

For issues or questions:
1. Check the logs in `logs/` directory
2. Review database schema in `database/schema.sql`
3. Verify configuration in `src/main/resources/`

## License

This project is created for educational purposes.
