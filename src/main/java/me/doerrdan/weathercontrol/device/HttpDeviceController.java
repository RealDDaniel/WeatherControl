package me.doerrdan.weathercontrol.device;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HttpDeviceController implements DeviceController {

    private static final int DEVICE_COUNT = 12;

    private final String name;
    private final String openUrl;
    private final String closeUrl;
    private final HttpClient httpClient;

    public HttpDeviceController(String name, String openUrl, String closeUrl, HttpClient httpClient) {
        this.name = name;
        this.openUrl = openUrl;
        this.closeUrl = closeUrl;
        this.httpClient = httpClient;
    }

    @Override
    public void open() {
        sendCommands("open", openUrl);
    }

    @Override
    public void close() {
        sendCommands("close", closeUrl);
    }

    private void sendCommands(String action, String baseUrl) {
        System.out.printf("Sending [%s %s] to %d devices%n", name, action, DEVICE_COUNT);
        for (int i = 1; i <= DEVICE_COUNT; i++) {
            sendCommand(baseUrl + i, i);
        }
    }

    private void sendCommand(String url, int deviceIndex) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            System.out.printf("  [%s #%d] -> HTTP %d%n", name, deviceIndex, response.statusCode());
        } catch (IOException | InterruptedException e) {
            System.err.printf("  [%s #%d] failed: %s%n", name, deviceIndex, e.getMessage());
        }
    }
}
