package me.doerrdan.weathercontrol.rule;

import me.doerrdan.weathercontrol.data.WeatherData;

public interface WeatherRule {
    void evaluate(WeatherData weather);
}
