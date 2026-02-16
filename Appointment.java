import java.time.LocalDateTime;

public class Appointment {

    private String appointmentType;   // e.g. vet visit, vaccination, grooming
    private LocalDateTime dateTime;
    private String notes; // optional

    // No-args constructor
    public Appointment() {
    }

    // Constructor without notes
    public Appointment(String appointmentType, LocalDateTime dateTime) {
        this.appointmentType = appointmentType;
        this.dateTime = dateTime;
    }

    // Constructor with notes
    public Appointment(String appointmentType, LocalDateTime dateTime, String notes) {
        this.appointmentType = appointmentType;
        this.dateTime = dateTime;
        this.notes = notes;
    }

    // Getters and Setters
    public String getAppointmentType() {
        return appointmentType;
    }

    public void setAppointmentType(String appointmentType) {
        this.appointmentType = appointmentType;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Override toString()
    @Override
    public String toString() {
        return "Appointment{" +
                "appointmentType='" + appointmentType + '\'' +
                ", dateTime=" + dateTime +
                (notes != null && !notes.isEmpty() ? ", notes='" + notes + '\'' : "") +
                '}';
    }
}
