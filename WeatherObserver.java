@FunctionalInterface
public interface WeatherObserver {
    void onWeatherChange(double rain, double temp,
                         double windX, double windY,
                         boolean storm);
}