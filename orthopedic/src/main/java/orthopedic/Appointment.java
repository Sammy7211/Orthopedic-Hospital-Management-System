package orthopedic;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Appointment {
    private final StringProperty appointmentId;
    private final StringProperty patientId;
    private final StringProperty patientName; // Added for display in the schedule table
    private final StringProperty doctorId;
    private final StringProperty dateTime; // ISO 8601 preferred

    public Appointment(String appointmentId, String patientId, String patientName, String doctorId, String dateTime) {
        this.appointmentId = new SimpleStringProperty(appointmentId);
        this.patientId = new SimpleStringProperty(patientId);
        this.patientName = new SimpleStringProperty(patientName);
        this.doctorId = new SimpleStringProperty(doctorId);
        this.dateTime = new SimpleStringProperty(dateTime);
    }

    // Getters for properties
    public StringProperty appointmentIdProperty() {
        return appointmentId;
    }

    public StringProperty patientIdProperty() {
        return patientId;
    }

    public StringProperty patientNameProperty() {
        return patientName;
    }

    public StringProperty doctorIdProperty() {
        return doctorId;
    }

    public StringProperty dateTimeProperty() {
        return dateTime;
    }

    // Standard getters
    public String getAppointmentId() {
        return appointmentId.get();
    }

    public String getPatientId() {
        return patientId.get();
    }

    public String getPatientName() {
        return patientName.get();
    }

    public String getDoctorId() {
        return doctorId.get();
    }

    public String getDateTime() {
        return dateTime.get();
    }
}