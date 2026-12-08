package hospital.gui;

import hospital.config.AppConfig;
import hospital.services.HospitalService;

import javax.swing.JFrame;
import java.awt.Dimension;

/** The desktop window. All of its content lives in {@link HospitalAppPanel}. */
public class HospitalGUI extends JFrame {

    private final HospitalAppPanel app;

    public HospitalGUI(HospitalService service, AppConfig config) {
        setTitle("MedCore - Hospital Management System");
        setSize(config.windowWidth(), config.windowHeight());
        setMinimumSize(new Dimension(880, 580));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        app = new HospitalAppPanel(service, config);
        setContentPane(app);
    }

    public HospitalAppPanel getAppPanel() {
        return app;
    }
}
