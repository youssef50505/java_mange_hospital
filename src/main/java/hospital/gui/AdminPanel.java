package hospital.gui;

import hospital.models.Doctor;
import hospital.models.User;
import hospital.services.HospitalService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

/** Administrator pages: overview, registering staff and patients, and managing accounts. */
public class AdminPanel {

    private final HospitalAppPanel app;
    private final JPanel content;
    private final HospitalService service;

    public AdminPanel(HospitalAppPanel app, JPanel content, HospitalService service) {
        this.app = app;
        this.content = content;
        this.service = service;
    }

    public String[] getMenuLabels() {
        return new String[]{"Dashboard", "Add Doctor", "Add Patient", "Manage Users"};
    }

    public Runnable[] getActions() {
        return new Runnable[]{this::showDashboard, this::showAddDoctor,
                this::showAddPatient, this::showManageUsers};
    }

    public void showDashboard() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("Dashboard", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(6));
        content.add(Theme.label("System overview at a glance", Theme.FONT_SMALL, Theme.TEXT_DIM));
        content.add(Box.createVerticalStrut(20));

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        stats.add(Theme.statCard("Doctors", String.valueOf(service.getDoctorCount()), Theme.BLUE));
        stats.add(Theme.statCard("Patients", String.valueOf(service.getPatientCount()), Theme.GREEN));
        stats.add(Theme.statCard("Appointments", String.valueOf(service.getAppointmentCount()), Theme.ORANGE));
        stats.add(Theme.statCard("Scheduled", String.valueOf(service.getScheduledAppointmentCount()), Theme.CYAN));
        content.add(stats);
        content.add(Box.createVerticalStrut(24));

        content.add(Theme.label("Registered Doctors", Theme.FONT_H2, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(10));

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        list.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (Doctor doctor : service.getAllDoctors()) {
            JPanel row = Theme.card();
            row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(new EmptyBorder(12, 16, 12, 16));
            row.add(Theme.label("Dr. " + doctor.getName(), Theme.FONT_BODY, Theme.TEXT_WHITE));
            row.add(Box.createHorizontalGlue());
            row.add(Theme.label(doctor.getSpecialization(), Theme.FONT_SMALL, Theme.CYAN));
            row.add(Box.createHorizontalStrut(18));
            row.add(Theme.label(String.format("%.2f", doctor.getConsultationFee()),
                    Theme.FONT_SMALL, Theme.GREEN));
            row.add(Box.createHorizontalStrut(18));
            row.add(Theme.label(doctor.getAvailableSlots().size() + " open slots",
                    Theme.FONT_SMALL, Theme.TEXT_DIM));
            list.add(row);
            list.add(Box.createVerticalStrut(4));
        }
        content.add(Theme.darkScroll(list));
        done();
    }

    public void showAddDoctor() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("Register New Doctor", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(6));
        content.add(Theme.label("The new account starts with the standard six open slots",
                Theme.FONT_SMALL, Theme.TEXT_DIM));
        content.add(Box.createVerticalStrut(16));

        JTextField idField = field("Doctor ID");
        JTextField nameField = field("Full Name");
        JTextField specializationField = field("Specialization");
        JTextField feeField = field("Consultation Fee");

