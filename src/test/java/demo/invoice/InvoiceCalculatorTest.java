package demo.invoice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class InvoiceCalculatorTest {

    private final InvoiceCalculator calc = new InvoiceCalculator();

    private static InvoiceCalculator.Line line(String d, int qty, String price, String rate) {
        return new InvoiceCalculator.Line(d, qty, new BigDecimal(price), new BigDecimal(rate));
    }

    @Test
    void simpleInvoice() {
        var t = calc.totals(List.of(line("Consulting", 2, "100.00", "0.19")));
        assertEquals(new BigDecimal("200.00"), t.net());
        assertEquals(new BigDecimal("38.00"), t.vat());
        assertEquals(new BigDecimal("238.00"), t.gross());
    }

    @Test
    void vatRoundsHalfUpToCents() {
        // 0.25 * 0.10 = 0.025 EUR VAT: commercial rounding gives 0.03.
        var t = calc.totals(List.of(line("Sticker", 1, "0.25", "0.10")));
        assertEquals(new BigDecimal("0.03"), t.vat());
        assertEquals(new BigDecimal("0.28"), t.gross());
    }

    @Test
    void mixedRates() {
        var t = calc.totals(List.of(
                line("Book", 3, "12.99", "0.07"),
                line("Licence", 1, "49.95", "0.19")));
        assertEquals(new BigDecimal("88.92"), t.net());
        // 38.97 * 0.07 = 2.7279 -> 2.73; 49.95 * 0.19 = 9.4905 -> 9.49
        assertEquals(new BigDecimal("12.22"), t.vat());
        assertEquals(new BigDecimal("101.14"), t.gross());
    }

    @Test
    void rejectsNonPositiveQuantity() {
        assertThrows(IllegalArgumentException.class, () -> line("Nothing", 0, "1.00", "0.19"));
    }
}
