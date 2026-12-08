package hospital.gui;

import hospital.config.AppConfig;
import hospital.models.Admin;
import hospital.models.Doctor;
import hospital.models.Patient;
import hospital.models.User;
import hospital.services.HospitalService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * The whole window content: the login card and, after a successful sign in, the
 * sidebar shell with the page of the signed in role.
 *
 * <p>It is a plain panel and not a window, so the same screens can be built, driven
 * and photographed without opening a window on a desktop.</p>
 */
public class HospitalAppPanel extends JPanel {

    private final HospitalService service;
    private final AppConfig config;
    private final List<JButton> menuButtons = new ArrayList<>();
    private Runnable[] menuActions = new Runnable[0];
    private JPanel contentArea;
    private JLabel loginError;
    private JTextField idField;
    private JPasswordField passwordField;
    private User currentUser;

    public HospitalAppPanel(HospitalService service, AppConfig config) {
        this.service = service;
        this.config = config;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARK);
        showLogin();
    }

    public HospitalService getService() {
        return service;
    }

    public String getDefaultPassword() {
        return config.defaultPassword();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isSignedIn() {
        return currentUser != null;
    }

    public int getMenuCount() {
        return menuButtons.size();
    }

    public JPanel getContentArea() {
        return contentArea;
    }

    /** Builds the login card. */
    public final void showLogin() {
        currentUser = null;
        contentArea = null;
        menuButtons.clear();
        menuActions = new Runnable[0];

        JPanel background = Theme.gradientPanel(new Color(8, 8, 18), new Color(18, 24, 52));
        background.setLayout(new GridBagLayout());

        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(380, 470));
        card.setBorder(new EmptyBorder(32, 42, 32, 42));

        JComponent mark = Theme.logo(56);
        mark.setAlignmentX(CENTER_ALIGNMENT);
        JLabel title = Theme.label("MedCore", Theme.FONT_TITLE, Theme.TEXT_WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel subtitle = Theme.label("Hospital Management System", Theme.FONT_TINY, Theme.TEXT_DIM);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        card.add(mark);
        card.add(Box.createVerticalStrut(10));
        card.add(title);
        card.add(Box.createVerticalStrut(2));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(26));

        card.add(centeredLabel("USER ID"));
        card.add(Box.createVerticalStrut(4));
        idField = Theme.makeField("admin, doc1, pat1");
        idField.setAlignmentX(CENTER_ALIGNMENT);
        card.add(idField);
        card.add(Box.createVerticalStrut(14));

        card.add(centeredLabel("PASSWORD"));
        card.add(Box.createVerticalStrut(4));
        passwordField = Theme.makePassField("Enter password");
        passwordField.setAlignmentX(CENTER_ALIGNMENT);
        card.add(passwordField);
        card.add(Box.createVerticalStrut(8));

        loginError = Theme.label(" ", Theme.FONT_SMALL, Theme.RED);
        loginError.setAlignmentX(CENTER_ALIGNMENT);
        card.add(loginError);
        card.add(Box.createVerticalStrut(10));

        JButton signIn = Theme.makeButton("Sign In", Theme.BLUE);
        signIn.setAlignmentX(CENTER_ALIGNMENT);
        signIn.addActionListener(e -> submitLogin(idField.getText(),
                new String(passwordField.getPassword())));
        card.add(signIn);
        card.add(Box.createVerticalStrut(16));

        JLabel hint = Theme.label("admin / admin123   doc1 / pass   pat1 / pass",
                Theme.FONT_TINY, Theme.TEXT_DIM);
        hint.setAlignmentX(CENTER_ALIGNMENT);
        card.add(hint);

        passwordField.addActionListener(e -> signIn.doClick());

        background.add(card);
        removeAll();
        add(background, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    /**
     * Signs a user in and opens their home page.
     *
     * @return true when the credentials matched
     */
    public boolean submitLogin(String id, String password) {
        User user = service.login(id, password);
        if (user == null) {
            if (loginError != null) {
                loginError.setText("Invalid id or password.");
            }
            return false;
        }
        currentUser = user;
        contentArea = new JPanel();
        contentArea.setBackground(Theme.BG_DARK);
        contentArea.setBorder(new EmptyBorder(26, 28, 26, 28));

        if (user instanceof Admin) {
            AdminPanel panel = new AdminPanel(this, contentArea, service);
            buildShell(user, panel.getMenuLabels(), panel.getActions());
            selectMenu(0);
        } else if (user instanceof Doctor doctor) {
            DoctorPanel panel = new DoctorPanel(this, contentArea, service, doctor);
            buildShell(user, panel.getMenuLabels(), panel.getActions());
            selectMenu(0);
        } else if (user instanceof Patient patient) {
            PatientPanel panel = new PatientPanel(this, contentArea, service, patient);
            buildShell(user, panel.getMenuLabels(), panel.getActions());
            selectMenu(0);
        }
        return true;
    }

    /** Opens the page at {@code index} and moves the sidebar highlight to it. */
    public void selectMenu(int index) {
        if (index < 0 || index >= menuActions.length) {
            throw new IllegalArgumentException("there is no page at index " + index);
        }
        for (int i = 0; i < menuButtons.size(); i++) {
            menuButtons.get(i).setSelected(i == index);
        }
        menuActions[index].run();
    }

    private void buildShell(User user, String[] menuLabels, Runnable[] actions) {
        menuActions = actions;
        menuButtons.clear();

        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(Theme.BG_DARK);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(216, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(18, 10, 18, 10));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brand.setOpaque(false);
        brand.setMaximumSize(new Dimension(200, 30));
        brand.add(Theme.logo(22));
        brand.add(Theme.label("MedCore", new Font(Theme.UI_FAMILY, Font.BOLD, 16), Theme.TEXT_WHITE));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(Theme.divider());
        sidebar.add(Box.createVerticalStrut(14));

        for (int i = 0; i < menuLabels.length; i++) {
            final int index = i;
            JButton button = Theme.sidebarBtn(menuLabels[i]);
            button.addActionListener(e -> selectMenu(index));
            menuButtons.add(button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(3));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(Theme.divider());
        sidebar.add(Box.createVerticalStrut(12));

        JPanel account = new JPanel();
        account.setOpaque(false);
        account.setLayout(new BoxLayout(account, BoxLayout.Y_AXIS));
        account.setBorder(new EmptyBorder(0, 6, 0, 0));
        account.add(Theme.label(user.getName(), Theme.FONT_SMALL, Theme.TEXT_WHITE));
        account.add(Theme.label(user.getRole(), Theme.FONT_TINY, Theme.CYAN));
        account.add(Box.createVerticalStrut(10));
        JButton logout = Theme.makeButton("Logout", Theme.RED);
        logout.setMaximumSize(new Dimension(180, 34));
        logout.addActionListener(e -> showLogin());
        account.add(logout);
        sidebar.add(account);

        shell.add(sidebar, BorderLayout.WEST);
        shell.add(contentArea, BorderLayout.CENTER);

        removeAll();
        add(shell, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JLabel centeredLabel(String text) {
        JLabel label = Theme.label(text, Theme.FONT_TINY, Theme.TEXT_DIM);
        label.setAlignmentX(CENTER_ALIGNMENT);
        return label;
    }
}
