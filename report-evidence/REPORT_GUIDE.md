# HMS Report Evidence Guide

Capture these items for assessment:

1. GUI login page with HMS logo, username/password fields, and dark gradient background.
2. GUI dashboard showing summary cards, charts, recent appointments table, and quick actions.
3. Sidebar screenshots showing active menu highlight and collapsed/expanded states.
4. Patient page JTable, search field, sort dropdown, detail panel, and add/edit dialog.
5. Doctor page JTable, search/sort controls, detail panel, and add/edit dialog.
6. Appointment page JTable, booking dialog, status values, and search/sort controls.
7. Reports page summary cards, chart output, PDF export button, and CSV export button.
8. Settings page tabs: General, User Management, Backup.
9. Text-based interface main menu and at least one add/search/sort operation.
10. Sorting code snippets from `SortAlgorithms.java` showing Bubble, Selection, and Insertion Sort comments.
11. Searching code snippets from `SearchAlgorithms.java` showing Linear Search and Binary Search comments.
12. CSV file output from `data/patients.csv`, `data/doctors.csv`, and `data/appointments.csv`.
13. JUnit test output from `mvn test`, showing passing tests.
14. JTable output after adding a record.
15. Chart screenshots from Dashboard and Reports.
16. Dialog box screenshots for add/edit patient, doctor, and appointment.

Recommended command evidence:

```bash
mvn clean test
mvn exec:java
```

Recommended code snippets:

- `src/main/java/algorithm/SortAlgorithms.java`
- `src/main/java/algorithm/SearchAlgorithms.java`
- `src/main/java/file/CSVHandler.java`
- `src/main/java/service/PatientService.java`
