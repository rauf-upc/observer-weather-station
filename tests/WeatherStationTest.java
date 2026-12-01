import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WeatherStationTest {
    public static void main(String[] args) {
        testSubscriptions();
        testWarningThreshold();
        testGenerator();
        testStatistics();
        testDemonstration();
        System.out.println("All weather station tests passed.");
    }

    private static void testSubscriptions() {
        WeatherStation station = new WeatherStation();
        List<Double> temperatures = new ArrayList<>();
        List<Double> humidities = new ArrayList<>();
        List<Double> pressures = new ArrayList<>();
        WeatherObserver first = (temperature, humidity, pressure) -> {
            temperatures.add(temperature);
            pressures.add(pressure);
        };
        WeatherObserver second = (temperature, humidity, pressure) -> humidities.add(humidity);

        station.setMeasurements(18, 75, 1019);
        station.subscribe(first);
        station.subscribe(second);
        station.subscribe(first);
        station.setMeasurements(24.5, 65, 1013.2);
        station.unsubscribe(first);
        station.setMeasurements(32.4, 52, 1008.7);
        station.subscribe(first);
        station.setMeasurements(35.2, 48, 1005.3);

        check(temperatures.equals(List.of(24.5, 35.2)), "Temperature notifications");
        check(humidities.equals(List.of(65.0, 52.0, 48.0)), "Humidity notifications");
        check(pressures.equals(List.of(1013.2, 1005.3)), "Pressure notifications");
    }

    private static void testWarningThreshold() {
        TemperatureAlert alert = new TemperatureAlert();
        String output = captureOutput(() -> {
            alert.update(29.9, 60, 1013);
            alert.update(30.0, 60, 1013);
            alert.update(30.1, 60, 1013);
        });
        check(output.equals("WARNING: High temperature: 30.1 °C\n"), "Warning threshold");
    }

    private static void testGenerator() {
        WeatherDataGenerator generator = new WeatherDataGenerator();
        double t = 0;
        for (int i = 0; i < 130; i++) {
            double[] values = generator.getValues();
            check(values.length == 3, "Number of generated values");
            check(Math.abs(values[0] - (25 + 10 * Math.sin(t))) < 1e-10, "Temperature formula");
            check(Math.abs(values[1] - (60 - 20 * Math.sin(t))) < 1e-10, "Humidity formula");
            check(Math.abs(values[2] - (1013 + 8 * Math.cos(t / 2))) < 1e-10, "Pressure formula");
            check(values[0] >= 15 && values[0] <= 35, "Temperature range");
            check(values[1] >= 40 && values[1] <= 80, "Humidity range");
            check(values[2] >= 1005 && values[2] <= 1021, "Pressure range");
            t += 0.1;
        }
    }

    private static void testStatistics() {
        WeatherStation station = new WeatherStation();
        station.setMeasurements(100, 60, 1013);
        TemperatureStatistics statistics = new TemperatureStatistics();

        String output = captureOutput(() -> {
            station.subscribe(statistics);
            station.setMeasurements(28, 60, 1013);
            station.setMeasurements(22, 60, 1013);
            station.setMeasurements(31, 60, 1013);
            station.unsubscribe(statistics);
            station.setMeasurements(0, 60, 1013);
        });

        check(output.equals("""
                Temperature statistics:
                Minimum: 28.00 °C
                Maximum: 28.00 °C
                Average: 28.00 °C
                Measurements: 1
                Temperature statistics:
                Minimum: 22.00 °C
                Maximum: 28.00 °C
                Average: 25.00 °C
                Measurements: 2
                Temperature statistics:
                Minimum: 22.00 °C
                Maximum: 31.00 °C
                Average: 27.00 °C
                Measurements: 3
                """), "Statistics during subscription");
    }

    private static void testDemonstration() {
        String output = captureOutput(() -> Main.main(new String[0]));
        String heading = "\n--- Automatic measurements ---\n";
        int automaticStart = output.indexOf(heading);
        check(automaticStart >= 0, "Automatic demonstration heading");
        check(output.substring(0, automaticStart).equals("""
                --- First measurement ---
                Current conditions:
                Temperature: 24.5 °C
                Humidity: 65.0 %
                Pressure: 1013.2 hPa

                --- Second measurement ---
                Current conditions:
                Temperature: 32.4 °C
                Humidity: 52.0 %
                Pressure: 1008.7 hPa
                WARNING: High temperature: 32.4 °C

                --- Third measurement ---
                WARNING: High temperature: 35.2 °C
                """), "Exact manual demonstration output");

        String automaticOutput = output.substring(automaticStart);
        check(automaticOutput.lines().filter(line -> line.equals("Current conditions:")).count() == 10,
                "Display resubscription and number of automatic readings");
        check(automaticOutput.lines().filter(line -> line.startsWith("WARNING:")).count() == 4,
                "Warnings during automatic readings");
        check(automaticOutput.endsWith("Measurements: 10\n"), "Statistics count after automatic readings");
    }

    private static String captureOutput(Runnable action) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;
        try (PrintStream capturedOutput = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(capturedOutput);
            action.run();
        } finally {
            System.setOut(originalOutput);
        }
        return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
    }
}
