package io.offlinedecimal.kit;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import static io.offlinedecimal.kit.DecimalKit.*;

public final class DecimalKitTest {
    private static int checks;
    private static BigDecimal bd(String s) { return new BigDecimal(s); }
    private static void eq(String expected, BigDecimal actual) {
        checks++;
        if (actual.compareTo(bd(expected)) != 0) throw new AssertionError(expected + " != " + actual);
    }
    private static void check(boolean condition) {
        checks++;
        if (!condition) throw new AssertionError("Check failed");
    }
    private static void rejects(Runnable r) {
        checks++;
        try { r.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected invalid argument");
    }
    public static void main(String[] args) {
        eq("0.125", parseDecimal(" +.125 "));
        eq("-12.5", parseDecimal("-12.5"));
        rejects(() -> parseDecimal(null));
        rejects(() -> parseDecimal("1e9"));
        rejects(() -> parseDecimal("1,000"));
        rejects(() -> parseDecimal("NaN"));
        rejects(() -> parseDecimal(" "));
        rejects(() -> parseDecimal(new String(new char[129]).replace('\0', '1')));
        eq("1609.344", convertLength(bd("1"), Length.MILE, Length.METRE));
        eq("2.54", convertLength(bd("1"), Length.INCH, Length.CENTIMETRE));
        eq("0.001", convertLength(bd("1"), Length.METRE, Length.KILOMETRE));
        eq("453.59237", convertMass(bd("1"), Mass.POUND, Mass.GRAM));
        eq("0.001", convertMass(bd("1"), Mass.MILLIGRAM, Mass.GRAM));
        eq("32", convertTemperature(bd("0"), Temperature.CELSIUS, Temperature.FAHRENHEIT));
        eq("-40", convertTemperature(bd("-40"), Temperature.FAHRENHEIT, Temperature.CELSIUS));
        eq("273.15", convertTemperature(bd("32"), Temperature.FAHRENHEIT, Temperature.KELVIN));
        eq("0", convertTemperature(bd("-459.67"), Temperature.FAHRENHEIT, Temperature.KELVIN));
        eq("-459.67", convertTemperature(bd("0"), Temperature.KELVIN, Temperature.FAHRENHEIT));
        rejects(() -> convertTemperature(bd("-273.16"), Temperature.CELSIUS, Temperature.CELSIUS));
        rejects(() -> convertTemperature(bd("-459.68"), Temperature.FAHRENHEIT, Temperature.KELVIN));
        rejects(() -> convertTemperature(bd("-0.01"), Temperature.KELVIN, Temperature.CELSIUS));
        eq("37.5", percentage(bd("250"), bd("15")));
        eq("212.5", discountTotal(bd("250"), bd("15")));
        eq("0", discountTotal(bd("250"), bd("100")));
        rejects(() -> discountTotal(bd("1"), bd("101")));
        rejects(() -> discountTotal(bd("-1"), bd("0")));
        List<BigDecimal> parts = splitExact(bd("10"), 3, 2);
        eq("3.34", parts.get(0)); eq("3.33", parts.get(1)); eq("3.33", parts.get(2));
        rejects(() -> splitExact(bd("1.001"), 2, 2));
        rejects(() -> splitExact(bd("1"), 0, 2));
        rejects(() -> splitExact(bd("-1"), 2, 2));
        rejects(() -> splitExact(bd("1"), 2, -1));
        eq("1", splitExact(bd("1"), 1, 0).get(0));
        // Seeded property checks: exact sum, bounded difference, intended scale.
        Random rng = new Random(20270101);
        for (int i = 0; i < 200; i++) {
            int scale = rng.nextInt(7);
            BigDecimal total = BigDecimal.valueOf(rng.nextInt(1000000), scale);
            int count = rng.nextInt(40) + 1;
            List<BigDecimal> shares = splitExact(total, count, scale);
            BigDecimal sum = BigDecimal.ZERO;
            for (BigDecimal share : shares) {
                sum = sum.add(share);
                check(share.signum() >= 0 && share.scale() == scale);
            }
            check(shares.size() == count);
            check(sum.compareTo(total) == 0);
            check(shares.get(0).subtract(shares.get(count - 1)).compareTo(BigDecimal.ONE.movePointLeft(scale)) <= 0);
        }
        System.out.println("PASS: " + checks + " checks");
    }
}
