package me.doerrdan.weathercontrol.provider;

import me.doerrdan.weathercontrol.data.WeatherData;

import java.io.IOException;

public interface WeatherProvider {
    WeatherData getCurrentWeather() throws IOException, InterruptedException;
}
