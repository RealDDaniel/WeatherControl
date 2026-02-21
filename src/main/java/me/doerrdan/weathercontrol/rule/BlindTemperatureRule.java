package me.doerrdan.weathercontrol.rule;

import me.doerrdan.weathercontrol.data.WeatherData;
import me.doerrdan.weathercontrol.device.DeviceController;

public class BlindTemperatureRule implements WeatherRule {

    private static final double HIGH_TEMP_THRESHOLD = 23.0;
    private static final double LOW_TEMP_THRESHOLD = 18.0;

    private final DeviceController blinds;

    public BlindTemperatureRule(DeviceController blinds) {
        this.blinds = blinds;
    }

    @Override
    public void evaluate(WeatherData weather) {
        if (weather.temperature() > HIGH_TEMP_THRESHOLD) {
            System.out.println("ACTION: Lower blinds - high temperature");
            blinds.close();
        } else if (weather.temperature() < LOW_TEMP_THRESHOLD) {
            System.out.println("ACTION: Raise blinds - cool");
            blinds.open();
        }
    }
}
