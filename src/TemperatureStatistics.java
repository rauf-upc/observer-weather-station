import java.util.Locale;

public class TemperatureStatistics implements WeatherObserver {
    private double minimum = Double.POSITIVE_INFINITY;
    private double maximum = Double.NEGATIVE_INFINITY;
    private double total;
    private int count;

    @Override
    public void update(double temperature, double humidity, double pressure) {
        minimum = Math.min(minimum, temperature);
        maximum = Math.max(maximum, temperature);
        total += temperature;
        count++;

        System.out.println("Temperature statistics:");
        System.out.printf(Locale.ROOT, "Minimum: %.2f °C%n", minimum);
        System.out.printf(Locale.ROOT, "Maximum: %.2f °C%n", maximum);
        System.out.printf(Locale.ROOT, "Average: %.2f °C%n", total / count);
        System.out.println("Measurements: " + count);
    }
}
