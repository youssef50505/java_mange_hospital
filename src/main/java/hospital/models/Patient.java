package hospital.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Patient account: owns the medical history, the prescriptions and the invoices.
 */
public class Patient extends User {

    public static final int MIN_AGE = 1;
    public static final int MAX_AGE = 130;

    private int age;
    private String gender;
    private String bloodGroup;
    private String medicalHistory = "No history recorded.";
    private final List<Prescription> prescriptions = new ArrayList<>();
    private final List<Invoice> invoices = new ArrayList<>();

    public Patient(String id, String name, String password, int age, String gender, String bloodGroup) {
        super(id, name, id + "@mail.local", "", password);
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("age must be between " + MIN_AGE + " and " + MAX_AGE);
        }
        this.age = age;
        this.gender = requireText(gender, "gender");
        this.bloodGroup = requireText(bloodGroup, "blood group");
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("age must be between " + MIN_AGE + " and " + MAX_AGE);
        }
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String history) {
        this.medicalHistory = history == null ? "" : history.trim();
    }

    public List<Prescription> getPrescriptions() {
        return Collections.unmodifiableList(prescriptions);
    }

    public List<Invoice> getInvoices() {
        return Collections.unmodifiableList(invoices);
    }

    /** Adds a prescription. A null prescription is rejected. */
    public void addPrescription(Prescription prescription) {
        if (prescription == null) {
            throw new IllegalArgumentException("prescription must not be null");
        }
        prescriptions.add(prescription);
    }

    /** Adds an invoice. A null invoice is rejected. */
    public void addInvoice(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("invoice must not be null");
        }
        invoices.add(invoice);
    }

    /** Everything billed, ignoring invoices that were voided by a cancellation. */
    public double getTotalBilled() {
        return invoices.stream()
                .filter(invoice -> !invoice.isVoided())
                .mapToDouble(Invoice::getAmount)
                .sum();
    }

    /** Everything actually paid. */
    public double getTotalPaid() {
        return invoices.stream()
                .filter(Invoice::isPaid)
                .mapToDouble(Invoice::getAmount)
                .sum();
    }

    /** Everything still owed. */
    public double getOutstanding() {
        return invoices.stream()
                .filter(invoice -> !invoice.isVoided() && !invoice.isPaid())
                .mapToDouble(Invoice::getAmount)
                .sum();
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    @Override
    public String toString() {
        return name + " (Age: " + age + ", " + gender + ", Blood: " + bloodGroup + ")";
    }
}
