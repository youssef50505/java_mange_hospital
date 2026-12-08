package hospital.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Doctor account: holds the consultation fee and the time slots still open for booking.
 */
public class Doctor extends User {

    /** Slots a newly registered doctor starts with. */
    public static final List<String> DEFAULT_SLOTS =
            List.of("09:00 AM", "10:00 AM", "11:00 AM", "02:00 PM", "03:00 PM", "04:00 PM");

    private String specialization;
    private double consultationFee;
    private final List<String> availableSlots = new ArrayList<>();

    public Doctor(String id, String name, String password, String specialization, double consultationFee) {
        super(id, name, id + "@medcore.local", "", password);
        this.specialization = requireText(specialization, "specialization");
        if (consultationFee < 0) {
            throw new IllegalArgumentException("consultation fee must not be negative");
        }
        this.consultationFee = consultationFee;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = requireText(specialization, "specialization");
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("consultation fee must not be negative");
        }
        this.consultationFee = consultationFee;
    }

    /** Read-only view of the open slots; callers cannot corrupt the doctor's state. */
    public List<String> getAvailableSlots() {
        return Collections.unmodifiableList(availableSlots);
    }

    /** Opens a slot. Returns false when the slot is blank or already open. */
    public boolean addSlot(String slot) {
        if (slot == null || slot.isBlank()) {
            return false;
        }
        String value = slot.trim();
        if (availableSlots.contains(value)) {
            return false;
        }
        return availableSlots.add(value);
    }

    /** Closes a slot. Returns false when the doctor never had it. */
    public boolean removeSlot(String slot) {
        return slot != null && availableSlots.remove(slot.trim());
    }

    public boolean hasSlot(String slot) {
        return slot != null && availableSlots.contains(slot.trim());
    }

    public boolean hasAvailableSlots() {
        return !availableSlots.isEmpty();
    }

    @Override
    public String getRole() {
        return "Doctor";
    }

    @Override
    public String toString() {
        return "Dr. " + name + " - " + specialization;
    }
}
