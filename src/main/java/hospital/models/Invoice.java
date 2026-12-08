package hospital.models;

/**
 * Bill for one consultation.
 *
 * <p>An invoice starts unpaid. It can be paid once, or voided while it is still unpaid
 * because the appointment behind it was cancelled. A voided invoice can never be paid
 * and a paid invoice can never be voided.</p>
 */
public class Invoice {

    private final String id;
    private final String appointmentId;
    private final double amount;
    private final String description;
    private final String date;
    private boolean paid;
    private boolean voided;

    public Invoice(String id, String appointmentId, double amount, String description, String date) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("invoice id must not be blank");
        }
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new IllegalArgumentException("appointment id must not be blank");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("invoice amount must not be negative");
        }
        if (date == null || date.isBlank()) {
            throw new IllegalArgumentException("invoice date must not be blank");
        }
        this.id = id.trim();
        this.appointmentId = appointmentId.trim();
        this.amount = amount;
        this.description = description == null ? "" : description.trim();
        this.date = date.trim();
    }

    public String getId() {
        return id;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public boolean isPaid() {
        return paid;
    }

    public boolean isVoided() {
        return voided;
    }

    /**
     * Marks the invoice paid.
     *
     * @return true when this call paid it, false when it was already paid
     * @throws IllegalStateException when the invoice was voided
     */
    public boolean pay() {
        if (voided) {
            throw new IllegalStateException("invoice " + id + " was voided and cannot be paid");
        }
        if (paid) {
            return false;
        }
        paid = true;
        return true;
    }

    /**
     * Voids the invoice, for example when the appointment is cancelled.
     *
     * @return true when this call voided it, false when it was already voided
     * @throws IllegalStateException when the invoice was already paid
     */
    public boolean voidInvoice() {
        if (paid) {
            throw new IllegalStateException("invoice " + id + " is already paid and cannot be voided");
        }
        if (voided) {
            return false;
        }
        voided = true;
        return true;
    }

    /** The state shown in lists: PAID, VOID or UNPAID. */
    public String getStatusLabel() {
        if (voided) {
            return "VOID";
        }
        return paid ? "PAID" : "UNPAID";
    }

    @Override
    public String toString() {
        return id + " | " + String.format("%.2f", amount) + " | " + description
                + " | " + date + " | " + getStatusLabel();
    }
}
