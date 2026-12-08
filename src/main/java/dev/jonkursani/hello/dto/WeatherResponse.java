package dev.jonkursani.hello.dto;

// JSON-i ynë: klienti s'ka pse ta dijë që moti vjen nga Open-Meteo
public record WeatherResponse(String city, double temperature, double wind, String time) {
}
