# HMS - Hospital Management System

A complete Java Swing desktop application project for university assessment. It includes a modern FlatLaf GUI, a text-based console interface, CSV persistence, manual searching and sorting algorithms, JFreeChart reporting, PDF/CSV export, and JUnit 5 tests.

## Run

1. Install JDK 17 or newer.
2. Open a terminal in this project folder.
3. Run:

```bash
mvn clean test
mvn exec:java
```

Startup menu:

```text
Choose Mode:
1. GUI Mode
2. Text-Based Mode
3. Exit
```

GUI login:

```text
Username: admin
Password: admin
```

## IntelliJ IDEA

1. Choose **File > Open** and select this folder.
2. Let IntelliJ import the Maven project.
3. Use JDK 17+ in **Project Structure**.
4. Run `app.Main`.
5. Run tests from the Maven tool window or right-click `src/test/java`.

## NetBeans

1. Choose **File > Open Project**.
2. Select this Maven project folder.
3. Confirm JDK 17+ is configured.
4. Right-click the project and choose **Run**.
5. Right-click the project and choose **Test** for JUnit tests.

## Eclipse

1. Choose **File > Import**.
2. Select **Maven > Existing Maven Projects**.
3. Set the root directory to this folder.
4. Click **Finish** and wait for Maven dependencies to download.
5. Right-click `src/main/java/app/Main.java`.
6. Choose **Run As > Java Application**.
7. If dependencies do not appear, right-click the project and choose **Maven > Update Project**.

## Project Structure

```text
src/main/java/app
src/main/java/gui
src/main/java/gui/components
src/main/java/gui/pages
src/main/java/model
src/main/java/service
src/main/java/algorithm
src/main/java/file
src/main/java/utils
src/main/java/tbi
src/test/java/test
data
report-evidence
```

## CSV Files

The app automatically creates:

```text
data/patients.csv
data/doctors.csv
data/appointments.csv
```

Both GUI mode and text-based mode use the same service layer and the same CSV files.
