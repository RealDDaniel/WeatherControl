package me.doerrdan.weathercontrol.rule;

import me.doerrdan.weathercontrol.data.WeatherData;
import me.doerrdan.weathercontrol.device.DeviceController;

public class RainRule implements WeatherRule {

    private final DeviceController windows;

    public RainRule(DeviceController windows) {
        this.windows = windows;
    }

    @Override
    public void evaluate(WeatherData weather) {
        if (weather.condition().contains("rain")) {
            System.out.println("ACTION: Close windows - rain detected");
            windows.close();
        }
    }
}
