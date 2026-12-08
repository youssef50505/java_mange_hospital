package hospital.models;

import java.util.ArrayList;
import java.util.List;

/** Immutable prescription written by a doctor for a patient. */
public class Prescription {

    private final Doctor doctor;
    private final String date;
    private final String diagnosis;
    private final List<String> medicines;
    private final String notes;

    public Prescription(Doctor doctor, String date, String diagnosis, List<String> medicines, String notes) {
        if (doctor == null) {
            throw new IllegalArgumentException("doctor must not be null");
        }
        if (medicines == null || medicines.isEmpty()) {
            throw new IllegalArgumentException("a prescription needs at least one medicine");
        }
        List<String> copy = new ArrayList<>();
        for (String medicine : medicines) {
            if (medicine == null || medicine.isBlank()) {
                throw new IllegalArgumentException("medicine names must not be blank");
            }
            copy.add(medicine.trim());
        }
        this.doctor = doctor;
        this.date = requireText(date, "date");
        this.diagnosis = requireText(diagnosis, "diagnosis");
        this.medicines = List.copyOf(copy);
        this.notes = notes == null ? "" : notes.trim();
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public String getDate() {
        return date;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public List<String> getMedicines() {
        return medicines;
    }

    public String getNotes() {
        return notes;
    }

    @Override
    public String toString() {
        return "[" + date + "] Dr. " + doctor.getName()
                + " | Diagnosis: " + diagnosis
                + " | Meds: " + String.join(", ", medicines)
                + (notes.isEmpty() ? "" : " | Notes: " + notes);
    }
}