        JButton save = Theme.makeButton("Register Doctor", Theme.GREEN);
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.addActionListener(e -> {
            try {
                String feeText = feeField.getText().trim();
                if (feeText.isEmpty()) {
                    throw new IllegalArgumentException("All fields are required.");
                }
                double fee;
                try {
                    fee = Double.parseDouble(feeText);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("The fee must be a number.");
                }
                Doctor doctor = service.registerDoctor(idField.getText(), nameField.getText(),
                        app.getDefaultPassword(), specializationField.getText(), fee);
                info("Dr. " + doctor.getName() + " registered.\nPassword: " + app.getDefaultPassword());
                clear(idField, nameField, specializationField, feeField);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                error(ex.getMessage());
            }
        });
        content.add(save);
        done();
    }

    public void showAddPatient() {
        reset();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Theme.label("Register New Patient", Theme.FONT_TITLE, Theme.TEXT_WHITE));
        content.add(Box.createVerticalStrut(6));
        content.add(Theme.label("Age, gender and blood group are checked before the account is created",
                Theme.FONT_SMALL, Theme.TEXT_DIM));
        content.add(Box.createVerticalStrut(16));

        JTextField idField = field("Patient ID");
        JTextField nameField = field("Full Name");
        JTextField ageField = field("Age");

        lbl("Gender");
        JComboBox<String> genderBox = Theme.makeComboBox(new String[]{"Male", "Female"});
        genderBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(genderBox);
        content.add(Box.createVerticalStrut(12));

        lbl("Blood Group");
        JComboBox<String> bloodBox = Theme.makeComboBox(
                new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        bloodBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(bloodBox);
        content.add(Box.createVerticalStrut(16));

        JButton save = Theme.makeButton("Register Patient", Theme.GREEN);
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.addActionListener(e -> {
            try {
                String ageText = ageField.getText().trim();
                if (ageText.isEmpty()) {
                    throw new IllegalArgumentException("All fields are required.");
                }
                int age;
                try {
                    age = Integer.parseInt(ageText);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("The age must be a whole number.");
                }
                var patient = service.registerPatient(idField.getText(), nameField.getText(),
                        app.getDefaultPassword(), age, (String) genderBox.getSelectedItem(),
                        (String) bloodBox.getSelectedItem());
                info(patient.getName() + " registered.\nPassword: " + app.getDefaultPassword());
                clear(idField, nameField, ageField);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                error(ex.getMessage());
            }
        });
        content.add(save);
        done();
    }

    public void showManageUsers() {
        reset();
        content.setLayout(new BorderLayout(0, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.label("Manage Users", Theme.FONT_TITLE, Theme.TEXT_WHITE), BorderLayout.WEST);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchBar.setOpaque(false);
        JTextField searchField = Theme.makeField("Search id or name");
        searchField.setPreferredSize(new Dimension(200, 38));
        JButton searchButton = Theme.makeButton("Search", Theme.BLUE);
        searchButton.setPreferredSize(new Dimension(100, 38));
        searchBar.add(searchField);
        searchBar.add(searchButton);
        header.add(searchBar, BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);

        Runnable loadUsers = () -> {
            list.removeAll();
            List<User> found = service.searchUsers(searchField.getText());
            if (found.isEmpty()) {
                list.add(Theme.label("No users match that search.", Theme.FONT_BODY, Theme.TEXT_DIM));
            }
            for (User user : found) {
                JPanel card = Theme.card();
                card.setLayout(new BoxLayout(card, BoxLayout.X_AXIS));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.setBorder(new EmptyBorder(10, 16, 10, 16));
                card.add(Theme.label(user.getId(), Theme.FONT_SMALL, Theme.TEXT_DIM));
                card.add(Box.createHorizontalStrut(14));
                card.add(Theme.label(user.getName(), Theme.FONT_BODY, Theme.TEXT_WHITE));
                card.add(Box.createHorizontalStrut(14));
                card.add(Theme.label(user.getRole().toUpperCase(), Theme.FONT_TINY, Theme.CYAN));
                card.add(Box.createHorizontalGlue());
                if ("Admin".equals(user.getRole())) {
                    card.add(Theme.label("protected", Theme.FONT_TINY, Theme.TEXT_DIM));
                } else {
                    JButton delete = Theme.makeButton("Delete", Theme.RED);
                    delete.setPreferredSize(new Dimension(90, 30));
                    delete.addActionListener(e -> {
                        int answer = JOptionPane.showConfirmDialog(app,
                                "Delete " + user.getName() + "?\nScheduled appointments are cancelled.",
                                "Confirm delete", JOptionPane.YES_NO_OPTION);
                        if (answer == JOptionPane.YES_OPTION) {
                            try {
                                service.removeUser(user.getId());
                                searchButton.doClick();
                            } catch (IllegalArgumentException | IllegalStateException ex) {
                                error(ex.getMessage());
                            }
                        }
                    });
                    card.add(delete);
                }
                list.add(card);
                list.add(Box.createVerticalStrut(5));
            }
            list.revalidate();
            list.repaint();
        };

        searchButton.addActionListener(e -> loadUsers.run());
        loadUsers.run();

        content.add(Theme.darkScroll(list), BorderLayout.CENTER);
        done();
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

    private void clear(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(app, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(app, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
