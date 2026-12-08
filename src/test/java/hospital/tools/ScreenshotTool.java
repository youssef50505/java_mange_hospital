package hospital.tools;

import hospital.config.AppConfig;
import hospital.gui.HospitalAppPanel;
import hospital.gui.HospitalGUI;
import hospital.models.Appointment;
import hospital.models.Doctor;
import hospital.models.Patient;
import hospital.services.HospitalService;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Renders the real screens to PNG files, for the README and for checking a layout change.
 *
 * <p>It needs a display. On a machine without one, run it under a virtual screen:</p>
 * <pre>
 * xvfb-run -s "-screen 0 1280x800x24" java -cp target/classes:target/test-classes \
 *     hospital.tools.ScreenshotTool docs/screenshots
 * </pre>
 */
public final class ScreenshotTool {

    private ScreenshotTool() {
    }

    public static void main(String[] args) throws Exception {
        File directory = new File(args.length > 0 ? args[0] : "docs/screenshots");
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IllegalStateException("cannot create " + directory);
        }
        HospitalService service = demoService();
        HospitalGUI[] holder = new HospitalGUI[1];

        SwingUtilities.invokeAndWait(() -> {
            holder[0] = new HospitalGUI(service, AppConfig.from(Map.of()));
            holder[0].setVisible(true);
        });
        HospitalGUI frame = holder[0];
        HospitalAppPanel app = frame.getAppPanel();
        Thread.sleep(800);

        shot(frame, new File(directory, "01-login.png"));

        signIn(app, "admin", "admin123");
        shot(frame, new File(directory, "02-admin-dashboard.png"));
        openMenu(app, 1);
        shot(frame, new File(directory, "03-admin-add-doctor.png"));
        openMenu(app, 3);
        shot(frame, new File(directory, "04-admin-manage-users.png"));

        signIn(app, "doc1", "pass");
        shot(frame, new File(directory, "05-doctor-appointments.png"));
        openMenu(app, 1);
        shot(frame, new File(directory, "06-doctor-prescribe.png"));

        signIn(app, "pat1", "pass");
        shot(frame, new File(directory, "07-patient-records.png"));
        openMenu(app, 1);
        shot(frame, new File(directory, "08-patient-booking.png"));
        openMenu(app, 3);
        shot(frame, new File(directory, "09-patient-invoices.png"));

        SwingUtilities.invokeAndWait(frame::dispose);
        System.out.println("screenshots written to " + directory.getAbsolutePath());
    }

    /** A service with a little activity, so the screens are not empty. */
    private static HospitalService demoService() {
        HospitalService service = new HospitalService();
        Doctor doctor = (Doctor) service.findUserById("doc1");
        Doctor secondDoctor = (Doctor) service.findUserById("doc2");
        Patient first = (Patient) service.findUserById("pat1");
        Patient second = (Patient) service.findUserById("pat2");
        String today = LocalDate.now().toString();

        Appointment firstVisit = service.bookAppointment(first, doctor, today, "09:00 AM");
        service.bookAppointment(first, doctor, today, "11:00 AM");
        service.bookAppointment(second, (Doctor) service.findUserById("doc3"), today, "09:00 AM");
        Appointment cancelled = service.bookAppointment(first, secondDoctor, today, "10:00 AM");
        service.cancelAppointment(cancelled);
        service.payInvoice(service.findInvoiceFor(firstVisit).orElseThrow());
        service.addPrescription(doctor, first, "Seasonal flu",
                List.of("Paracetamol 500 mg", "Vitamin C"), "Rest for three days and drink water.");
        return service;
    }

    private static void signIn(HospitalAppPanel app, String id, String password) throws Exception {
        SwingUtilities.invokeAndWait(() -> app.submitLogin(id, password));
        Thread.sleep(500);
    }

    private static void openMenu(HospitalAppPanel app, int index) throws Exception {
        SwingUtilities.invokeAndWait(() -> app.selectMenu(index));
        Thread.sleep(500);
    }

    private static void shot(Frame frame, File file) throws Exception {
        Thread.sleep(300);
        Rectangle bounds = frame.getBounds();
        BufferedImage image = new Robot().createScreenCapture(bounds);
        ImageIO.write(image, "png", file);
        System.out.println("wrote " + file.getName() + " " + image.getWidth() + "x" + image.getHeight());
    }
}
