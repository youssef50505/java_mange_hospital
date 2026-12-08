package hospital.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentTest {

    private final Doctor doctor = new Doctor("doc1", "Sarah Smith", "pass", "Cardiology", 150.0);
    private final Patient patient = new Patient("pat1", "John Doe", "pass", 35, "Male", "O+");

    private Appointment appointment() {
        return new Appointment("APP1", patient, doctor, "2026-12-10", "09:00 AM");
    }

    @Test
    void startsAsScheduled() {
        Appointment appointment = appointment();
        assertEquals(Appointment.Status.SCHEDULED, appointment.getStatus());
        assertTrue(appointment.isScheduled());
    }

    @Test
    void canBeCompletedOnce() {
        Appointment appointment = appointment();
        appointment.complete();
        assertEquals(Appointment.Status.COMPLETED, appointment.getStatus());
        assertThrows(IllegalStateException.class, appointment::complete);
    }

    @Test
    void canBeCancelledOnce() {
        Appointment appointment = appointment();
        appointment.cancel();
        assertEquals(Appointment.Status.CANCELLED, appointment.getStatus());
        assertThrows(IllegalStateException.class, appointment::cancel);
    }

    @Test
    void cancelledAppointmentCannotBeCompleted() {
        Appointment appointment = appointment();
        appointment.cancel();
        assertThrows(IllegalStateException.class, appointment::complete);
    }

    @Test
    void completedAppointmentCannotBeCancelled() {
        Appointment appointment = appointment();
        appointment.complete();
        assertThrows(IllegalStateException.class, appointment::cancel);
    }

    @Test
    void rejectsIncompleteDetails() {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment(" ", patient, doctor, "2026-12-10", "09:00 AM"));
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("APP1", null, doctor, "2026-12-10", "09:00 AM"));
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("APP1", patient, null, "2026-12-10", "09:00 AM"));
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("APP1", patient, doctor, "", "09:00 AM"));
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("APP1", patient, doctor, "2026-12-10", " "));
    }

    @Test
    void trimsItsText() {
        Appointment appointment = new Appointment(" APP7 ", patient, doctor, " 2026-12-10 ", " 09:00 AM ");
        assertEquals("APP7", appointment.getId());
        assertEquals("2026-12-10", appointment.getDate());
        assertEquals("09:00 AM", appointment.getTimeSlot());
    }
}
