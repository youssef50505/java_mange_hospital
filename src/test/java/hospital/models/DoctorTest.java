package hospital.models;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoctorTest {

    private Doctor doctor() {
        return new Doctor("doc1", "Sarah Smith", "pass", "Cardiology", 150.0);
    }

    @Test
    void keepsItsDetails() {
        Doctor doctor = doctor();
        assertEquals("Doctor", doctor.getRole());
        assertEquals("Cardiology", doctor.getSpecialization());
        assertEquals(150.0, doctor.getConsultationFee());
        assertEquals("doc1@medcore.local", doctor.getEmail());
    }

    @Test
    void rejectsNegativeFee() {
        assertThrows(IllegalArgumentException.class,
                () -> new Doctor("doc1", "Sarah Smith", "pass", "Cardiology", -1.0));
    }

    @Test
    void rejectsBlankSpecialization() {
        assertThrows(IllegalArgumentException.class,
                () -> new Doctor("doc1", "Sarah Smith", "pass", "  ", 150.0));
    }

    @Test
    void opensEachSlotOnlyOnce() {
        Doctor doctor = doctor();
        assertTrue(doctor.addSlot("09:00 AM"));
        assertFalse(doctor.addSlot(" 09:00 AM "), "the same slot written with spaces is the same slot");
        assertFalse(doctor.addSlot("   "), "a blank slot is ignored");
        assertFalse(doctor.addSlot(null));
        assertEquals(List.of("09:00 AM"), doctor.getAvailableSlots());
    }

    @Test
    void closesSlotsItHas() {
        Doctor doctor = doctor();
        doctor.addSlot("09:00 AM");
        assertTrue(doctor.removeSlot("09:00 AM"));
        assertFalse(doctor.removeSlot("09:00 AM"), "a slot cannot be closed twice");
        assertFalse(doctor.hasAvailableSlots());
    }

    @Test
    void slotListCannotBeChangedFromOutside() {
        Doctor doctor = doctor();
        doctor.addSlot("09:00 AM");
        List<String> slots = doctor.getAvailableSlots();
        assertThrows(UnsupportedOperationException.class, () -> slots.add("10:00 AM"));
    }

    @Test
    void hasSlotIgnoresSurroundingSpaces() {
        Doctor doctor = doctor();
        doctor.addSlot("09:00 AM");
        assertTrue(doctor.hasSlot(" 09:00 AM "));
        assertFalse(doctor.hasSlot("10:00 AM"));
        assertFalse(doctor.hasSlot(null));
    }
}
