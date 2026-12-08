package hospital;

import hospital.config.AppConfig;
import hospital.gui.HospitalGUI;
import hospital.models.Appointment;
import hospital.models.Doctor;
import hospital.models.Invoice;
import hospital.models.Patient;
import hospital.services.HospitalService;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.time.LocalDate;

/**
 * Entry point.
 *
 * <p>With no arguments it opens the desktop window. {@code --selftest} runs the core
 * end to end without a display, which is how continuous integration checks that the
 * packaged jar really works.</p>
 */
public final class App {

    public static final String NAME = "MedCore";

    private App() {
    }

    public static void main(String[] args) {
        String command = args.length == 0 ? "" : args[0];
        try {
            switch (command) {
                case "--version", "-v" -> System.out.println(NAME + " " + version());
                case "--selftest" -> selfTest(AppConfig.fromEnvironment());
                case "--help", "-h" -> printUsage();
                default -> launch();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.err.println("Startup failed: " + ex.getMessage());
            System.exit(2);
        }
    }

    /** The version from the jar manifest, or "development" when run from classes. */
    public static String version() {
        String version = App.class.getPackage() == null ? null
                : App.class.getPackage().getImplementationVersion();
        return version == null ? "development" : version;
    }

    private static void launch() {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("No display is available, so the window cannot open.");
            System.err.println("Run with --selftest to check the installation without a display.");
            System.exit(2);
        }
        AppConfig config = AppConfig.fromEnvironment();
        HospitalService service = new HospitalService(config.demoData());
        SwingUtilities.invokeLater(() -> new HospitalGUI(service, config).setVisible(true));
    }

    /** Runs the main flow of the core without a display and prints what happened. */
    static void selfTest(AppConfig config) {
        HospitalService service = new HospitalService(config.demoData());
        System.out.println(NAME + " " + version() + " self-test");
        System.out.println("demo data: " + config.demoData());

        Doctor doctor;
        Patient patient;
        if (service.getAllDoctors().isEmpty() || service.getAllPatients().isEmpty()) {
            doctor = service.registerDoctor("doc-selftest", "Self Test Doctor",
                    config.defaultPassword(), "General Medicine", 100.0);
            patient = service.registerPatient("pat-selftest", "Self Test Patient",
                    config.defaultPassword(), 30, "Male", "O+");
            System.out.println("registered " + doctor.getId() + " and " + patient.getId());
        } else {
            doctor = service.getAllDoctors().get(0);
            patient = service.getAllPatients().get(0);
        }

        String date = LocalDate.now().toString();
        String slot = doctor.getAvailableSlots().get(0);
        Appointment appointment = service.bookAppointment(patient, doctor, date, slot);
        System.out.println("booked " + appointment.getId() + " with Dr. "
                + appointment.getDoctor().getName() + " on " + date + " at " + slot);

        Invoice invoice = service.findInvoiceFor(appointment).orElseThrow();
        System.out.println("invoice " + invoice.getId() + " for "
                + String.format("%.2f", invoice.getAmount()));
        service.payInvoice(invoice);
        service.completeAppointment(appointment);
        System.out.println("appointment " + appointment.getId() + " is " + appointment.getStatus());
        System.out.println("invoice " + invoice.getId() + " is " + invoice.getStatusLabel());
        System.out.println("counts doctors=" + service.getDoctorCount()
                + " patients=" + service.getPatientCount()
                + " appointments=" + service.getAppointmentCount()
                + " scheduled=" + service.getScheduledAppointmentCount());
        System.out.println("self-test passed");
    }

    private static void printUsage() {
        System.out.println(NAME + " " + version());
        System.out.println("Usage: java -jar medcore.jar [command]");
        System.out.println("  (no command)  open the desktop window");
        System.out.println("  --selftest    run the core end to end without a display");
        System.out.println("  --version     print the version");
        System.out.println("  --help        print this text");
    }
}
