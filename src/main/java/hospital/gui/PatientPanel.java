package hospital.gui;

import hospital.models.Appointment;
import hospital.models.Doctor;
import hospital.models.Invoice;
import hospital.models.Patient;
import hospital.models.Prescription;
import hospital.services.HospitalService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;

/** Patient pages: the medical file, booking, prescriptions and invoices. */
public class PatientPanel {

    private final HospitalAppPanel app;
    private final JPanel content;
    private final HospitalService service;
    private final Patient patient;

    public PatientPanel(HospitalAppPanel app, JPanel content, HospitalService service, Patient patient) {
        this.app = app;
        this.content = content;
        this.service = service;
        this.patient = patient;
    }

    public String[] getMenuLabels() {
        return new String[]{"My Records", "Book Appointment", "Prescriptions", "Invoices"};
    }

    public Runnable[] getActions() {
        return new Runnable[]{this::showRecords, this::showBooking,
                this::showPrescriptions, this::showInvoices};
    }

    public void showRecords() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("My Medical Records", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(16));

        JPanel info = Theme.card();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = Theme.label(patient.getName(), Theme.FONT_H2, Theme.CYAN);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(name);
        info.add(Box.createVerticalStrut(8));
        info.add(Theme.infoRow("Age", String.valueOf(patient.getAge()), Theme.TEXT_WHITE));
        info.add(Theme.infoRow("Gender", patient.getGender(), Theme.TEXT_WHITE));
        info.add(Theme.infoRow("Blood Group", patient.getBloodGroup(), Theme.ORANGE));
        info.add(Box.createVerticalStrut(10));

        JLabel historyTitle = Theme.label("Medical History", Theme.FONT_TINY, Theme.TEXT_DIM);
        historyTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(historyTitle);
        info.add(Box.createVerticalStrut(4));

