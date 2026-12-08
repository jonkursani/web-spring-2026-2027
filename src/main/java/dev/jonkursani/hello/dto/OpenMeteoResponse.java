package dev.jonkursani.hello.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenMeteoResponse(Current current) {
    public record Current(
        String time,
        // emri në JSON ≠ emri në Java
        @JsonProperty("temperature_2m")
        double temperature,
        @JsonProperty("wind_speed_10m")
        double wind) {
    }
}