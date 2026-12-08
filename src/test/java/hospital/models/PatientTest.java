package hospital.models;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PatientTest {

    private Patient patient() {
        return new Patient("pat1", "John Doe", "pass", 35, "Male", "O+");
    }

    private Invoice invoice(String id, double amount) {
        return new Invoice(id, "APP" + id, amount, "Consultation", "2026-12-10");
    }

    @Test
    void startsWithAnEmptyFile() {
        Patient patient = patient();
        assertEquals("Patient", patient.getRole());
        assertEquals("No history recorded.", patient.getMedicalHistory());
        assertEquals(0, patient.getPrescriptions().size());
        assertEquals(0, patient.getInvoices().size());
    }

    @Test
    void rejectsAgesOutsideTheSupportedRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new Patient("pat1", "John Doe", "pass", 0, "Male", "O+"));
        assertThrows(IllegalArgumentException.class,
                () -> new Patient("pat1", "John Doe", "pass", 131, "Male", "O+"));
    }

    @Test
    void totalsIgnoreVoidedInvoices() {
        Patient patient = patient();
        Invoice paid = invoice("1", 150.0);
        Invoice open = invoice("2", 200.0);
        Invoice voided = invoice("3", 120.0);
        patient.addInvoice(paid);
        patient.addInvoice(open);
        patient.addInvoice(voided);
        paid.pay();
        voided.voidInvoice();

        assertEquals(350.0, patient.getTotalBilled(), 0.001);
        assertEquals(150.0, patient.getTotalPaid(), 0.001);
        assertEquals(200.0, patient.getOutstanding(), 0.001);
    }

    @Test
    void rejectsNullEntries() {
        Patient patient = patient();
        assertThrows(IllegalArgumentException.class, () -> patient.addInvoice(null));
        assertThrows(IllegalArgumentException.class, () -> patient.addPrescription(null));
    }

    @Test
    void listsCannotBeChangedFromOutside() {
        Patient patient = patient();
        assertThrows(UnsupportedOperationException.class,
                () -> patient.getInvoices().add(invoice("1", 10.0)));
        assertThrows(UnsupportedOperationException.class,
                () -> patient.getPrescriptions().add(null));
    }

    @Test
    void storesTheMedicalHistory() {
        Patient patient = patient();
        patient.setMedicalHistory("  Asthma.  ");
        assertEquals("Asthma.", patient.getMedicalHistory());
        patient.setMedicalHistory(null);
        assertEquals("", patient.getMedicalHistory());
    }

    @Test
    void keepsAddedPrescriptions() {
        Patient patient = patient();
        Doctor doctor = new Doctor("doc1", "Sarah Smith", "pass", "Cardiology", 150.0);
        patient.addPrescription(new Prescription(doctor, "2026-12-10", "Flu",
                List.of("Paracetamol"), "Rest"));
        assertEquals(1, patient.getPrescriptions().size());
        assertEquals("Flu", patient.getPrescriptions().get(0).getDiagnosis());
    }
}
