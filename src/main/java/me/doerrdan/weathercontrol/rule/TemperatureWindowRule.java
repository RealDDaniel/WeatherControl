package me.doerrdan.weathercontrol.rule;

import me.doerrdan.weathercontrol.data.WeatherData;
import me.doerrdan.weathercontrol.device.DeviceController;

public class TemperatureWindowRule implements WeatherRule {

    private static final double MAX_COMFORTABLE_TEMP = 25.0;
    private static final double MIN_COMFORTABLE_TEMP = 15.0;

    private final DeviceController windows;

    public TemperatureWindowRule(DeviceController windows) {
        this.windows = windows;
    }

    @Override
    public void evaluate(WeatherData weather) {
        if (weather.temperature() > MAX_COMFORTABLE_TEMP || weather.temperature() < MIN_COMFORTABLE_TEMP) {
            System.out.println("ACTION: Close windows - temperature outside comfort range");
            windows.close();
        } else {
            System.out.println("ACTION: Open windows - pleasant temperature");
            windows.open();
        }
    }
}
