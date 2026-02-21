package me.doerrdan.weathercontrol;

import me.doerrdan.weathercontrol.data.WeatherData;
import me.doerrdan.weathercontrol.device.DeviceController;
import me.doerrdan.weathercontrol.device.HttpDeviceController;
import me.doerrdan.weathercontrol.provider.ApiWeatherProvider;
import me.doerrdan.weathercontrol.provider.WeatherProvider;
import me.doerrdan.weathercontrol.rule.BlindTemperatureRule;
import me.doerrdan.weathercontrol.rule.RainRule;
import me.doerrdan.weathercontrol.rule.StrongWindRule;
import me.doerrdan.weathercontrol.rule.TemperatureWindowRule;
import me.doerrdan.weathercontrol.rule.ThunderStormRule;
import me.doerrdan.weathercontrol.rule.WeatherRule;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Properties;

public class WeatherControlSystem {

    private static final String CONFIG_FILE = "config.properties";
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final WeatherProvider weatherProvider;
    private final List<WeatherRule> rules;

    public WeatherControlSystem(WeatherProvider weatherProvider, List<WeatherRule> rules) {
        this.weatherProvider = weatherProvider;
        this.rules = rules;
    }

    static void main() {
        Properties properties = loadProperties();
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        WeatherProvider provider = new ApiWeatherProvider(httpClient, properties);

        DeviceController windows = new HttpDeviceController(
                "windows",
                properties.getProperty("api.windows.open"),
                properties.getProperty("api.windows.close"),
                httpClient
        );

        DeviceController blinds = new HttpDeviceController(
                "blinds",
                properties.getProperty("api.blinds.raise"),
                properties.getProperty("api.blinds.lower"),
                httpClient
        );

        List<WeatherRule> rules = List.of(
                new RainRule(windows),
                new TemperatureWindowRule(windows),
                new BlindTemperatureRule(blinds),
                new StrongWindRule(windows, blinds),
                new ThunderStormRule(windows, blinds)
        );

        WeatherControlSystem system = new WeatherControlSystem(provider, rules);
        system.startWeatherMonitoring();
        system.shutdown();
    }

    public void startWeatherMonitoring() {
        System.out.println("Smart home WeatherControl started...");
        checkWeatherAndControl();
    }

    public void shutdown() {
        System.out.println("Shutting down system...");
    }

    private void checkWeatherAndControl() {
        try {
            WeatherData weather = weatherProvider.getCurrentWeather();
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            System.out.printf("[%s] Current weather: %.1f°C, %.1f km/h wind, condition: %s%n",
                    timestamp, weather.temperature(), weather.windSpeed(), weather.condition());
            rules.forEach(rule -> rule.evaluate(weather));
        } catch (Exception e) {
            System.err.println("Error fetching weather data: " + e.getMessage());
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream inputStream = WeatherControlSystem.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {
            if (inputStream == null) {
                throw new RuntimeException("Config file not found: " + CONFIG_FILE);
            }
            props.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config file: " + CONFIG_FILE, e);
        }
        return props;
    }
}