        JTextArea history = new JTextArea(patient.getMedicalHistory());
        history.setEditable(false);
        history.setLineWrap(true);
        history.setWrapStyleWord(true);
        history.setOpaque(false);
        history.setForeground(Theme.TEXT_LIGHT);
        history.setFont(Theme.FONT_BODY);
        history.setAlignmentX(Component.LEFT_ALIGNMENT);
        history.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        info.add(history);
        content.add(info);
        content.add(Box.createVerticalStrut(14));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(Theme.statCard("Appointments",
                String.valueOf(service.getAppointmentsForUser(patient).size()), Theme.BLUE));
        row.add(Theme.statCard("Prescriptions",
                String.valueOf(patient.getPrescriptions().size()), Theme.GREEN));
        row.add(Theme.statCard("Outstanding",
                String.format("%.2f", patient.getOutstanding()), Theme.ORANGE));
        content.add(row);
        done();
    }

    public void showBooking() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("Book an Appointment", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(6));
        content.add(Theme.label("Only the slots a doctor still has open are listed",
                Theme.FONT_SMALL, Theme.TEXT_DIM));
        content.add(Box.createVerticalStrut(16));

        lbl("Select Doctor");
        List<Doctor> doctors = service.getAllDoctors();
        JComboBox<Doctor> doctorBox = Theme.makeComboBox(doctors.toArray(new Doctor[0]));
        doctorBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(doctorBox);
        content.add(Box.createVerticalStrut(12));

        lbl("Date (yyyy-mm-dd)");
        JTextField dateField = Theme.makeField("2026-12-08");
        dateField.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateField.setText(LocalDate.now().toString());
        content.add(dateField);
        content.add(Box.createVerticalStrut(12));

        lbl("Select Time Slot");
        JComboBox<String> slotBox = Theme.makeComboBox(new String[]{});
        slotBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(slotBox);
        content.add(Box.createVerticalStrut(10));

        JLabel fee = Theme.label("", Theme.FONT_BODY, Theme.ORANGE);
        fee.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(fee);
        content.add(Box.createVerticalStrut(16));

        Runnable refresh = () -> {
            slotBox.removeAllItems();
            Doctor doctor = (Doctor) doctorBox.getSelectedItem();
            if (doctor != null) {
                for (String slot : doctor.getAvailableSlots()) {
                    slotBox.addItem(slot);
                }
                fee.setText(String.format("Consultation fee: %.2f", doctor.getConsultationFee()));
            }
        };
        doctorBox.addActionListener(e -> refresh.run());
        refresh.run();

        JButton book = Theme.makeButton("Confirm Booking", Theme.BLUE);
        book.setAlignmentX(Component.LEFT_ALIGNMENT);
        book.addActionListener(e -> {
            Doctor doctor = (Doctor) doctorBox.getSelectedItem();
            String slot = (String) slotBox.getSelectedItem();
            try {
                Appointment appointment = service.bookAppointment(patient, doctor,
                        dateField.getText(), slot);
                info("Booked with Dr. " + appointment.getDoctor().getName()
                        + " on " + appointment.getDate() + " at " + appointment.getTimeSlot()
                        + "\nAn invoice was added to your account.");
                showBooking();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                error(ex.getMessage());
                refresh.run();
            }
        });
        content.add(book);
        done();
    }

    public void showPrescriptions() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("My Prescriptions", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(16));

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        list.setAlignmentX(Component.LEFT_ALIGNMENT);

        List<Prescription> prescriptions = patient.getPrescriptions();
        if (prescriptions.isEmpty()) {
            list.add(emptyCard("No prescriptions on record", "A doctor adds one after a visit."));
        }
        for (Prescription prescription : prescriptions) {
            JPanel card = Theme.card();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setBorder(new EmptyBorder(14, 18, 14, 18));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(Theme.label("Dr. " + prescription.getDoctor().getName(), Theme.FONT_BODY, Theme.CYAN),
                    BorderLayout.WEST);
            top.add(Theme.label(prescription.getDate(), Theme.FONT_SMALL, Theme.TEXT_DIM),
                    BorderLayout.EAST);
            card.add(top);
            card.add(Box.createVerticalStrut(4));
            card.add(Theme.label("Diagnosis: " + prescription.getDiagnosis(),
                    Theme.FONT_SMALL, Theme.ORANGE));
            card.add(Theme.label("Medicines: " + String.join(", ", prescription.getMedicines()),
                    Theme.FONT_SMALL, Theme.TEXT_LIGHT));
            if (!prescription.getNotes().isEmpty()) {
                card.add(Theme.label("Notes: " + prescription.getNotes(), Theme.FONT_TINY, Theme.TEXT_DIM));
            }
            list.add(card);
            list.add(Box.createVerticalStrut(5));
        }
        content.add(Theme.darkScroll(list));
        done();
    }

    public void showInvoices() {
        reset();
        content.setLayout(new BorderLayout(0, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.label("My Invoices", Theme.FONT_TITLE, Theme.TEXT_WHITE), BorderLayout.WEST);
        header.add(Theme.label(String.format("Billed %.2f   Paid %.2f   Outstanding %.2f",
                patient.getTotalBilled(), patient.getTotalPaid(), patient.getOutstanding()),
                Theme.FONT_SMALL, Theme.ORANGE), BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);

        List<Invoice> invoices = patient.getInvoices();
        if (invoices.isEmpty()) {
            list.add(emptyCard("No invoices yet", "An invoice is raised when you book."));
        }
        for (Invoice invoice : invoices) {
            JPanel card = Theme.card();
            card.setLayout(new BoxLayout(card, BoxLayout.X_AXIS));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setBorder(new EmptyBorder(12, 18, 12, 18));
            card.add(Theme.label(invoice.getId(), Theme.FONT_SMALL, Theme.TEXT_DIM));
            card.add(Box.createHorizontalStrut(14));
            card.add(Theme.label(invoice.getDescription(), Theme.FONT_BODY, Theme.TEXT_WHITE));
            card.add(Box.createHorizontalGlue());
            card.add(Theme.label(String.format("%.2f", invoice.getAmount()), Theme.FONT_BODY,
                    invoice.isVoided() ? Theme.TEXT_DIM : Theme.GREEN));
            card.add(Box.createHorizontalStrut(14));

            if (invoice.isPaid()) {
                card.add(Theme.label("PAID", Theme.FONT_TINY, Theme.GREEN));
            } else if (invoice.isVoided()) {
                card.add(Theme.label("VOID", Theme.FONT_TINY, Theme.TEXT_DIM));
            } else {
                JButton pay = Theme.makeButton("Pay Now", Theme.BLUE);
                pay.setPreferredSize(new Dimension(90, 28));
                pay.addActionListener(e -> {
                    try {
                        service.payInvoice(invoice);
                        info("Invoice " + invoice.getId() + " paid.");
                        showInvoices();
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        error(ex.getMessage());
                    }
                });
                card.add(pay);
            }
            list.add(card);
            list.add(Box.createVerticalStrut(5));
        }
        content.add(Theme.darkScroll(list), BorderLayout.CENTER);
        done();
    }

    private JPanel emptyCard(String title, String hint) {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Theme.label(title, Theme.FONT_BODY, Theme.TEXT_LIGHT));
        card.add(Theme.label(hint, Theme.FONT_SMALL, Theme.TEXT_DIM));
        return card;
    }

    private void reset() {
        content.removeAll();
    }

    private void done() {
        content.revalidate();
        content.repaint();
    }

    private void lbl(String text) {
        JLabel label = Theme.label(text, Theme.FONT_SMALL, Theme.TEXT_DIM);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(label);
        content.add(Box.createVerticalStrut(4));
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(app, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(app, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
