package me.doerrdan.weathercontrol.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import me.doerrdan.weathercontrol.data.WeatherData;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Properties;

public class ApiWeatherProvider implements WeatherProvider {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String latitude;
    private final String longitude;
    private final String baseUrl;

    public ApiWeatherProvider(HttpClient httpClient, Properties properties) {
        this.httpClient = httpClient;
        this.objectMapper = new ObjectMapper();
        this.latitude = properties.getProperty("latitude");
        this.longitude = properties.getProperty("longitude");
        this.baseUrl = properties.getProperty("api.base.url");
    }

    @Override
    public WeatherData getCurrentWeather() throws IOException, InterruptedException {
        final String url = baseUrl
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current_weather=true";

        System.out.println("API call: " + url);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode current = root.path("current_weather");

            double temperature = current.path("temperature").asDouble();
            double windSpeed = current.path("windspeed").asDouble();
            int weatherCode = current.path("weathercode").asInt();

            String condition = mapWeatherCodeToCondition(weatherCode);

            return new WeatherData(temperature, 0, windSpeed, 0, condition, weatherCode);
        } else {
            throw new IOException("API error: " + response.statusCode());
        }
    }

    private String mapWeatherCodeToCondition(int code) {
        return switch (code) {
            case 0 -> "clear";
            case 1, 2, 3 -> "partly cloudy";
            case 45, 48 -> "fog";
            case 51, 53, 55 -> "drizzle";
            case 61, 63, 65 -> "rain";
            case 66, 67 -> "freezing rain";
            case 71, 73, 75, 77 -> "snow";
            case 80, 81, 82 -> "showers";
            case 95 -> "thunderstorm";
            case 96, 99 -> "thunderstorm with hail";
            default -> "unknown";
        };
    }
}
