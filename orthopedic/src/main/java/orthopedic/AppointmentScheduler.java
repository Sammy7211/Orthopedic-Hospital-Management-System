package orthopedic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Core business logic containing the AppointmentScheduler and
 * PatientRepository.
 * Simulates the separation of the Scheduling Service and the EMR Service.
 */
public class AppointmentScheduler {
    // --- Simulated Patient & EMR Service (Simplified Repository) ---
    private final Map<String, Patient> patients = new HashMap<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private int nextApptId = 104; // Start after P003, A103 from the last POC

    public AppointmentScheduler() {
        // Pre-register sample data for the POC
        Patient p1 = new Patient("P001", "John Doe", 30, "Persistent Knee Pain");
        Patient p2 = new Patient("P002", "Jane Smith", 28, "Shoulder Dislocation Follow-up");
        patients.put(p1.getId(), p1);
        patients.put(p2.getId(), p2);

        // Pre-book sample appointments
        appointments.add(new Appointment("A100", p1.getId(), p1.getName(), "Dr. Adams", "2025-11-20T10:00"));
        appointments.add(new Appointment("A102", p2.getId(), p2.getName(), "Dr. Baker", "2025-11-20T10:00"));
        appointments.add(new Appointment("A103", p1.getId(), p1.getName(), "Dr. Adams", "2025-11-20T11:00"));
    }

    // === Patient Repository Methods ===
    public void addPatient(Patient patient) {
        patients.put(patient.getId(), patient);
    }

    public Optional<Patient> getPatientById(String patientId) {
        return Optional.ofNullable(patients.get(patientId));
    }

    public Map<String, Patient> getAllPatients() {
        return patients;
    }

    // === Appointment Scheduler Methods ===
    public synchronized String bookAppointment(String patientId, String doctorId, String dateTime) {
        Optional<Patient> patientOpt = getPatientById(patientId);
        if (patientOpt.isEmpty()) {
            return "ERROR: Patient ID not found.";
        }

        // 1. Check for conflict (Same doctor, same time)
        boolean conflict = appointments.stream()
                .anyMatch(a -> a.getDoctorId().equals(doctorId) && a.getDateTime().equals(dateTime));

        if (conflict) {
            return "ERROR: Conflict detected. Dr. " + doctorId + " is already booked at " + dateTime + ".";
        }

        // 2. Book appointment
        String apptId = "A" + nextApptId++;
        Appointment newAppt = new Appointment(apptId, patientId, patientOpt.get().getName(), doctorId, dateTime);
        appointments.add(newAppt);
        return "SUCCESS: Appointment " + apptId + " booked for " + patientOpt.get().getName() + " with Dr. " + doctorId
                + " at " + dateTime + ".";
    }

    public List<Appointment> listAppointmentsForDoctor(String doctorId) {
        return appointments.stream()
                .filter(a -> a.getDoctorId().equals(doctorId))
                .collect(Collectors.toList());
    }

    public List<String> getAvailableDoctors() {
        return List.of("Dr. Adams", "Dr. Baker", "Dr. Cooper", "Dr. Dixon");
    }
}