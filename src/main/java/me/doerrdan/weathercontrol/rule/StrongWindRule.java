package me.doerrdan.weathercontrol.rule;

import me.doerrdan.weathercontrol.data.WeatherData;
import me.doerrdan.weathercontrol.device.DeviceController;

public class StrongWindRule implements WeatherRule {

    private static final double WIND_SPEED_THRESHOLD = 50.0;

    private final DeviceController windows;
    private final DeviceController blinds;

    public StrongWindRule(DeviceController windows, DeviceController blinds) {
        this.windows = windows;
        this.blinds = blinds;
    }

    @Override
    public void evaluate(WeatherData weather) {
        if (weather.windSpeed() > WIND_SPEED_THRESHOLD) {
            System.out.println("WARNING: Strong wind - close windows and blinds");
            windows.close();
            blinds.close();
        }
    }
}
