package hospital.services;

import hospital.models.Admin;
import hospital.models.Appointment;
import hospital.models.Doctor;
import hospital.models.Invoice;
import hospital.models.Patient;
import hospital.models.User;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HospitalServiceTest {

    /** Today is 2026-12-08 for every test, so date rules are stable. */
    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-08T09:00:00Z"), ZoneOffset.UTC);
    private static final String TODAY = "2026-12-08";

    private HospitalService service() {
        return new HospitalService(CLOCK, true);
    }

    private Doctor doctor(HospitalService service, String id) {
        return (Doctor) service.findUserById(id);
    }

    private Patient patient(HospitalService service, String id) {
        return (Patient) service.findUserById(id);
    }

    // ------------------------------------------------------------------ login

    @Test
    void signsInTheSeededAccounts() {
        HospitalService service = service();
        assertInstanceOf(Admin.class, service.login("admin", "admin123"));
        assertInstanceOf(Doctor.class, service.login("doc1", "pass"));
        assertInstanceOf(Patient.class, service.login("pat1", "pass"));
    }

    @Test
    void ignoresSpacesAroundTheId() {
        HospitalService service = service();
        assertNotNull(service.login("  doc1  ", "pass"));
    }

    @Test
    void refusesWrongOrMissingCredentials() {
        HospitalService service = service();
        assertNull(service.login("doc1", "wrong"));
        assertNull(service.login("nobody", "pass"));
        assertNull(service.login(null, "pass"));
        assertNull(service.login("doc1", null));
        assertNull(service.login("   ", "pass"));
    }

    @Test
    void seededDataHasThreeDoctorsAndTwoPatients() {
        HospitalService service = service();
        assertEquals(3, service.getDoctorCount());
        assertEquals(2, service.getPatientCount());
        assertEquals(0, service.getAppointmentCount());
    }

    // ----------------------------------------------------------- registration

    @Test
    void refusesADuplicateId() {
        HospitalService service = service();
        ValidationException error = assertThrows(ValidationException.class,
                () -> service.addDoctor(new Doctor("doc1", "Other Doctor", "pass", "Skin", 100.0)));
        assertTrue(error.getMessage().contains("already exists"));
        assertThrows(ValidationException.class,
                () -> service.addPatient(new Patient("doc1", "Clash", "pass", 30, "Male", "O+")));
    }

    @Test
    void registersANewDoctorWithTheStandardSlots() {
        HospitalService service = service();
        Doctor doctor = service.registerDoctor("doc9", "New Doctor", "pass", "Dermatology", 90.0);
        assertEquals(Doctor.DEFAULT_SLOTS, doctor.getAvailableSlots());
        assertEquals(4, service.getDoctorCount());
        assertNotNull(service.login("doc9", "pass"));
    }

    @Test
    void registersANewPatient() {
        HospitalService service = service();
        Patient patient = service.registerPatient("pat9", "New Patient", "pass", 41, "Female", "B+");
        assertEquals(3, service.getPatientCount());
        assertEquals("New Patient", patient.getName());
    }

    @Test
    void removesAnAccount() {
        HospitalService service = service();
        assertTrue(service.removeUser("pat2"));
        assertNull(service.findUserById("pat2"));
        assertFalse(service.removeUser("pat2"), "removing twice reports no change");
        assertFalse(service.removeUser("nobody"));
    }

    @Test
    void keepsAtLeastOneAdministrator() {
        HospitalService service = service();
        assertThrows(ValidationException.class, () -> service.removeUser("admin"),
                "the only administrator is protected");

        service.addAdmin(new Admin("admin2", "Second Administrator", "secret"));
        assertTrue(service.removeUser("admin"), "one of two administrators can go");
        assertThrows(ValidationException.class, () -> service.removeUser("admin2"),
                "the remaining administrator is protected again");
    }

    @Test
    void removingAUserCancelsTheirAppointmentsAndFreesTheSlot() {
        HospitalService service = service();
        Doctor doctor = doctor(service, "doc1");
        Patient patient = patient(service, "pat1");
        Appointment appointment = service.bookAppointment(patient, doctor, TODAY, "09:00 AM");
        assertFalse(doctor.hasSlot("09:00 AM"));

        assertTrue(service.removeUser("pat1"));

        assertEquals(Appointment.Status.CANCELLED, appointment.getStatus());
        assertTrue(doctor.hasSlot("09:00 AM"), "the slot comes back when the patient is removed");
    }

    // ---------------------------------------------------------------- booking

    @Test
    void bookingConsumesTheSlotAndRaisesTheInvoice() {
        HospitalService service = service();
        Doctor doctor = doctor(service, "doc1");
        Patient patient = patient(service, "pat1");

        Appointment appointment = service.bookAppointment(patient, doctor, TODAY, "09:00 AM");

        assertEquals("APP1", appointment.getId());
        assertEquals(Appointment.Status.SCHEDULED, appointment.getStatus());
        assertFalse(doctor.hasSlot("09:00 AM"));
        assertEquals(1, patient.getInvoices().size());

        Invoice invoice = service.findInvoiceFor(appointment).orElseThrow();
        assertEquals("INV1", invoice.getId());
        assertEquals(150.0, invoice.getAmount(), 0.001);
        assertEquals(TODAY, invoice.getDate());
        assertTrue(invoice.getDescription().contains("Sarah Smith"));
        assertEquals(150.0, patient.getOutstanding(), 0.001);
    }

    @Test
    void theSameSlotCannotBeBookedTwice() {
        HospitalService service = service();
        Doctor doctor = doctor(service, "doc1");
        service.bookAppointment(patient(service, "pat1"), doctor, TODAY, "09:00 AM");

        ValidationException error = assertThrows(ValidationException.class,
                () -> service.bookAppointment(patient(service, "pat2"), doctor, TODAY, "09:00 AM"));
        assertTrue(error.getMessage().contains("no open slot"));
        assertEquals(1, service.getAppointmentCount());
    }

    @Test
    void aSlotTheDoctorDoesNotOfferIsRefused() {
        HospitalService service = service();
        assertThrows(ValidationException.class,
                () -> service.bookAppointment(patient(service, "pat1"), doctor(service, "doc1"),
                        TODAY, "07:00 AM"));
    }

    @Test
    void aDateInThePastIsRefused() {
        HospitalService service = service();
        ValidationException error = assertThrows(ValidationException.class,
                () -> service.bookAppointment(patient(service, "pat1"), doctor(service, "doc1"),
                        "2026-12-07", "09:00 AM"));
        assertTrue(error.getMessage().contains("past"));
    }

    @Test
    void aDateInTheFutureIsAccepted() {
        HospitalService service = service();
        Appointment appointment = service.bookAppointment(patient(service, "pat1"),
                doctor(service, "doc1"), "2026-12-20", "10:00 AM");
        assertEquals("2026-12-20", appointment.getDate());
    }

    @Test
    void aMalformedDateIsRefused() {
        HospitalService service = service();
        ValidationException error = assertThrows(ValidationException.class,
                () -> service.bookAppointment(patient(service, "pat1"), doctor(service, "doc1"),
                        "08/12/2026", "09:00 AM"));
        assertTrue(error.getMessage().contains("yyyy-mm-dd"));
    }

    @Test
    void anUnregisteredPatientCannotBook() {
        HospitalService service = service();
        Patient stranger = new Patient("pat-x", "Stranger", "pass", 30, "Male", "O+");
        assertThrows(ValidationException.class,
                () -> service.bookAppointment(stranger, doctor(service, "doc1"), TODAY, "09:00 AM"));
    }

    @Test
    void aMissingArgumentIsRefused() {
        HospitalService service = service();
        assertThrows(ValidationException.class,
                () -> service.bookAppointment(null, doctor(service, "doc1"), TODAY, "09:00 AM"));
        assertThrows(ValidationException.class,
                () -> service.bookAppointment(patient(service, "pat1"), null, TODAY, "09:00 AM"));
        assertThrows(ValidationException.class,
                () -> service.bookAppointment(patient(service, "pat1"), doctor(service, "doc1"),
                        TODAY, " "));
    }

    @Test
    void eachBookingGetsItsOwnAppointmentAndInvoiceNumbers() {
        HospitalService service = service();
        Doctor doctor = doctor(service, "doc1");
        Patient patient = patient(service, "pat1");
        Appointment first = service.bookAppointment(patient, doctor, TODAY, "09:00 AM");
        Appointment second = service.bookAppointment(patient, doctor, TODAY, "10:00 AM");

        assertEquals("APP1", first.getId());
        assertEquals("APP2", second.getId());
        assertEquals("INV1", service.findInvoiceFor(first).orElseThrow().getId());
        assertEquals("INV2", service.findInvoiceFor(second).orElseThrow().getId());
        assertEquals(300.0, patient.getOutstanding(), 0.001);
    }

    // ------------------------------------------------------- cancel / complete

    @Test
    void cancellingFreesTheSlotAndVoidsTheInvoice() {
        HospitalService service = service();
        Doctor doctor = doctor(service, "doc1");
        Patient patient = patient(service, "pat1");
        Appointment appointment = service.bookAppointment(patient, doctor, TODAY, "09:00 AM");
        Invoice invoice = service.findInvoiceFor(appointment).orElseThrow();

        assertTrue(service.cancelAppointment(appointment));

        assertEquals(Appointment.Status.CANCELLED, appointment.getStatus());
        assertTrue(doctor.hasSlot("09:00 AM"));
        assertTrue(invoice.isVoided());
        assertEquals(0.0, patient.getOutstanding(), 0.001);
        assertFalse(service.cancelAppointment(appointment), "cancelling twice reports no change");
    }

    @Test
    void completingKeepsTheSlotClosedAndTheInvoiceOpen() {
        HospitalService service = service();
        Doctor doctor = doctor(service, "doc1");
        Patient patient = patient(service, "pat1");
        Appointment appointment = service.bookAppointment(patient, doctor, TODAY, "09:00 AM");

        assertTrue(service.completeAppointment(appointment));

        assertEquals(Appointment.Status.COMPLETED, appointment.getStatus());
        assertFalse(doctor.hasSlot("09:00 AM"));
        assertEquals(150.0, patient.getOutstanding(), 0.001);
        assertFalse(service.completeAppointment(appointment));
        assertFalse(service.cancelAppointment(appointment), "a completed visit cannot be cancelled");
    }

    @Test
    void cancellingAfterPaymentKeepsTheInvoicePaid() {
        HospitalService service = service();
        Doctor doctor = doctor(service, "doc1");
        Appointment appointment = service.bookAppointment(patient(service, "pat1"), doctor,
                TODAY, "09:00 AM");
        Invoice invoice = service.findInvoiceFor(appointment).orElseThrow();
        service.payInvoice(invoice);

        service.cancelAppointment(appointment);

        assertTrue(invoice.isPaid());
        assertFalse(invoice.isVoided());
        assertEquals(150.0, service.getPaidRevenue(), 0.001);
    }

    @Test
    void anAppointmentFromAnotherServiceIsRefused() {
        HospitalService service = service();
        HospitalService other = new HospitalService(CLOCK, true);
        Appointment foreign = other.bookAppointment(patient(other, "pat1"),
                doctor(other, "doc1"), TODAY, "09:00 AM");

        assertThrows(ValidationException.class, () -> service.cancelAppointment(foreign));
        assertThrows(ValidationException.class, () -> service.completeAppointment(foreign));
    }

    // --------------------------------------------------------------- payments

    @Test
    void anInvoiceCanBePaidOnce() {
        HospitalService service = service();
        Appointment appointment = service.bookAppointment(patient(service, "pat1"),
                doctor(service, "doc1"), TODAY, "09:00 AM");
        Invoice invoice = service.findInvoiceFor(appointment).orElseThrow();

        assertTrue(service.payInvoice(invoice));
        assertFalse(service.payInvoice(invoice));
        assertTrue(invoice.isPaid());
        assertEquals(150.0, service.getPaidRevenue(), 0.001);
        assertEquals(0.0, patient(service, "pat1").getOutstanding(), 0.001);
    }

    @Test
    void aVoidedInvoiceCannotBePaid() {
        HospitalService service = service();
        Appointment appointment = service.bookAppointment(patient(service, "pat1"),
                doctor(service, "doc1"), TODAY, "09:00 AM");
        Invoice invoice = service.findInvoiceFor(appointment).orElseThrow();
        service.cancelAppointment(appointment);

        ValidationException error = assertThrows(ValidationException.class,
                () -> service.payInvoice(invoice));
        assertTrue(error.getMessage().contains("voided"));
    }

    @Test
    void anUnknownInvoiceIsRefused() {
        HospitalService service = service();
        Invoice stranger = new Invoice("INV99", "APP99", 10.0, "Nothing", TODAY);
        assertThrows(ValidationException.class, () -> service.payInvoice(stranger));
        assertThrows(ValidationException.class, () -> service.payInvoice(null));
    }

    // ---------------------------------------------------------- medical record

    @Test
    void writesAPrescriptionForARegisteredPatient() {
        HospitalService service = service();
        var prescription = service.addPrescription(doctor(service, "doc1"),
                patient(service, "pat1"), "Flu", List.of("Paracetamol", "Vitamin C"), "Rest");

        assertEquals(1, patient(service, "pat1").getPrescriptions().size());
        assertEquals(TODAY, prescription.getDate());
        assertEquals(2, prescription.getMedicines().size());
    }

    @Test
    void refusesAPrescriptionForAnUnregisteredPatient() {
        HospitalService service = service();
        Patient stranger = new Patient("pat-x", "Stranger", "pass", 30, "Male", "O+");
        assertThrows(ValidationException.class,
                () -> service.addPrescription(doctor(service, "doc1"), stranger, "Flu",
                        List.of("Paracetamol"), ""));
        assertThrows(ValidationException.class,
                () -> service.addPrescription(doctor(service, "doc1"), patient(service, "pat1"),
                        "Flu", List.of(), ""));
    }

    @Test
    void updatesTheMedicalHistory() {
        HospitalService service = service();
        service.updateMedicalHistory(patient(service, "pat1"), "Diabetes type 2.");
        assertEquals("Diabetes type 2.", patient(service, "pat1").getMedicalHistory());
        assertThrows(ValidationException.class,
                () -> service.updateMedicalHistory(new Patient("pat-x", "Stranger", "pass", 30, "Male", "O+"),
                        "x"));
    }

    @Test
    void splitsAMedicineListAndDropsBlanksAndRepeats() {
        assertEquals(List.of("Paracetamol", "Vitamin C"),
                HospitalService.parseMedicines(" Paracetamol , , Vitamin C , Paracetamol "));
        assertEquals(List.of(), HospitalService.parseMedicines(""));
        assertEquals(List.of(), HospitalService.parseMedicines(null));
    }

    // ----------------------------------------------------------------- search

    @Test
    void searchesByIdOrNameIgnoringCase() {
        HospitalService service = service();
        assertEquals(1, service.searchUsers("SMITH").size());
        assertEquals(3, service.searchUsers("doc").size());
        assertEquals(2, service.searchUsers("pat").size());
        assertEquals(0, service.searchUsers("zzz").size());
        assertEquals(6, service.searchUsers("").size());
        assertEquals(6, service.searchUsers(null).size());
    }

    @Test
    void appointmentsAreListedForBothSides() {
        HospitalService service = service();
        Doctor doctor = doctor(service, "doc1");
        Patient patient = patient(service, "pat1");
        service.bookAppointment(patient, doctor, TODAY, "09:00 AM");

        assertEquals(1, service.getAppointmentsForUser(doctor).size());
        assertEquals(1, service.getAppointmentsForUser(patient).size());
        assertEquals(0, service.getAppointmentsForUser(doctor(service, "doc2")).size());
        assertEquals(0, service.getAppointmentsForUser(null).size());
    }

    @Test
    void userListsAreReadOnly() {
        HospitalService service = service();
        List<User> users = service.searchUsers("");
        assertThrows(UnsupportedOperationException.class,
                () -> users.add(new Patient("pat-x", "Stranger", "pass", 30, "Male", "O+")));
        assertThrows(UnsupportedOperationException.class,
                () -> service.getAllAppointments().add(null));
    }
}
