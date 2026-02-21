# WeatherControl

A smart home automation system that monitors real-time weather conditions and automatically controls home devices — such as windows and blinds — based on configurable rules.

## Overview

WeatherControl fetches current weather data from an external API and evaluates a set of rules to determine whether connected devices should be opened, closed, raised, or lowered. It is designed to be lightweight, rule-driven, and easily extensible.

## Features

- Fetches live weather data via a configurable HTTP-based weather API
- Controls smart home devices (windows, blinds) through HTTP endpoints
- Rule-based evaluation engine supporting multiple conditions:
    - **RainRule** — closes windows when it's raining
    - **TemperatureWindowRule** — opens or closes windows based on temperature thresholds
    - **BlindTemperatureRule** — adjusts blinds based on temperature (e.g. to reduce solar heat gain)
    - **StrongWindRule** — closes windows and lowers blinds during high wind speeds
    - **ThunderStormRule** — closes windows and lowers blinds during thunderstorms
- Timestamped console logging of current weather and system events

## Requirements

- Java 11 or higher (uses `java.net.http.HttpClient`)
- A `config.properties` file on the classpath

## Configuration

Create a `config.properties` file in `src/main/resources/` with the following keys:

```properties
# Weather API
weather.api.url=https://your-weather-api.example.com/current
weather.api.key=your_api_key_here

# Windows device endpoints
api.windows.open=http://your-smarthome/api/windows/open
api.windows.close=http://your-smarthome/api/windows/close

# Blinds device endpoints
api.blinds.raise=http://your-smarthome/api/blinds/raise
api.blinds.lower=http://your-smarthome/api/blinds/lower
```

## Project Structure

```
me.doerrdan.weathercontrol
├── WeatherControlSystem.java       # Entry point and orchestrator
├── data
│   └── WeatherData.java            # Weather data record/model
├── device
│   ├── DeviceController.java       # Device controller interface
│   └── HttpDeviceController.java   # HTTP-based device controller
├── provider
│   ├── WeatherProvider.java        # Weather provider interface
│   └── ApiWeatherProvider.java     # HTTP-based weather provider
└── rule
    ├── WeatherRule.java            # Rule interface
    ├── RainRule.java
    ├── TemperatureWindowRule.java
    ├── BlindTemperatureRule.java
    ├── StrongWindRule.java
    └── ThunderStormRule.java
```

## How It Works

1. On startup, `WeatherControlSystem` loads configuration from `config.properties`.
2. It builds an `HttpClient` and wires up the `ApiWeatherProvider` and two `HttpDeviceController` instances (windows and blinds).
3. The five weather rules are instantiated with references to the relevant device controllers.
4. `startWeatherMonitoring()` is called, which fetches the current weather and runs each rule against it.
5. Each rule independently decides whether to act on its assigned device(s).
6. The system logs the current conditions to stdout with a timestamp, then shuts down.

## Extending the System

To add a new rule, implement the `WeatherRule` interface and add it to the rules list in `WeatherControlSystem.main()`:

```java
public class HumidityRule implements WeatherRule {
    @Override
    public void evaluate(WeatherData weather) {
        // your logic here
    }
}
```

To support a new device type, implement the `DeviceController` interface and instantiate it alongside the existing controllers.
