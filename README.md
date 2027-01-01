# Offline Decimal Kit

A small, dependency-free Java library for accurate everyday calculations in Android apps and JVM tools. It is useful for offline utilities on devices with limited connectivity: no permissions, network requests, accounts, analytics, or third-party runtime dependencies.

## Features

- Parse ordinary decimal input with clear validation.
- Convert common length and mass units, using exact decimal conversion factors.
- Convert Celsius, Fahrenheit and Kelvin, with absolute-zero validation.
- Calculate percentages and discounted prices without intermediate rounding.
- Divide an amount into equally sized shares without losing a minor currency unit to rounding.

This is a new project; no adoption, production deployment, or download statistics are claimed.

## Using in an Android project

Copy `src/main/java/io/offlinedecimal/kit/DecimalKit.java` into your app's Java source directory under `io/offlinedecimal/kit/`. The code uses Java 8 language and library APIs; test on your app's supported Android versions (API 24+ is a reasonable starting point). No Android framework imports are needed.

```java
import io.offlinedecimal.kit.DecimalKit;
import java.math.BigDecimal;
import java.util.List;

BigDecimal km = DecimalKit.convertLength(
    new BigDecimal("1500"), DecimalKit.Length.METRE,
    DecimalKit.Length.KILOMETRE); // 1.5
BigDecimal fahrenheit = DecimalKit.convertTemperature(
    new BigDecimal("0"), DecimalKit.Temperature.CELSIUS,
    DecimalKit.Temperature.FAHRENHEIT); // 32
List<BigDecimal> shares =
    DecimalKit.splitExact(new BigDecimal("10.00"), 3, 2);
// [3.34, 3.33, 3.33]: sum is exactly 10.00.
```

Use strings to construct BigDecimal inputs, not floating-point literals. Length and mass divisions use DECIMAL128 precision for non-terminating ratios. Fahrenheit-to-Celsius and Fahrenheit-to-Kelvin conversions also use DECIMAL128 precision for recurring decimals. Callers choose display rounding and localization. Currency scale describes minor units, not exchange rates; this is a calculation tool, not a currency converter or financial adviser. The parse function accepts an ASCII dot decimal separator only. Absolute temperatures cannot be below zero Kelvin.

## Run the tests

Install JDK 11 or newer (JDK 21 recommended), then from the repository root:
- Linux/macOS: `sh test.sh`
- Windows PowerShell: `./test.ps1`

The plain Java test suite covers reference conversions, invalid input, absolute zero, percentages and randomized exact-sum checks for six minor-unit scales plus scale zero. CI runs the same suite on each push or pull request.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Contributions should solve a real problem or document a reproducible issue; please do not create superficial changes to inflate contribution counts.

## Maintenance goals

Improve localization guidance, add more tested conversion units based on actual needs, and verify compatibility in real Android projects. Publish versioned releases only after testing. If a feature fails on a device, include the OS/API level and a minimal reproduction without personal data.

Licensed under [MIT](LICENSE).
