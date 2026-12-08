package hospital.models;

/** Administrator account: manages doctors, patients and the whole schedule. */
public class Admin extends User {

    public Admin(String id, String name, String password) {
        super(id, name, "admin@medcore.local", "", password);
    }

    @Override
    public String getRole() {
        return "Admin";
    }
}
