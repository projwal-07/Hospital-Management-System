package service;

import model.Appointment;
import model.Patient;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardDataService {
    private final HospitalContext context;

    public DashboardDataService(HospitalContext context) {
        this.context = context;
    }

    public int totalPatients() {
        return context.patients().getAllPatients().size();
    }

    public int totalDoctors() {
        return context.doctors().getAllDoctors().size();
    }

    public int totalAppointments() {
        return context.appointments().getAllAppointments().size();
    }

    public int todayAppointments() {
        return (int) context.appointments().countToday();
    }

    public List<Appointment> recentAppointments(int limit) {
        return context.appointments().sortByDate().stream().limit(limit).toList();
    }

    public List<Patient> recentPatients(int limit) {
        return context.patients().getAllPatients().stream().limit(limit).toList();
    }

    public Map<String, Map<String, Integer>> appointmentsByWeekAndStatus() {
        Map<String, Map<String, Integer>> result = new LinkedHashMap<>();
        for (int i = 1; i <= 4; i++) {
            Map<String, Integer> statuses = new LinkedHashMap<>();
            statuses.put("Completed", 0);
            statuses.put("Scheduled", 0);
            statuses.put("Cancelled", 0);
            result.put("Week " + i, statuses);
        }
        int currentMonth = LocalDate.now().getMonthValue();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        for (Appointment appointment : context.appointments().getAllAppointments()) {
            int week = appointment.getDate().getMonthValue() == currentMonth
                    ? Math.min(4, Math.max(1, ((appointment.getDate().getDayOfMonth() - 1) / 7) + 1))
                    : Math.min(4, Math.max(1, appointment.getDate().get(weekFields.weekOfMonth())));
            Map<String, Integer> statuses = result.get("Week " + week);
            if (statuses.containsKey(appointment.getStatus())) {
                statuses.put(appointment.getStatus(), statuses.get(appointment.getStatus()) + 1);
            }
        }
        return result;
    }

    public Map<String, Integer> departmentDistribution() {
        Map<String, Integer> departments = new LinkedHashMap<>();
        departments.put("Cardiology", 0);
        departments.put("Neurology", 0);
        departments.put("Orthopedics", 0);
        departments.put("Pediatrics", 0);
        departments.put("Others", 0);
        for (Appointment appointment : context.appointments().getAllAppointments()) {
            String department = appointment.getDepartment();
            if (!departments.containsKey(department)) {
                department = "Others";
            }
            departments.put(department, departments.get(department) + 1);
        }
        return departments;
    }
}
