# Hospital Patient Management System

Java Swing + MySQL academic project. Includes first-run administrator creation, secure password hashing (PBKDF2-HMAC-SHA256), login/logout, dashboard, patient, doctor, appointment, medical-record and billing screens.

## Requirements
- JDK 17 or later
- Maven 3.8 or later
- MySQL 8 or later

## 1. Create the database
1. Start your MySQL server in MySQL Workbench.
2. Open `database/schema.sql` in Workbench.
3. Execute the entire script (lightning bolt).
4. Confirm that `hospital_management` appears in Schemas.

The script creates the `users` table as well as all application tables and inserts demo doctor/patient records.

## 2. Configure the connection in IntelliJ
Open Run > Edit Configurations and set environment variables:
- `HOSPITAL_DB_URL=jdbc:mysql://localhost:3306/hospital_management?useSSL=false&serverTimezone=UTC`
- `HOSPITAL_DB_USER=root` (or your MySQL account)
- `HOSPITAL_DB_PASSWORD=your actual MySQL password`

Use the password for the MySQL account, not a password you invented for the hospital app. Do not commit credentials.

## 3. Open and run
1. Open the folder containing this `pom.xml` as a Maven project.
2. In the Maven tool window, click Reload All Maven Projects.
3. Select JDK 17+ under File > Project Structure > Project SDK.
4. Run `src/main/java/com/hospital/HospitalManagementSystem.java` using the green triangle beside `main`, or run `mvn clean compile exec:java -Dexec.mainClass=com.hospital.HospitalManagementSystem`.

The login window checks the database. On an empty `users` table it asks you to create the first administrator. Then sign in with that application username/password. Later logins use the same account.

## Notes
This is a student demonstration, not a certified clinical system. Use fictitious patient data only. The application does not provide a staff account administration screen.
