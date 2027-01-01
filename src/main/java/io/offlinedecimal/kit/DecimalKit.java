package io.offlinedecimal.kit;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Dependency-free, offline math primitives for small Java and Android apps. */
public final class DecimalKit {
    private static final MathContext MC = MathContext.DECIMAL128;
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal FIVE = new BigDecimal("5");
    private static final BigDecimal NINE = new BigDecimal("9");
    private static final BigDecimal THIRTY_TWO = new BigDecimal("32");
    private static final BigDecimal ZERO_C_K = new BigDecimal("273.15");
    private DecimalKit() {}

    /** Parse an ordinary decimal (not a localized number or scientific notation).
     * Bound the string length to avoid accidental huge numbers in UI input. */
    public static BigDecimal parseDecimal(String input) {
        if (input == null) throw new IllegalArgumentException("Input is required");
        if (input.length() > 128) throw new IllegalArgumentException("Input too long");
        String text = input.trim();
        if (!text.matches("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")) {
            throw new IllegalArgumentException("Enter a decimal number using a dot");
        }
        return new BigDecimal(text);
    }

    public enum Length {
        MILLIMETRE("0.001"), CENTIMETRE("0.01"), METRE("1"), KILOMETRE("1000"),
        INCH("0.0254"), FOOT("0.3048"), YARD("0.9144"), MILE("1609.344");
        private final BigDecimal metres;
        Length(String factor) { metres = new BigDecimal(factor); }
    }
    public enum Mass {
        MILLIGRAM("0.001"), GRAM("1"), KILOGRAM("1000"), OUNCE("28.349523125"),
        POUND("453.59237");
        private final BigDecimal grams;
        Mass(String factor) { grams = new BigDecimal(factor); }
    }
    public enum Temperature { CELSIUS, FAHRENHEIT, KELVIN }

    public static BigDecimal convertLength(BigDecimal value, Length from, Length to) {
        require(value); require(from); require(to);
        if (from == to) return value;
        return value.multiply(from.metres).divide(to.metres, MC);
    }
    public static BigDecimal convertMass(BigDecimal value, Mass from, Mass to) {
        require(value); require(from); require(to);
        if (from == to) return value;
        return value.multiply(from.grams).divide(to.grams, MC);
    }
    /** Absolute temperature conversion; reject temperatures below absolute zero. */
    public static BigDecimal convertTemperature(BigDecimal value, Temperature from, Temperature to) {
        require(value); require(from); require(to);
        BigDecimal minimum = from == Temperature.CELSIUS ? ZERO_C_K.negate()
            : from == Temperature.FAHRENHEIT ? new BigDecimal("-459.67") : BigDecimal.ZERO;
        if (value.compareTo(minimum) < 0) throw new IllegalArgumentException("Below absolute zero");
        if (from == to) return value;
        if (from == Temperature.CELSIUS) {
            return to == Temperature.KELVIN ? value.add(ZERO_C_K)
                : value.multiply(NINE).divide(FIVE).add(THIRTY_TWO);
        }
        if (from == Temperature.KELVIN) {
            BigDecimal c = value.subtract(ZERO_C_K);
            return to == Temperature.CELSIUS ? c : c.multiply(NINE).divide(FIVE).add(THIRTY_TWO);
        }
        // Convert Fahrenheit directly; round recurring decimals once.
        BigDecimal numerator = value.subtract(THIRTY_TWO).multiply(FIVE);
        if (to == Temperature.KELVIN) numerator = numerator.add(ZERO_C_K.multiply(NINE));
        return numerator.divide(NINE, MC);
    }

    /** Unrounded percentage of an amount, e.g. 15 percent of 250 = 37.5. */
    public static BigDecimal percentage(BigDecimal amount, BigDecimal percent) {
        require(amount); require(percent);
        return amount.multiply(percent).divide(HUNDRED);
    }

    /** Discounted total with a percentage between zero and 100 inclusive. */
    public static BigDecimal discountTotal(BigDecimal amount, BigDecimal percent) {
        require(amount); require(percent);
        if (amount.signum() < 0 || percent.signum() < 0 || percent.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("Invalid amount or discount");
        }
        return amount.subtract(percentage(amount, percent));
    }

    /**
     * Split a nonnegative amount exactly into currency-sized shares.
     * Reject fractional minor units instead of silently rounding.
     * Earliest shares receive one extra minor unit if necessary.
     * The caller selects the correct currency scale (not always two).
     */
    public static List<BigDecimal> splitExact(BigDecimal amount, int people, int scale) {
        require(amount);
        if (amount.signum() < 0 || people < 1 || people > 10000 || scale < 0 || scale > 6) {
            throw new IllegalArgumentException("Invalid amount, group size, or scale");
        }
        final BigInteger units;
        try {
            units = amount.setScale(scale, RoundingMode.UNNECESSARY).unscaledValue();
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Amount has fractional minor units", ex);
        }
        BigInteger[] qr = units.divideAndRemainder(BigInteger.valueOf(people));
        int extra = qr[1].intValue();
        List<BigDecimal> result = new ArrayList<BigDecimal>(people);
        for (int i = 0; i < people; i++) {
            result.add(new BigDecimal(i < extra ? qr[0].add(BigInteger.ONE) : qr[0], scale));
        }
        return Collections.unmodifiableList(result);
    }

    private static void require(Object value) {
        if (value == null) throw new IllegalArgumentException("Argument is required");
    }
}
