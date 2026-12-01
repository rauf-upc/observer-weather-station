public class CurrentConditionsDisplay implements WeatherObserver {
    @Override
    public void update(double temperature, double humidity, double pressure) {
        display(temperature, humidity, pressure);
    }

    public void display(double temperature, double humidity, double pressure) {
        System.out.println("Current conditions:");
        System.out.println("Temperature: " + temperature + " °C");
        System.out.println("Humidity: " + humidity + " %");
        System.out.println("Pressure: " + pressure + " hPa");
    }
}
