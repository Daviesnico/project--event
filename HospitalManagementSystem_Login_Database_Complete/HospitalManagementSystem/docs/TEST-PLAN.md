# Test Plan and Evidence Record

Do not mark a test as passed until you have run it on your computer.

| Test ID | Feature | Test procedure | Expected result | Actual result |
|---|---|---|---|---|
| T01 | Application launch | Start the main class with MySQL running | Main window opens without an uncaught exception | Not yet tested |
| T02 | Database connection | Check the bottom status bar after launch | Connected status is displayed | Not yet tested |
| T03 | Patient registration | Enter required first/last name and optional details; click Register patient | New patient is saved and appears in the table | Not yet tested |
| T04 | Patient update | Select a patient row, change a value and click Update selected | Selected patient row is updated in MySQL and refreshed | Not yet tested |
| T05 | Patient deletion | Select a patient and confirm Delete selected | Patient is deleted if no foreign-key child records prevent deletion | Not yet tested |
| T06 | Doctor registration | Enter doctor details and click Add doctor | Doctor is stored and displayed | Not yet tested |
| T07 | Appointment | Use valid patient and doctor IDs and a valid date/time | Appointment is saved and listed | Not yet tested |
| T08 | Medical record | Enter valid patient/doctor IDs, visit date, diagnosis and treatment | Medical record is saved and listed | Not yet tested |
| T09 | Billing | Enter a valid patient ID, date, description and amount | Bill is saved and displayed with selected status | Not yet tested |
| T10 | Dashboard | Click Refresh dashboard | Summary counts are refreshed | Not yet tested |
| T11 | Validation | Attempt patient registration without first or last name | Informative validation message appears | Not yet tested |
| T12 | Close | Click the window close control | Application exits | Not yet tested |

## Screenshots to capture
1. Main dashboard showing the application title and summary cards.
2. Patient tab with a newly created demonstration patient.
3. Doctor tab showing a demonstration doctor.
4. Appointment tab showing a scheduled appointment.
5. Medical Records tab showing a sample entry.
6. Billing tab showing a sample bill.
7. MySQL Workbench showing the `hospital_management` schema and its tables.
8. GitHub repository page showing source, database script, README and report.

Use fictional demonstration records only. Blur or remove any personal information before submission.
