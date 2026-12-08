package hospital.models;

/**
 * Abstract base class for every account in the system.
 *
 * <p>The class owns the identity fields and the password check, so a screen never
 * compares a password itself. Subclasses decide what role they are through
 * {@link #getRole()}.</p>
 */
public abstract class User {

    protected String id;
    protected String name;
    protected String email;
    protected String phone;
    private String password;

    protected User(String id, String name, String email, String phone, String password) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.email = email == null ? "" : email.trim();
        this.phone = phone == null ? "" : phone.trim();
        this.password = requireText(password, "password");
    }

    /**
     * Trims a required text value.
     *
     * @throws IllegalArgumentException when the value is null or blank
     */
    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public void setName(String name) {
        this.name = requireText(name, "name");
    }

    public void setEmail(String email) {
        this.email = email == null ? "" : email.trim();
    }

    public void setPhone(String phone) {
        this.phone = phone == null ? "" : phone.trim();
    }

    /** Returns true only when the given password matches this account. */
    public boolean authenticate(String candidate) {
        return candidate != null && this.password.equals(candidate);
    }

    /** Replaces the password. Blank passwords are rejected. */
    public void changePassword(String newPassword) {
        this.password = requireText(newPassword, "password");
    }

    /** The role name shown in the interface and in lists. */
    public abstract String getRole();

    @Override
    public String toString() {
        return "[" + getRole() + "] " + name + " (ID: " + id + ")";
    }
}
