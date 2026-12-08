package hospital.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InvoiceTest {

    private Invoice invoice() {
        return new Invoice("INV1", "APP1", 150.0, "Consultation with Dr. Sarah Smith", "2026-12-10");
    }

    @Test
    void startsUnpaid() {
        Invoice invoice = invoice();
        assertFalse(invoice.isPaid());
        assertFalse(invoice.isVoided());
        assertEquals("UNPAID", invoice.getStatusLabel());
    }

    @Test
    void canBePaidOnce() {
        Invoice invoice = invoice();
        assertTrue(invoice.pay());
        assertTrue(invoice.isPaid());
        assertEquals("PAID", invoice.getStatusLabel());
        assertFalse(invoice.pay(), "a second payment is a no-op");
    }

    @Test
    void voidedInvoiceCannotBePaid() {
        Invoice invoice = invoice();
        assertTrue(invoice.voidInvoice());
        assertTrue(invoice.isVoided());
        assertEquals("VOID", invoice.getStatusLabel());
        assertThrows(IllegalStateException.class, invoice::pay);
    }

    @Test
    void paidInvoiceCannotBeVoided() {
        Invoice invoice = invoice();
        invoice.pay();
        assertThrows(IllegalStateException.class, invoice::voidInvoice);
    }

    @Test
    void voidingTwiceReportsNoChange() {
        Invoice invoice = invoice();
        invoice.voidInvoice();
        assertFalse(invoice.voidInvoice());
    }

    @Test
    void rejectsBadValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new Invoice("", "APP1", 10.0, "x", "2026-12-10"));
        assertThrows(IllegalArgumentException.class,
                () -> new Invoice("INV1", "", 10.0, "x", "2026-12-10"));
        assertThrows(IllegalArgumentException.class,
                () -> new Invoice("INV1", "APP1", -1.0, "x", "2026-12-10"));
        assertThrows(IllegalArgumentException.class,
                () -> new Invoice("INV1", "APP1", 10.0, "x", ""));
    }
}
