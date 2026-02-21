package me.doerrdan.weathercontrol.data;

public record WeatherData(
        double temperature,
        double humidity,
        double windSpeed,
        double precipitation,
        String condition,
        int weatherCode
) {
}
