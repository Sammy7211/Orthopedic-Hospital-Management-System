package orthopedic;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Patient {
    private final StringProperty id;
    private final StringProperty name;
    private final IntegerProperty age;
    private final StringProperty primaryComplaint;

    public Patient(String id, String name, int age, String primaryComplaint) {
        this.id = new SimpleStringProperty(id);
        this.name = new SimpleStringProperty(name);
        this.age = new SimpleIntegerProperty(age);
        this.primaryComplaint = new SimpleStringProperty(primaryComplaint);
    }

    // Getters for properties
    public StringProperty idProperty() {
        return id;
    }

    public StringProperty nameProperty() {
        return name;
    }

    public IntegerProperty ageProperty() {
        return age;
    }

    public StringProperty primaryComplaintProperty() {
        return primaryComplaint;
    }

    // Standard getters (for non-JavaFX usage)
    public String getId() {
        return id.get();
    }

    public String getName() {
        return name.get();
    }

    public int getAge() {
        return age.get();
    }

    public String getPrimaryComplaint() {
        return primaryComplaint.get();
    }
}