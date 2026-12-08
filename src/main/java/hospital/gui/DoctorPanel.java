package hospital.gui;

import hospital.models.Appointment;
import hospital.models.Doctor;
import hospital.models.Patient;
import hospital.services.HospitalService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

/** Doctor pages: the day's appointments, prescribing, updating records and the profile. */
public class DoctorPanel {

    private final HospitalAppPanel app;
    private final JPanel content;
    private final HospitalService service;
    private final Doctor doctor;

    public DoctorPanel(HospitalAppPanel app, JPanel content, HospitalService service, Doctor doctor) {
        this.app = app;
        this.content = content;
        this.service = service;
        this.doctor = doctor;
    }

    public String[] getMenuLabels() {
        return new String[]{"Appointments", "Prescribe", "Update Records", "My Profile"};
    }

    public Runnable[] getActions() {
        return new Runnable[]{this::showAppointments, this::showPrescribe,
                this::showUpdateRecords, this::showProfile};
    }

    public void showAppointments() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("My Appointments", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(6));
        content.add(Theme.label("Complete a visit when it is done, cancel it to release the slot",
                Theme.FONT_SMALL, Theme.TEXT_DIM));
        content.add(Box.createVerticalStrut(16));

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        list.setAlignmentX(Component.LEFT_ALIGNMENT);

        List<Appointment> appointments = service.getAppointmentsForUser(doctor);
        if (appointments.isEmpty()) {
            JPanel empty = Theme.card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            empty.add(Theme.label("No appointments yet", Theme.FONT_BODY, Theme.TEXT_LIGHT));
            empty.add(Box.createVerticalStrut(4));
            empty.add(Theme.label("Patients book from their own page.", Theme.FONT_SMALL, Theme.TEXT_DIM));
            list.add(empty);
        }
        for (Appointment appointment : appointments) {
            JPanel row = Theme.card();
            row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(new EmptyBorder(14, 18, 14, 18));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(Theme.label(appointment.getPatient().getName(), Theme.FONT_BODY, Theme.TEXT_WHITE),
                    BorderLayout.WEST);
            top.add(Theme.label(appointment.getStatus().toString(), Theme.FONT_TINY,
                    statusColor(appointment)), BorderLayout.EAST);
            row.add(top);
            row.add(Box.createVerticalStrut(4));
            JLabel when = Theme.label(appointment.getDate() + " at " + appointment.getTimeSlot()
                    + "   Blood: " + appointment.getPatient().getBloodGroup(),
                    Theme.FONT_SMALL, Theme.TEXT_DIM);
            when.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.add(when);

            if (appointment.isScheduled()) {
                JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                buttons.setOpaque(false);
                JButton complete = Theme.makeButton("Complete", Theme.GREEN);
                complete.setPreferredSize(new Dimension(100, 30));
                complete.addActionListener(e -> {
                    service.completeAppointment(appointment);
                    showAppointments();
                });
                JButton cancel = Theme.makeButton("Cancel", Theme.RED);
                cancel.setPreferredSize(new Dimension(100, 30));
                cancel.addActionListener(e -> {
                    service.cancelAppointment(appointment);
                    showAppointments();
                });
                buttons.add(complete);
                buttons.add(cancel);
                row.add(Box.createVerticalStrut(8));
                row.add(buttons);
            }
            list.add(row);
            list.add(Box.createVerticalStrut(5));
        }
        content.add(Theme.darkScroll(list));
        done();
    }

    public void showPrescribe() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("Prescribe Medicine", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(6));
        content.add(Theme.label("Separate medicines with commas", Theme.FONT_SMALL, Theme.TEXT_DIM));
        content.add(Box.createVerticalStrut(16));

        lbl("Select Patient");
        JComboBox<Patient> patientBox = Theme.makeComboBox(
                service.getAllPatients().toArray(new Patient[0]));
        patientBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(patientBox);
        content.add(Box.createVerticalStrut(12));

        JTextField diagnosisField = field("Diagnosis");
        JTextField medicinesField = field("Medicines (comma separated)");
        JTextField notesField = field("Notes (optional)");

        JButton submit = Theme.makeButton("Submit Prescription", Theme.GREEN);
        submit.setAlignmentX(Component.LEFT_ALIGNMENT);
        submit.addActionListener(e -> {
            Patient patient = (Patient) patientBox.getSelectedItem();
            try {
                List<String> medicines = HospitalService.parseMedicines(medicinesField.getText());
                service.addPrescription(doctor, patient,
                        diagnosisField.getText(), medicines, notesField.getText());
                info("Prescription added for " + patient.getName());
                diagnosisField.setText("");
                medicinesField.setText("");
                notesField.setText("");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                error(ex.getMessage());
            }
        });
        content.add(submit);
        done();
    }

    public void showUpdateRecords() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("Update Medical Records", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(16));

        lbl("Select Patient");
        List<Patient> patients = service.getAllPatients();
        JComboBox<Patient> patientBox = Theme.makeComboBox(patients.toArray(new Patient[0]));
        patientBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(patientBox);
        content.add(Box.createVerticalStrut(12));

        lbl("Medical History");
        JTextArea historyArea = new JTextArea();
        historyArea.setFont(Theme.FONT_BODY);
        historyArea.setBackground(Theme.BG_INPUT);
        historyArea.setForeground(Theme.TEXT_WHITE);
        historyArea.setCaretColor(Theme.BLUE);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        historyArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = Theme.darkScroll(historyArea);
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        content.add(scroll);
        content.add(Box.createVerticalStrut(20));

        patientBox.addActionListener(e -> {
            Patient patient = (Patient) patientBox.getSelectedItem();
            if (patient != null) {
                historyArea.setText(patient.getMedicalHistory());
            }
        });
        if (!patients.isEmpty()) {
            historyArea.setText(patients.get(0).getMedicalHistory());
        }

        JButton save = Theme.makeButton("Save Records", Theme.GREEN);
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.addActionListener(e -> {
            Patient patient = (Patient) patientBox.getSelectedItem();
            try {
                service.updateMedicalHistory(patient, historyArea.getText());
                info("Medical records updated for " + patient.getName());
            } catch (IllegalArgumentException | IllegalStateException ex) {
                error(ex.getMessage());
            }
        });
        content.add(save);
        done();
    }

    public void showProfile() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("My Profile", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(20));

        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Theme.label("Dr. " + doctor.getName(), Theme.FONT_H2, Theme.CYAN));
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.infoRow("Specialization", doctor.getSpecialization(), Theme.TEXT_WHITE));
        card.add(Theme.infoRow("Consultation Fee",
                String.format("%.2f", doctor.getConsultationFee()), Theme.GREEN));
        card.add(Theme.infoRow("Open Slots", String.valueOf(doctor.getAvailableSlots().size()),
                Theme.ORANGE));
        card.add(Theme.infoRow("Appointments",
                String.valueOf(service.getAppointmentsForUser(doctor).size()), Theme.BLUE));
        card.add(Theme.infoRow("User ID", doctor.getId(), Theme.TEXT_DIM));
        content.add(card);
        done();
    }

    private Color statusColor(Appointment appointment) {
        return switch (appointment.getStatus()) {
            case SCHEDULED -> Theme.ORANGE;
            case COMPLETED -> Theme.GREEN;
            case CANCELLED -> Theme.RED;
        };
    }

    private void reset() {
        content.removeAll();
    }

    private void done() {
        content.revalidate();
        content.repaint();
    }

    private JTextField field(String label) {
        lbl(label);
        JTextField field = Theme.makeField("Enter " + label.toLowerCase());
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(field);
        content.add(Box.createVerticalStrut(12));
        return field;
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
