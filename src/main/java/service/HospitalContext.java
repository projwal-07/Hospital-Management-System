package service;

public class HospitalContext {
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final DoctorScheduleService scheduleService;

    public HospitalContext() {
        this.patientService = new PatientService();
        this.doctorService = new DoctorService();
        this.appointmentService = new AppointmentService();
        this.scheduleService = new DoctorScheduleService(doctorService, appointmentService);
        this.appointmentService.setScheduleService(scheduleService);
    }

    public HospitalContext(PatientService patientService, DoctorService doctorService, AppointmentService appointmentService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.scheduleService = new DoctorScheduleService(doctorService, appointmentService);
        this.appointmentService.setScheduleService(scheduleService);
    }

    public PatientService patients() {
        return patientService;
    }

    public DoctorService doctors() {
        return doctorService;
    }

    public AppointmentService appointments() {
        return appointmentService;
    }

    public DoctorScheduleService schedule() {
        return scheduleService;
    }
}
