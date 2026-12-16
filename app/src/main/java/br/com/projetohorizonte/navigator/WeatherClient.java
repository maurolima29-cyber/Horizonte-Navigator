package br.com.projetohorizonte.navigator;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

final class WeatherClient {
    interface Callback { void onResult(String summary); }

    static void fetch(double latitude, double longitude, Callback callback) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            String result;
            try {
                String url = String.format(Locale.US,
                        "https://api.open-meteo.com/v1/forecast?latitude=%.5f&longitude=%.5f&current=temperature_2m,precipitation,rain,showers,weather_code,wind_speed_10m&timezone=auto",
                        latitude, longitude);
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(12000);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("User-Agent", "HorizonteNavigator/0.4");
                int code = connection.getResponseCode();
                if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                }
                JSONObject current = new JSONObject(body.toString()).getJSONObject("current");
                double temp = current.optDouble("temperature_2m", Double.NaN);
                double rain = current.optDouble("precipitation", 0);
                double wind = current.optDouble("wind_speed_10m", Double.NaN);
                int codeWeather = current.optInt("weather_code", -1);
                result = String.format(Locale.getDefault(), "%s • %.0f°C • chuva %.1f mm • vento %.0f km/h",
                        condition(codeWeather), temp, rain, wind);
            } catch (Exception e) {
                result = "Clima indisponível no momento";
            } finally {
                if (connection != null) connection.disconnect();
            }
            callback.onResult(result);
        }).start();
    }

    private static String condition(int code) {
        if (code == 0) return "Céu limpo";
        if (code <= 3 && code >= 1) return "Parcialmente nublado";
        if (code == 45 || code == 48) return "Neblina";
        if (code >= 51 && code <= 57) return "Garoa";
        if (code >= 61 && code <= 67) return "Chuva";
        if (code >= 71 && code <= 77) return "Neve";
        if (code >= 80 && code <= 82) return "Pancadas de chuva";
        if (code >= 85 && code <= 86) return "Pancadas de neve";
        if (code >= 95) return "Trovoadas";
        return "Condição não identificada";
    }
}
