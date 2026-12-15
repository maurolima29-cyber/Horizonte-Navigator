package br.com.projetohorizonte.navigator;

import android.location.Location;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class RoutePlanner {
    private static final String GEOCODER = "https://nominatim.openstreetmap.org/search";
    private static final String ROUTER = "https://valhalla1.openstreetmap.de/route";
    private static final String CLIENT_ID = "HorizonteNavigator (github.com/maurolima29-cyber/Horizonte-Navigator)";
    private static long lastGeocodeAt = 0L;

    interface Callback {
        void onSuccess(List<RouteOption> routes, String destinationLabel);
        void onError(String message);
    }

    static final class Point {
        final double lat;
        final double lon;
        Point(double lat, double lon) { this.lat = lat; this.lon = lon; }
    }

    static final class Step {
        final String instruction;
        final double distanceMeters;
        final double durationSeconds;
        final Point point;
        Step(String instruction, double distanceMeters, double durationSeconds, Point point) {
            this.instruction = instruction;
            this.distanceMeters = distanceMeters;
            this.durationSeconds = durationSeconds;
            this.point = point;
        }
    }

    static final class RouteOption {
        final String geoJson;
        final List<Point> points;
        final List<Step> steps;
        final double distanceKm;
        final double durationMinutes;
        RouteOption(String geoJson, List<Point> points, List<Step> steps,
                    double distanceKm, double durationMinutes) {
            this.geoJson = geoJson;
            this.points = points;
            this.steps = steps;
            this.distanceKm = distanceKm;
            this.durationMinutes = durationMinutes;
        }
        String label(int index) {
            return String.format(Locale.getDefault(), "ROTA %d  •  %.1f km  •  %d min",
                    index + 1, distanceKm, Math.round(durationMinutes));
        }
    }

    static void calculate(Location origin, Point mapDestination, String address,
                          String costing, Callback callback) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                Point destination = mapDestination;
                String destinationLabel = address;
                if (address != null && !address.trim().isEmpty()) {
                    destination = geocode(address.trim());
                    destinationLabel = address.trim();
                }
                if (destination == null) throw new Exception("Escolha um destino no mapa ou informe um endereço.");
                JSONObject request = new JSONObject();
                JSONArray locations = new JSONArray();
                locations.put(new JSONObject().put("lat", origin.getLatitude()).put("lon", origin.getLongitude()));
                locations.put(new JSONObject().put("lat", destination.lat).put("lon", destination.lon));
                request.put("locations", locations);
                request.put("costing", costing);
                request.put("units", "kilometers");
                request.put("language", "pt-BR");
                request.put("format", "osrm");
                request.put("shape_format", "geojson");
                request.put("directions_type", "instructions");
                request.put("alternates", 2);
                request.put("banner_instructions", true);
                request.put("voice_instructions", true);

                connection = (HttpURLConnection) new URL(ROUTER).openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(25000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("X-Client-Id", CLIENT_ID);
                byte[] payload = request.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream out = connection.getOutputStream()) { out.write(payload); }
                int code = connection.getResponseCode();
                InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
                String body = readAll(stream);
                if (code < 200 || code >= 300) {
                    throw new Exception("O serviço gratuito de rotas respondeu HTTP " + code + ". Tente novamente mais tarde.");
                }
                JSONObject response = new JSONObject(body);
                JSONArray routes = response.optJSONArray("routes");
                if (routes == null || routes.length() == 0) {
                    String detail = response.optString("message", "Não foi encontrada uma rota para esse destino.");
                    throw new Exception(detail);
                }
                List<RouteOption> parsed = new ArrayList<>();
                for (int i = 0; i < routes.length(); i++) {
                    RouteOption option = parseRoute(routes.getJSONObject(i));
                    if (option != null && option.points.size() > 1) parsed.add(option);
                }
                if (parsed.isEmpty()) throw new Exception("O serviço não retornou uma geometria de rota válida.");
                final String label = destinationLabel == null || destinationLabel.isEmpty()
                        ? String.format(Locale.getDefault(), "%.5f, %.5f", destination.lat, destination.lon)
                        : destinationLabel;
                callback.onSuccess(parsed, label);
            } catch (Exception e) {
                callback.onError(e.getMessage() == null ? "Falha ao calcular a rota." : e.getMessage());
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }

    private static synchronized Point geocode(String address) throws Exception {
        long wait = 1100L - (System.currentTimeMillis() - lastGeocodeAt);
        if (wait > 0) Thread.sleep(wait);
        lastGeocodeAt = System.currentTimeMillis();
        String query = URLEncoder.encode(address, "UTF-8");
        URL url = new URL(GEOCODER + "?format=jsonv2&limit=1&q=" + query);
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        try {
            c.setConnectTimeout(12000);
            c.setReadTimeout(15000);
            c.setRequestProperty("Accept", "application/json");
            c.setRequestProperty("User-Agent", CLIENT_ID);
            int code = c.getResponseCode();
            if (code == 429) throw new Exception("A busca de endereços está temporariamente limitada. Aguarde antes de tentar novamente.");
            if (code < 200 || code >= 300) throw new Exception("Não foi possível consultar o endereço agora.");
            JSONArray results = new JSONArray(readAll(c.getInputStream()));
            if (results.length() == 0) throw new Exception("Endereço não encontrado. Tente informar rua, número e cidade ou escolha o destino tocando no mapa.");
            JSONObject first = results.getJSONObject(0);
            return new Point(Double.parseDouble(first.getString("lat")), Double.parseDouble(first.getString("lon")));
        } finally {
            c.disconnect();
        }
    }

    private static RouteOption parseRoute(JSONObject route) throws Exception {
        JSONObject geometry = route.optJSONObject("geometry");
        List<Point> points = new ArrayList<>();
        String geoJson;
        if (geometry != null && "LineString".equals(geometry.optString("type"))) {
            JSONArray coordinates = geometry.getJSONArray("coordinates");
            for (int i = 0; i < coordinates.length(); i++) {
                JSONArray pair = coordinates.getJSONArray(i);
                points.add(new Point(pair.getDouble(1), pair.getDouble(0)));
            }
            geoJson = new JSONObject().put("type", "Feature")
                    .put("properties", new JSONObject()).put("geometry", geometry).toString();
        } else if (route.optString("geometry").length() > 0) {
            points = decodePolyline6(route.getString("geometry"));
            JSONArray coordinates = new JSONArray();
            for (Point p : points) coordinates.put(new JSONArray().put(p.lon).put(p.lat));
            JSONObject line = new JSONObject().put("type", "LineString").put("coordinates", coordinates);
            geoJson = new JSONObject().put("type", "Feature").put("properties", new JSONObject())
                    .put("geometry", line).toString();
        } else {
            return null;
        }

        List<Step> steps = new ArrayList<>();
        JSONArray legs = route.optJSONArray("legs");
        if (legs != null) {
            for (int i = 0; i < legs.length(); i++) {
                JSONArray routeSteps = legs.getJSONObject(i).optJSONArray("steps");
                if (routeSteps == null) continue;
                for (int j = 0; j < routeSteps.length(); j++) {
                    JSONObject s = routeSteps.getJSONObject(j);
                    JSONObject maneuver = s.optJSONObject("maneuver");
                    String instruction = buildInstruction(maneuver, s.optString("name", ""));
                    Point p = null;
                    if (maneuver != null) {
                        JSONArray loc = maneuver.optJSONArray("location");
                        if (loc != null && loc.length() >= 2) p = new Point(loc.getDouble(1), loc.getDouble(0));
                    }
                    steps.add(new Step(instruction, s.optDouble("distance", 0),
                            s.optDouble("duration", 0), p));
                }
            }
        }
        double distanceMeters = route.optDouble("distance", 0);
        double durationSeconds = route.optDouble("duration", 0);
        return new RouteOption(geoJson, points, steps, distanceMeters / 1000.0, durationSeconds / 60.0);
    }

    private static String buildInstruction(JSONObject maneuver, String road) {
        if (maneuver == null) return road.isEmpty() ? "Siga pela rota indicada." : "Siga por " + road + ".";
        String type = maneuver.optString("type", "");
        String modifier = maneuver.optString("modifier", "");
        String action;
        if ("depart".equals(type)) action = "Inicie o trajeto";
        else if ("arrive".equals(type)) action = "Você chegou ao destino";
        else if ("roundabout".equals(type) || "rotary".equals(type)) action = "Na rotatória, siga pela saída indicada";
        else if ("merge".equals(type)) action = "Entre na via";
        else if ("fork".equals(type)) action = "Na bifurcação, mantenha-se " + side(modifier);
        else if ("on ramp".equals(type)) action = "Acesse a alça";
        else if ("off ramp".equals(type)) action = "Saia pela alça";
        else if ("continue".equals(type) || "new name".equals(type)) action = "Continue em frente";
        else if ("turn".equals(type) || "end of road".equals(type)) action = "Vire " + side(modifier);
        else if ("uturn".equals(type)) action = "Faça o retorno";
        else action = "Siga pela orientação da rota";
        if (!road.isEmpty() && !"arrive".equals(type)) action += " para " + road;
        return action + ".";
    }

    private static String side(String modifier) {
        if (modifier.contains("left")) return "à esquerda";
        if (modifier.contains("right")) return "à direita";
        if (modifier.contains("straight")) return "em frente";
        return "pela via indicada";
    }

    private static List<Point> decodePolyline6(String encoded) {
        List<Point> points = new ArrayList<>();
        int index = 0, lat = 0, lon = 0;
        while (index < encoded.length()) {
            int[] a = decodeValue(encoded, index); lat += a[0]; index = a[1];
            int[] b = decodeValue(encoded, index); lon += b[0]; index = b[1];
            points.add(new Point(lat / 1e6, lon / 1e6));
        }
        return points;
    }

    private static int[] decodeValue(String s, int index) {
        int result = 0, shift = 0, b;
        do {
            b = s.charAt(index++) - 63;
            result |= (b & 0x1f) << shift;
            shift += 5;
        } while (b >= 0x20 && index < s.length());
        int value = (result & 1) != 0 ? ~(result >> 1) : (result >> 1);
        return new int[]{value, index};
    }

    private static String readAll(InputStream in) throws Exception {
        if (in == null) return "";
        StringBuilder out = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) out.append(line);
        }
        return out.toString();
    }
}
