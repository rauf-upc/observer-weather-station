public class WeatherDataGenerator {
    private double t = 0;

    public double[] getValues() {
        double temperature = 25 + 10 * Math.sin(t);
        double humidity = 60 - 20 * Math.sin(t);
        double pressure = 1013 + 8 * Math.cos(t / 2);
        t += 0.1;

        return new double[] {
            temperature, humidity, pressure
        };
    }
}
