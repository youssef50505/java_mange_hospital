package hospital.models;

/** One booked visit: a patient, a doctor, a date and a time slot. */
public class Appointment {

    /** Lifecycle of an appointment. */
    public enum Status { SCHEDULED, COMPLETED, CANCELLED }

    private final String id;
    private final Patient patient;
    private final Doctor doctor;
    private final String date;
    private final String timeSlot;
    private Status status = Status.SCHEDULED;

    public Appointment(String id, Patient patient, Doctor doctor, String date, String timeSlot) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("appointment id must not be blank");
        }
        if (patient == null || doctor == null) {
            throw new IllegalArgumentException("an appointment needs a patient and a doctor");
        }
        if (date == null || date.isBlank()) {
            throw new IllegalArgumentException("appointment date must not be blank");
        }
        if (timeSlot == null || timeSlot.isBlank()) {
            throw new IllegalArgumentException("appointment time slot must not be blank");
        }
        this.id = id.trim();
        this.patient = patient;
        this.doctor = doctor;
        this.date = date.trim();
        this.timeSlot = timeSlot.trim();
    }

    public String getId() {
        return id;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public String getDate() {
        return date;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isScheduled() {
        return status == Status.SCHEDULED;
    }

    /**
     * Marks the visit as done.
     *
     * @throws IllegalStateException when the appointment is not scheduled
     */
    public void complete() {
        transitionTo(Status.COMPLETED, "complete");
    }

    /**
     * Marks the visit as cancelled.
     *
     * @throws IllegalStateException when the appointment is not scheduled
     */
    public void cancel() {
        transitionTo(Status.CANCELLED, "cancel");
    }

    private void transitionTo(Status target, String action) {
        if (status != Status.SCHEDULED) {
            throw new IllegalStateException(
                    "cannot " + action + " appointment " + id + " because it is " + status);
        }
        this.status = target;
    }

    @Override
    public String toString() {
        return id + " | Dr. " + doctor.getName()
                + " with " + patient.getName()
                + " | " + date + " @ " + timeSlot
                + " [" + status + "]";
    }
}
