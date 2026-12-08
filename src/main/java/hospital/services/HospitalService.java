package hospital.services;

import hospital.models.Admin;
import hospital.models.Appointment;
import hospital.models.Doctor;
import hospital.models.Invoice;
import hospital.models.Patient;
import hospital.models.Prescription;
import hospital.models.User;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The headless core of the application: accounts, appointments and billing.
 *
 * <p>Every rule lives here, so the Swing screens only collect input and show results,
 * and the whole rule set can be tested without a display. The class keeps all state
 * in memory. Use {@link #getInstance()} inside the application and the public
 * constructors in tests, where each instance starts empty (or with demo data).</p>
 */
public class HospitalService {

    private static HospitalService instance;

    private final Clock clock;
    private final List<User> users = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<Invoice> invoices = new ArrayList<>();
    private int appointmentCounter = 1;
    private int invoiceCounter = 1;

    /** The shared instance used by the desktop application, seeded with demo data. */
    public static synchronized HospitalService getInstance() {
        if (instance == null) {
            instance = new HospitalService();
        }
        return instance;
    }

    /** A service seeded with the demo accounts. */
    public HospitalService() {
        this(Clock.systemDefaultZone(), true);
    }

    /**
     * @param seedDemoData true to create the demo doctors and patients
     */
    public HospitalService(boolean seedDemoData) {
        this(Clock.systemDefaultZone(), seedDemoData);
    }

    /**
     * @param clock        the clock used to decide what "today" is
     * @param seedDemoData true to create the demo doctors and patients
     */
    public HospitalService(Clock clock, boolean seedDemoData) {
        this.clock = Objects.requireNonNull(clock, "clock");
        if (seedDemoData) {
            seedDemoData();
        }
    }

    // ---------------------------------------------------------------- accounts

    /**
     * Checks a login.
     *
     * @return the matching user, or null when the id is unknown or the password is wrong
     */
    public User login(String id, String password) {
        if (id == null || id.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        String key = id.trim();
        return users.stream()
                .filter(user -> user.getId().equals(key) && user.authenticate(password))
                .findFirst()
                .orElse(null);
    }

    /** Registers a doctor with the standard set of open slots. */
    public Doctor registerDoctor(String id, String name, String password,
                                 String specialization, double fee) {
        Doctor doctor = new Doctor(id, name, password, specialization, fee);
        for (String slot : Doctor.DEFAULT_SLOTS) {
            doctor.addSlot(slot);
        }
        addDoctor(doctor);
        return doctor;
    }

    /** Registers a patient. */
    public Patient registerPatient(String id, String name, String password,
                                   int age, String gender, String bloodGroup) {
        Patient patient = new Patient(id, name, password, age, gender, bloodGroup);
        addPatient(patient);
        return patient;
    }

    /**
     * Adds a doctor account.
     *
     * @throws ValidationException when the doctor is null or the id is taken
     */
    public void addDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new ValidationException("a doctor is required");
        }
        requireFreeId(doctor.getId());
        users.add(doctor);
    }

    /**
     * Adds an administrator account.
     *
     * @throws ValidationException when the admin is null or the id is taken
     */
    public void addAdmin(Admin admin) {
        if (admin == null) {
            throw new ValidationException("an administrator is required");
        }
        requireFreeId(admin.getId());
        users.add(admin);
    }

    /**
     * Adds a patient account.
     *
     * @throws ValidationException when the patient is null or the id is taken
     */
    public void addPatient(Patient patient) {
        if (patient == null) {
            throw new ValidationException("a patient is required");
        }
        requireFreeId(patient.getId());
        users.add(patient);
    }

    /**
     * Removes an account. Scheduled appointments of that user are cancelled and the
     * slots they hold are released, so the timetable stays consistent.
     *
     * @return false when no account has that id
     * @throws ValidationException when the id belongs to the last administrator
     */
    public boolean removeUser(String id) {
        User user = findUserById(id);
        if (user == null) {
            return false;
        }
        if (user instanceof Admin && countAdmins() <= 1) {
            throw new ValidationException("the last administrator cannot be removed");
        }
        for (Appointment appointment : new ArrayList<>(appointments)) {
            if (appointment.isScheduled()
                    && (appointment.getPatient().equals(user) || appointment.getDoctor().equals(user))) {
                cancelAppointment(appointment);
            }
        }
        users.remove(user);
        return true;
    }

    public User findUserById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String key = id.trim();
        return users.stream().filter(user -> user.getId().equals(key)).findFirst().orElse(null);
    }

    /** Case-insensitive search over id and name. A blank query returns every account. */
    public List<User> searchUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.copyOf(users);
        }
        String needle = query.trim().toLowerCase();
        return users.stream()
                .filter(user -> user.getName().toLowerCase().contains(needle)
                        || user.getId().toLowerCase().contains(needle))
                .toList();
    }

    public List<Doctor> getAllDoctors() {
        return users.stream()
                .filter(Doctor.class::isInstance)
                .map(Doctor.class::cast)
                .toList();
    }

    public List<Patient> getAllPatients() {
        return users.stream()
                .filter(Patient.class::isInstance)
                .map(Patient.class::cast)
                .toList();
    }

    public List<Appointment> getAllAppointments() {
        return List.copyOf(appointments);
    }

    /** Appointments where this user is the patient or the doctor, oldest booking first. */
    public List<Appointment> getAppointmentsForUser(User user) {
        if (user == null) {
            return List.of();
        }
        return appointments.stream()
                .filter(appointment -> appointment.getDoctor().equals(user)
                        || appointment.getPatient().equals(user))
                .toList();
    }

    // ------------------------------------------------------------ appointments

    /**
     * Books a visit and raises the matching invoice.
     *
     * <p>The slot has to be open on that doctor and is consumed by the booking, the
     * date has to be today or later, and both accounts have to be registered.</p>
     *
     * @throws ValidationException when any of those rules is broken
     */
    public Appointment bookAppointment(Patient patient, Doctor doctor, String date, String slot) {
        requireRegistered(patient, "patient");
        requireRegistered(doctor, "doctor");
        LocalDate day = parseDate(date);
        if (day.isBefore(LocalDate.now(clock))) {
            throw new ValidationException("an appointment cannot be booked in the past");
        }
        if (slot == null || slot.isBlank()) {
            throw new ValidationException("choose a time slot");
        }
        String time = slot.trim();
        if (!doctor.hasSlot(time)) {
            throw new ValidationException("Dr. " + doctor.getName() + " has no open slot at " + time);
        }

        Appointment appointment = new Appointment("APP" + appointmentCounter++, patient, doctor,
                day.toString(), time);
        doctor.removeSlot(time);
        appointments.add(appointment);

        Invoice invoice = new Invoice("INV" + invoiceCounter++, appointment.getId(),
                doctor.getConsultationFee(), "Consultation with Dr. " + doctor.getName(),
                day.toString());
        patient.addInvoice(invoice);
        invoices.add(invoice);
        return appointment;
    }

    /**
     * Cancels a scheduled appointment, releases its slot and voids its unpaid invoice.
     *
     * @return false when the appointment was already completed or cancelled
     * @throws ValidationException when the appointment is unknown to this service
     */
    public boolean cancelAppointment(Appointment appointment) {
        Appointment known = requireAppointment(appointment);
        if (!known.isScheduled()) {
            return false;
        }
        known.cancel();
        known.getDoctor().addSlot(known.getTimeSlot());
        findInvoiceFor(known).filter(invoice -> !invoice.isPaid())
                .ifPresent(Invoice::voidInvoice);
        return true;
    }

    /**
     * Completes a scheduled appointment.
     *
     * @return false when the appointment was already completed or cancelled
     * @throws ValidationException when the appointment is unknown to this service
     */
    public boolean completeAppointment(Appointment appointment) {
        Appointment known = requireAppointment(appointment);
        if (!known.isScheduled()) {
            return false;
        }
        known.complete();
        return true;
    }

    /** The invoice raised for an appointment, if it belongs to this service. */
    public Optional<Invoice> findInvoiceFor(Appointment appointment) {
        if (appointment == null) {
            return Optional.empty();
        }
        return invoices.stream()
                .filter(invoice -> invoice.getAppointmentId().equals(appointment.getId()))
                .findFirst();
    }

    /**
     * Pays an invoice.
     *
     * @return false when it was already paid
     * @throws ValidationException when the invoice is unknown or was voided
     */
    public boolean payInvoice(Invoice invoice) {
        if (invoice == null) {
            throw new ValidationException("an invoice is required");
        }
        Invoice known = invoices.stream()
                .filter(candidate -> candidate.getId().equals(invoice.getId()))
                .findFirst()
                .orElseThrow(() -> new ValidationException("invoice " + invoice.getId() + " is unknown"));
        if (known.isVoided()) {
            throw new ValidationException("invoice " + known.getId() + " was voided and cannot be paid");
        }
        return known.pay();
    }

    // ------------------------------------------------------------- medical file

    /**
     * Writes a prescription for a registered patient.
     *
     * @throws ValidationException when either account is not registered or the input is incomplete
     */
    public Prescription addPrescription(Doctor doctor, Patient patient, String diagnosis,
                                        List<String> medicines, String notes) {
        requireRegistered(doctor, "doctor");
        requireRegistered(patient, "patient");
        if (medicines == null || medicines.isEmpty()) {
            throw new ValidationException("a prescription needs at least one medicine");
        }
        Prescription prescription = new Prescription(doctor, LocalDate.now(clock).toString(),
                diagnosis, medicines, notes);
        patient.addPrescription(prescription);
        return prescription;
    }

    /**
     * Replaces a patient's medical history.
     *
     * @throws ValidationException when the patient is not registered
     */
    public void updateMedicalHistory(Patient patient, String history) {
        requireRegistered(patient, "patient");
        patient.setMedicalHistory(history);
    }

    /** Splits a comma separated list of medicine names, dropping blanks and repeats. */
    public static List<String> parseMedicines(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                unique.add(trimmed);
            }
        }
        return List.copyOf(unique);
    }

    // -------------------------------------------------------------- statistics

    public int getDoctorCount() {
        return getAllDoctors().size();
    }

    public int getPatientCount() {
        return getAllPatients().size();
    }

    public int getAppointmentCount() {
        return appointments.size();
    }

    public int getScheduledAppointmentCount() {
        return (int) appointments.stream().filter(Appointment::isScheduled).count();
    }

    /** Total of every invoice that has been paid. */
    public double getPaidRevenue() {
        return invoices.stream().filter(Invoice::isPaid).mapToDouble(Invoice::getAmount).sum();
    }

    // ---------------------------------------------------------------- internal

    private void requireFreeId(String id) {
        if (findUserById(id) != null) {
            throw new ValidationException("a user with id " + id.trim() + " already exists");
        }
    }

    private void requireRegistered(User user, String label) {
        if (user == null) {
            throw new ValidationException("a " + label + " is required");
        }
        if (!users.contains(user)) {
            throw new ValidationException("this " + label + " is not registered");
        }
    }

    private Appointment requireAppointment(Appointment appointment) {
        if (appointment == null || !appointments.contains(appointment)) {
            throw new ValidationException("this appointment is not registered");
        }
        return appointment;
    }

    private LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) {
            throw new ValidationException("choose a date for the appointment");
        }
        try {
            return LocalDate.parse(date.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidationException("the date must be written as yyyy-mm-dd");
        }
    }

    private int countAdmins() {
        return (int) users.stream().filter(Admin.class::isInstance).count();
    }

    private void seedDemoData() {
        users.add(new Admin("admin", "System Administrator", "admin123"));

        Doctor cardiology = new Doctor("doc1", "Sarah Smith", "pass", "Cardiology", 150.0);
        cardiology.addSlot("09:00 AM");
        cardiology.addSlot("10:00 AM");
        cardiology.addSlot("11:00 AM");
        Doctor neurology = new Doctor("doc2", "Ahmed Hassan", "pass", "Neurology", 200.0);
        neurology.addSlot("10:00 AM");
        neurology.addSlot("01:00 PM");
        Doctor pediatrics = new Doctor("doc3", "Maria Garcia", "pass", "Pediatrics", 120.0);
        pediatrics.addSlot("09:00 AM");
        pediatrics.addSlot("04:00 PM");
        users.add(cardiology);
        users.add(neurology);
        users.add(pediatrics);

        Patient first = new Patient("pat1", "John Doe", "pass", 35, "Male", "O+");
        first.setMedicalHistory("Mild asthma. Allergic to penicillin.");
        Patient second = new Patient("pat2", "Jane Wilson", "pass", 28, "Female", "A-");
        second.setMedicalHistory("No known allergies. Regular checkups.");
        users.add(first);
        users.add(second);
    }
}
