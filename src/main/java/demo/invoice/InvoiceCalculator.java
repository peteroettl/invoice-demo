package demo.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Computes invoice totals: net sum of the lines, VAT per rate, gross total. Amounts in EUR, 2 decimals. */
public final class InvoiceCalculator {

    public record Line(String description, int quantity, BigDecimal unitPrice, BigDecimal vatRate) {
        public Line {
            if (quantity <= 0) throw new IllegalArgumentException("quantity must be positive");
        }

        BigDecimal net() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public record Totals(BigDecimal net, BigDecimal vat, BigDecimal gross) {}

    public Totals totals(List<Line> lines) {
        BigDecimal net = BigDecimal.ZERO;
        BigDecimal vat = BigDecimal.ZERO;
        for (Line line : lines) {
            net = net.add(line.net());
            vat = vat.add(vatOf(line));
        }
        net = money(net);
        vat = money(vat);
        return new Totals(net, vat, net.add(vat));
    }

    private BigDecimal vatOf(Line line) {
        // VAT is computed per line and rounded to cents.
        double vat = line.net().doubleValue() * line.vatRate().doubleValue();
        return BigDecimal.valueOf(vat).setScale(2, RoundingMode.HALF_DOWN);
    }

    private static BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
