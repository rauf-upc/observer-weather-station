public class Main {
    public static void main(String[] args) {
        WeatherStation station = new WeatherStation();
        CurrentConditionsDisplay display = new CurrentConditionsDisplay();
        TemperatureAlert alert = new TemperatureAlert();
        station.subscribe(display);
        station.subscribe(alert);

        System.out.println("--- First measurement ---");
        station.setMeasurements(24.5, 65, 1013.2);

        System.out.println("\n--- Second measurement ---");
        station.setMeasurements(32.4, 52, 1008.7);

        station.unsubscribe(display);
        System.out.println("\n--- Third measurement ---");
        station.setMeasurements(35.2, 48, 1005.3);

        station.subscribe(display);
        station.subscribe(new TemperatureStatistics());
        WeatherDataGenerator generator = new WeatherDataGenerator();

        System.out.println("\n--- Automatic measurements ---");
        int numberOfReadings = 10;
        for (int i = 0; i < numberOfReadings; i++) {
            double[] values = generator.getValues();
            station.setMeasurements(values[0], values[1], values[2]);

            if (i + 1 < numberOfReadings) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }
}
