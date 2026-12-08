package hospital.models;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PrescriptionTest {

    private final Doctor doctor = new Doctor("doc1", "Sarah Smith", "pass", "Cardiology", 150.0);

    @Test
    void keepsItsContent() {
        Prescription prescription = new Prescription(doctor, "2026-12-10", "Flu",
                List.of("Paracetamol", "Vitamin C"), null);
        assertEquals(doctor, prescription.getDoctor());
        assertEquals("2026-12-10", prescription.getDate());
        assertEquals("Flu", prescription.getDiagnosis());
        assertEquals(List.of("Paracetamol", "Vitamin C"), prescription.getMedicines());
        assertEquals("", prescription.getNotes(), "missing notes become an empty string");
    }

    @Test
    void copiesTheMedicineList() {
        List<String> medicines = new ArrayList<>(List.of("Paracetamol"));
        Prescription prescription = new Prescription(doctor, "2026-12-10", "Flu", medicines, "Rest");
        medicines.add("Aspirin");
        assertEquals(List.of("Paracetamol"), prescription.getMedicines());
        assertThrows(UnsupportedOperationException.class,
                () -> prescription.getMedicines().add("Aspirin"));
    }

    @Test
    void needsADoctorAndAMedicine() {
        assertThrows(IllegalArgumentException.class,
                () -> new Prescription(null, "2026-12-10", "Flu", List.of("Paracetamol"), ""));
        assertThrows(IllegalArgumentException.class,
                () -> new Prescription(doctor, "2026-12-10", "Flu", List.of(), ""));
        assertThrows(IllegalArgumentException.class,
                () -> new Prescription(doctor, "2026-12-10", "Flu", List.of("  "), ""));
    }

    @Test
    void needsADateAndADiagnosis() {
        assertThrows(IllegalArgumentException.class,
                () -> new Prescription(doctor, " ", "Flu", List.of("Paracetamol"), ""));
        assertThrows(IllegalArgumentException.class,
                () -> new Prescription(doctor, "2026-12-10", "", List.of("Paracetamol"), ""));
    }
}
