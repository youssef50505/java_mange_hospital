package hospital.services;

/**
 * Raised when a rule of the domain is broken: a duplicate id, an unknown user,
 * a slot that is not open, an appointment in the past.
 *
 * <p>It is an {@link IllegalArgumentException} so a screen can catch one type and
 * show the message to the user.</p>
 */
public class ValidationException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
