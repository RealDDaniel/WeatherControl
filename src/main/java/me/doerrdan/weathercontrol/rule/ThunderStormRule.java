package me.doerrdan.weathercontrol.rule;

import me.doerrdan.weathercontrol.data.WeatherData;
import me.doerrdan.weathercontrol.device.DeviceController;

public class ThunderStormRule implements WeatherRule {

    private final DeviceController windows;
    private final DeviceController blinds;

    public ThunderStormRule(DeviceController windows, DeviceController blinds) {
        this.windows = windows;
        this.blinds = blinds;
    }

    @Override
    public void evaluate(WeatherData weather) {
        if (weather.condition().toLowerCase().contains("thunderstorm")) {
            System.out.println("WARNING: Thunderstorm - emergency mode activated");
            windows.close();
            blinds.close();
            System.out.println("Emergency mode: all openings secured");
        }
    }
}
