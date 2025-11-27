package orthopedic;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Controller class for the OHMS JavaFX application.
 * Manages UI interaction and integrates the business logic
 * (AppointmentScheduler).
 */
public class OHMS_Controller {

    private final AppointmentScheduler scheduler = new AppointmentScheduler();
    private final ObservableList<Appointment> scheduleData = FXCollections.observableArrayList();
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private final DateTimeFormatter fullFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    // FXML UI Elements for Patient Registration
    @FXML
    private TextField patientIdField;
    @FXML
    private TextField patientNameField;
    @FXML
    private TextField patientAgeField;
    @FXML
    private TextField patientComplaintField;

    // FXML UI Elements for Appointment Scheduling
    @FXML
    private TextField apptPatientIdField;
    @FXML
    private ChoiceBox<String> doctorIdChoiceBox;
    @FXML
    private DatePicker apptDateField;
    @FXML
    private TextField apptTimeField;

    // FXML UI Elements for Schedule View
    @FXML
    private ChoiceBox<String> scheduleDoctorIdChoiceBox;
    @FXML
    private TableView<Appointment> scheduleTable;
    @FXML
    private TableColumn<Appointment, String> colApptId;
    @FXML
    private TableColumn<Appointment, String> colPatientId;
    @FXML
    private TableColumn<Appointment, String> colPatientName;
    @FXML
    private TableColumn<Appointment, String> colDateTime;

    // FXML UI Elements for Status
    @FXML
    private TextArea statusLog;

    /**
     * Initializes the controller, populating choice boxes and setting up the table.
     */
    @FXML
    public void initialize() {
        // Initialize ChoiceBoxes for Doctors
        ObservableList<String> doctors = FXCollections.observableArrayList(scheduler.getAvailableDoctors());
        doctorIdChoiceBox.setItems(doctors);
        scheduleDoctorIdChoiceBox.setItems(doctors);
        if (!doctors.isEmpty()) {
            // Select a default doctor for initial view
            doctorIdChoiceBox.getSelectionModel().selectFirst();
            scheduleDoctorIdChoiceBox.getSelectionModel().selectFirst();
        }

        // Initialize TableView columns
        colApptId.setCellValueFactory(new PropertyValueFactory<>("appointmentId"));
        colPatientId.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        colPatientName.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        colDateTime.setCellValueFactory(new PropertyValueFactory<>("dateTime"));

        scheduleTable.setItems(scheduleData);

        // Load initial schedule
        loadDoctorSchedule(null);

        // Set default date/time for convenience
        apptDateField.setValue(LocalDate.now().plusDays(1));
        apptTimeField.setText("14:30");

        logStatus("System ready. Pre-registered patients: P001, P002. Try P003 to register a new one.");
    }

    /**
     * Handles the patient registration button click (Simulates POST
     * /api/v1/patients).
     */
    @FXML
    private void registerPatient(ActionEvent event) {
        try {
            String id = patientIdField.getText().trim().toUpperCase();
            String name = patientNameField.getText().trim();
            int age = Integer.parseInt(patientAgeField.getText().trim());
            String complaint = patientComplaintField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || complaint.isEmpty()) {
                logStatus("ERROR: All patient fields must be filled out.", true);
                return;
            }
            if (scheduler.getPatientById(id).isPresent()) {
                logStatus("ERROR: Patient ID " + id + " already exists.", true);
                return;
            }

            Patient newPatient = new Patient(id, name, age, complaint);
            scheduler.addPatient(newPatient);

            logStatus("SUCCESS: Patient " + name + " (" + id + ") registered to EMR. Complaint: " + complaint);

            // Clear fields after success
            patientIdField.clear();
            patientNameField.clear();
            patientAgeField.clear();
            patientComplaintField.clear();

        } catch (NumberFormatException e) {
            logStatus("ERROR: Age must be a valid number.", true);
        } catch (Exception e) {
            logStatus("An unexpected error occurred during registration: " + e.getMessage(), true);
        }
    }

    /**
     * Handles the appointment booking button click (Simulates POST
     * /api/v1/appointments).
     */
    @FXML
    private void bookAppointment(ActionEvent event) {
        String patientId = apptPatientIdField.getText().trim().toUpperCase();
        String doctorId = doctorIdChoiceBox.getValue();
        LocalDate date = apptDateField.getValue();
        String timeStr = apptTimeField.getText().trim();

        if (patientId.isEmpty() || doctorId == null || date == null || timeStr.isEmpty()) {
            logStatus("ERROR: All appointment fields must be selected/filled.", true);
            return;
        }

        try {
            // Validate time format (HH:MM)
            timeFormatter.parse(timeStr);
            String dateTimeStr = date.toString() + "T" + timeStr;

            // Attempt to book the appointment
            String result = scheduler.bookAppointment(patientId, doctorId, dateTimeStr);

            if (result.startsWith("SUCCESS")) {
                logStatus(result, false);
                // Refresh the schedule if the newly booked appointment is for the currently
                // viewed doctor
                if (doctorId.equals(scheduleDoctorIdChoiceBox.getValue())) {
                    loadDoctorSchedule(null);
                }
                apptPatientIdField.clear();
            } else {
                logStatus(result, true);
            }

        } catch (DateTimeParseException e) {
            logStatus("ERROR: Time format must be HH:MM (e.g., 14:30).", true);
        } catch (Exception e) {
            logStatus("An unexpected error occurred during booking: " + e.getMessage(), true);
        }
    }

    /**
     * Loads and displays the schedule for the selected doctor (Simulates GET
     * /api/v1/doctors/{id}/availability).
     */
    @FXML
    public void loadDoctorSchedule(ActionEvent event) {
        String selectedDoctor = scheduleDoctorIdChoiceBox.getValue();
        if (selectedDoctor == null) {
            scheduleData.clear();
            return;
        }

        List<Appointment> doctorSchedule = scheduler.listAppointmentsForDoctor(selectedDoctor);

        // Sort by Date & Time
        doctorSchedule.sort((a1, a2) -> {
            try {
                LocalDateTime dt1 = LocalDateTime.parse(a1.getDateTime(), fullFormatter);
                LocalDateTime dt2 = LocalDateTime.parse(a2.getDateTime(), fullFormatter);
                return dt1.compareTo(dt2);
            } catch (DateTimeParseException e) {
                return 0; // Keep current order if parsing fails
            }
        });

        scheduleData.setAll(doctorSchedule);
        logStatus("INFO: Schedule loaded for " + selectedDoctor + ". Total appointments: " + doctorSchedule.size());
    }

    /**
     * Helper to append messages to the status log.
     * 
     * @param message The message to log.
     * @param isError If true, prefixes with ERROR.
     */
    private void logStatus(String message, boolean isError) {
        String prefix = isError ? "!! ERROR: " : "INFO: ";
        statusLog.appendText(prefix + message + "\n");
    }

    // Simplified status log for initialization messages
    private void logStatus(String message) {
        statusLog.appendText(message + "\n");
    }
}