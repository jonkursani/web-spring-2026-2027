package dev.jonkursani.hello.web;

import dev.jonkursani.hello.dto.OpenMeteoResponse;
import dev.jonkursani.hello.dto.WeatherResponse;
import dev.jonkursani.hello.service.NotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    // 1. klienti i API-së tjetër
    private final RestClient openMeteo = RestClient.create("https://api.open-meteo.com");

    record Coordinates(double latitude, double longitude) {
    }

    // koordinatat nga geocoding-api.open-meteo.com, të rrumbullakosura në dy shifra
    private static final Map<String, Coordinates> CITIES = Map.of(
            "Prishtina", new Coordinates(42.66, 21.17),
            "Prizren", new Coordinates(42.21, 20.74),
            "Peja", new Coordinates(42.66, 20.29),
            "Gjakova", new Coordinates(42.38, 20.43),
            "Mitrovica", new Coordinates(42.88, 20.87),
            "Ferizaj", new Coordinates(42.37, 21.16)
    );

    // ?city=Prizren
    @GetMapping
    public WeatherResponse weather(@RequestParam(defaultValue = "Prishtina") String city) {
        Coordinates c = CITIES.get(city);

        if (c == null) {
            throw new NotFoundException("Qyteti nuk u gjet");
        }

        // 2. kërkesa GET, parametrat në URL
        var response = openMeteo.get()
                .uri(uri -> uri.path("/v1/forecast")
                        .queryParam("latitude", c.latitude())
                        .queryParam("longitude", c.longitude())
                        .queryParam("current", "temperature_2m,wind_speed_10m")
                        .queryParam("timezone", "auto")
                        .build()
                ).retrieve()
                // 3. JSON-i i tyre bëhet record
                .body(OpenMeteoResponse.class);

        // 4. nga record-i i tyre te DTO-ja jonë
        var now = response.current();
        return new WeatherResponse(city, now.temperature(), now.wind(), now.time());
    }

}
