package br.com.projetohorizonte.navigator;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;
import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.layers.LineLayer;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.sources.GeoJsonSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity implements SensorEventListener, LocationListener {
    private static final int LOCATION_REQUEST = 41;
    private static final String MAP_STYLE = "https://tiles.openfreemap.org/styles/liberty";
    private static final LatLng RIO_DEFAULT = new LatLng(-22.8529, -43.2530);
    private static final String ROUTE_SOURCE = "horizonte-route-source";
    private static final String ROUTE_LAYER = "horizonte-route-layer";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private MapView mapView;
    private MapLibreMap map;
    private SensorManager sensorManager;
    private LocationManager locationManager;
    private TextView speedValue, headingValue, gpsValue, statusValue, routeSummary, nextInstruction;
    private EditText destinationInput;
    private Spinner modeSpinner;
    private LinearLayout alternativesRow;
    private Location lastLocation;
    private RoutePlanner.Point mapDestination;
    private List<RoutePlanner.RouteOption> routeOptions = new ArrayList<>();
    private int selectedRoute = -1;
    private boolean mapReady;
    private TextToSpeech speech;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        MapLibre.getInstance(this);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        speech = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) speech.setLanguage(new Locale("pt", "BR"));
        });
        buildCockpit(state);
        requestLocationIfNeeded();
    }

    private void buildCockpit(Bundle state) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(7, 17, 29));

        TextView title = new TextView(this);
        title.setText("HORIZONTE  /  NAVEGAÇÃO");
        title.setTextColor(Color.WHITE);
        title.setTextSize(17);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(16), dp(8), dp(16), dp(6));
        title.setTypeface(null, 1);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(42)));

        LinearLayout instruments = new LinearLayout(this);
        instruments.setOrientation(LinearLayout.HORIZONTAL);
        instruments.setPadding(dp(8), dp(3), dp(8), dp(7));
        instruments.setBackgroundColor(Color.rgb(12, 29, 46));
        speedValue = instrument(instruments, "VELOCIDADE", "-- km/h");
        headingValue = instrument(instruments, "PROA", "--- °");
        gpsValue = instrument(instruments, "GPS", "AGUARD.");
        root.addView(instruments, new LinearLayout.LayoutParams(-1, dp(76)));

        FrameLayout mapFrame = new FrameLayout(this);
        mapView = new MapView(this);
        mapView.onCreate(state);
        mapFrame.addView(mapView, new FrameLayout.LayoutParams(-1, -1));
        root.addView(mapFrame, new LinearLayout.LayoutParams(-1, 0, 1f));

        ScrollView bottomScroll = new ScrollView(this);
        bottomScroll.setFillViewport(false);
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(dp(10), dp(6), dp(10), dp(8));
        bottom.setBackgroundColor(Color.rgb(7, 17, 29));

        statusValue = new TextView(this);
        statusValue.setText("MAPA ONLINE • TOQUE E SEGURE NO MAPA PARA MARCAR UM DESTINO");
        statusValue.setTextColor(Color.rgb(119, 210, 235));
        statusValue.setTextSize(10);
        statusValue.setGravity(Gravity.CENTER);
        bottom.addView(statusValue, new LinearLayout.LayoutParams(-1, dp(27)));

        destinationInput = new EditText(this);
        destinationInput.setSingleLine(true);
        destinationInput.setTextColor(Color.WHITE);
        destinationInput.setHintTextColor(Color.rgb(160, 177, 190));
        destinationInput.setHint("Endereço ou local de destino");
        destinationInput.setTextSize(14);
        destinationInput.setPadding(dp(10), 0, dp(10), 0);
        destinationInput.setBackgroundColor(Color.rgb(24, 43, 59));
        bottom.addView(destinationInput, new LinearLayout.LayoutParams(-1, dp(46)));

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        modeSpinner = new Spinner(this);
        String[] modes = {"Carro", "Motocicleta (beta)", "A pé", "Transporte público (experimental)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, modes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modeSpinner.setAdapter(adapter);
        controls.addView(modeSpinner, new LinearLayout.LayoutParams(0, dp(48), 1f));

        Button calculate = new Button(this);
        calculate.setText("CALCULAR ROTAS");
        calculate.setTextSize(11);
        calculate.setOnClickListener(v -> calculateRoutes());
        controls.addView(calculate, new LinearLayout.LayoutParams(dp(150), dp(48)));
        bottom.addView(controls);

        routeSummary = new TextView(this);
        routeSummary.setText("Selecione um destino para comparar trajetos.");
        routeSummary.setTextColor(Color.WHITE);
        routeSummary.setTextSize(12);
        routeSummary.setPadding(dp(4), dp(4), dp(4), dp(4));
        bottom.addView(routeSummary, new LinearLayout.LayoutParams(-1, -2));

        HorizontalScrollView alternativesScroll = new HorizontalScrollView(this);
        alternativesRow = new LinearLayout(this);
        alternativesRow.setOrientation(LinearLayout.HORIZONTAL);
        alternativesScroll.addView(alternativesRow);
        bottom.addView(alternativesScroll, new LinearLayout.LayoutParams(-1, dp(48)));

        nextInstruction = new TextView(this);
        nextInstruction.setText("ORIENTAÇÃO: aguardando planejamento da rota");
        nextInstruction.setTextColor(Color.rgb(255, 213, 100));
        nextInstruction.setTextSize(13);
        nextInstruction.setPadding(dp(6), dp(6), dp(6), dp(6));
        bottom.addView(nextInstruction, new LinearLayout.LayoutParams(-1, -2));

        Button speak = new Button(this);
        speak.setText("OUVIR INSTRUÇÃO");
        speak.setOnClickListener(v -> speakCurrentInstruction());
        bottom.addView(speak, new LinearLayout.LayoutParams(-1, dp(42)));

        Button center = new Button(this);
        center.setText("CENTRALIZAR MINHA POSIÇÃO");
        center.setOnClickListener(v -> centerOnUser());
        bottom.addView(center, new LinearLayout.LayoutParams(-1, dp(42)));

        bottomScroll.addView(bottom);
        root.addView(bottomScroll, new LinearLayout.LayoutParams(-1, dp(258)));
        setContentView(root);

        mapView.getMapAsync(mapLibreMap -> {
            map = mapLibreMap;
            map.setStyle(new Style.Builder().fromUri(MAP_STYLE), style -> {
                mapReady = true;
                map.setCameraPosition(new CameraPosition.Builder().target(RIO_DEFAULT).zoom(12.0).build());
                statusValue.setText("MAPA ONLINE • OPENFREEMAP / OPENSTREETMAP");
                map.addOnMapLongClickListener(point -> {
                    mapDestination = new RoutePlanner.Point(point.getLatitude(), point.getLongitude());
                    destinationInput.setText("");
                    statusValue.setText(String.format(Locale.getDefault(),
                            "DESTINO MARCADO • %.5f, %.5f", point.getLatitude(), point.getLongitude()));
                    Toast.makeText(this, "Destino marcado. Toque em CALCULAR ROTAS.", Toast.LENGTH_SHORT).show();
                    return true;
                });
                if (lastLocation != null) centerOnUser();
            });
        });
    }

    private TextView instrument(LinearLayout parent, String label, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setBackgroundColor(Color.rgb(20, 43, 64));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(65), 1f);
        cp.setMargins(dp(3), 0, dp(3), 0);
        parent.addView(card, cp);
        TextView heading = new TextView(this);
        heading.setText(label);
        heading.setTextColor(Color.rgb(150, 183, 205));
        heading.setTextSize(10);
        card.addView(heading);
        TextView reading = new TextView(this);
        reading.setText(value);
        reading.setTextColor(Color.WHITE);
        reading.setTextSize(17);
        reading.setTypeface(null, 1);
        card.addView(reading);
        return reading;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    private void calculateRoutes() {
        if (lastLocation == null) {
            Toast.makeText(this, "Aguardando posição GPS. Ative a localização e tente novamente.", Toast.LENGTH_LONG).show();
            return;
        }
        String address = destinationInput.getText().toString().trim();
        if (address.isEmpty() && mapDestination == null) {
            Toast.makeText(this, "Informe um endereço ou toque e segure no mapa para marcar o destino.", Toast.LENGTH_LONG).show();
            return;
        }
        String costing;
        switch (modeSpinner.getSelectedItemPosition()) {
            case 1: costing = "motorcycle"; break;
            case 2: costing = "pedestrian"; break;
            case 3: costing = "multimodal"; break;
            default: costing = "auto";
        }
        statusValue.setText("CALCULANDO • CONSULTA GRATUITA DE ROTAS");
        routeSummary.setText("Consultando alternativas de trajeto...");
        alternativesRow.removeAllViews();
        selectedRoute = -1;
        RoutePlanner.calculate(lastLocation, mapDestination, address, costing, new RoutePlanner.Callback() {
            @Override public void onSuccess(List<RoutePlanner.RouteOption> routes, String destinationLabel) {
                mainHandler.post(() -> {
                    routeOptions = routes;
                    routeSummary.setText("DESTINO: " + destinationLabel + " • " + routes.size() + " opção(ões) retornada(s)");
                    statusValue.setText("ROTAS CALCULADAS • ESCOLHA UMA ALTERNATIVA");
                    for (int i = 0; i < routes.size(); i++) {
                        final int index = i;
                        Button choice = new Button(MainActivity.this);
                        choice.setText(routes.get(i).label(i));
                        choice.setTextSize(10);
                        choice.setOnClickListener(v -> selectRoute(index));
                        alternativesRow.addView(choice, new LinearLayout.LayoutParams(-2, dp(44)));
                    }
                    selectRoute(0);
                });
            }
            @Override public void onError(String message) {
                mainHandler.post(() -> {
                    statusValue.setText("NÃO FOI POSSÍVEL CALCULAR A ROTA");
                    routeSummary.setText(message);
                    nextInstruction.setText("Verifique a conexão e tente novamente. Nenhum serviço pago será acionado.");
                });
            }
        });
    }

    private void selectRoute(int index) {
        if (index < 0 || index >= routeOptions.size() || map == null || !mapReady) return;
        selectedRoute = index;
        RoutePlanner.RouteOption route = routeOptions.get(index);
        drawRoute(route);
        routeSummary.setText(String.format(Locale.getDefault(),
                "ROTA %d SELECIONADA • %.1f km • aproximadamente %d min",
                index + 1, route.distanceKm, Math.round(route.durationMinutes)));
        if (!route.steps.isEmpty()) {
            nextInstruction.setText("PRÓXIMA ORIENTAÇÃO: " + route.steps.get(0).instruction);
        } else {
            nextInstruction.setText("Rota desenhada. Instruções detalhadas não foram fornecidas pelo servidor.");
        }
        statusValue.setText("ROTA PREVIEW • CONFIRA AS CONDIÇÕES REAIS DA VIA");
    }

    private void drawRoute(RoutePlanner.RouteOption route) {
        try {
            Style style = map.getStyle();
            if (style == null) return;
            if (style.getLayer(ROUTE_LAYER) != null) style.removeLayer(ROUTE_LAYER);
            if (style.getSource(ROUTE_SOURCE) != null) style.removeSource(ROUTE_SOURCE);
            style.addSource(new GeoJsonSource(ROUTE_SOURCE, route.geoJson));
            LineLayer line = new LineLayer(ROUTE_LAYER, ROUTE_SOURCE);
            line.withProperties(
                    PropertyFactory.lineColor(Color.rgb(0, 210, 255)),
                    PropertyFactory.lineWidth(5f),
                    PropertyFactory.lineCap("round"),
                    PropertyFactory.lineJoin("round")
            );
            style.addLayer(line);

            LatLngBounds.Builder bounds = new LatLngBounds.Builder();
            for (RoutePlanner.Point p : route.points) bounds.include(new LatLng(p.lat, p.lon));
            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), dp(42)));
        } catch (Exception e) {
            Toast.makeText(this, "A rota foi recebida, mas não pôde ser desenhada no mapa.", Toast.LENGTH_LONG).show();
        }
    }

    private void speakCurrentInstruction() {
        if (selectedRoute < 0 || selectedRoute >= routeOptions.size()) {
            Toast.makeText(this, "Calcule e selecione uma rota primeiro.", Toast.LENGTH_SHORT).show();
            return;
        }
        RoutePlanner.RouteOption route = routeOptions.get(selectedRoute);
        if (route.steps.isEmpty()) return;
        String text = route.steps.get(0).instruction;
        if (speech != null) speech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "horizonte-route-step");
    }

    private void requestLocationIfNeeded() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            startLocation();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_REQUEST);
        }
    }

    private void startLocation() {
        try {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, this);
                Location recent = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (recent != null) onLocationChanged(recent);
            } else if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 3000L, 5f, this);
                Location recent = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                if (recent != null) onLocationChanged(recent);
            }
        } catch (SecurityException ignored) {
            if (gpsValue != null) gpsValue.setText("SEM ACESSO");
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == LOCATION_REQUEST) {
            boolean granted = false;
            for (int result : results) if (result == PackageManager.PERMISSION_GRANTED) granted = true;
            if (granted) startLocation();
            else {
                gpsValue.setText("DESLIGADO");
                statusValue.setText("LOCALIZAÇÃO NÃO AUTORIZADA • MAPA DISPONÍVEL");
            }
        }
    }

    @Override public void onLocationChanged(Location location) {
        lastLocation = location;
        if (speedValue != null) speedValue.setText(location.hasSpeed()
                ? String.format(Locale.getDefault(), "%.0f km/h", location.getSpeed() * 3.6f) : "-- km/h");
        if (gpsValue != null) gpsValue.setText(location.hasAccuracy()
                ? String.format(Locale.getDefault(), "±%.0f m", location.getAccuracy()) : "ATIVO");
        if (mapReady && map != null && map.getCameraPosition().zoom < 13.0) centerOnUser();
    }

    private void centerOnUser() {
        if (!mapReady || map == null) return;
        LatLng target = lastLocation == null ? RIO_DEFAULT :
                new LatLng(lastLocation.getLatitude(), lastLocation.getLongitude());
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 16.0));
    }

    @Override protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
        Sensor rotation = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        if (rotation != null) sensorManager.registerListener(this, rotation, SensorManager.SENSOR_DELAY_UI);
        else if (headingValue != null) headingValue.setText("N/D");
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) startLocation();
    }

    @Override protected void onPause() {
        if (mapView != null) mapView.onPause();
        sensorManager.unregisterListener(this);
        try { locationManager.removeUpdates(this); } catch (Exception ignored) { }
        super.onPause();
    }

    @Override protected void onStart() { super.onStart(); if (mapView != null) mapView.onStart(); }
    @Override protected void onStop() { if (mapView != null) mapView.onStop(); super.onStop(); }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapView != null) mapView.onLowMemory(); }
    @Override protected void onDestroy() {
        if (mapView != null) mapView.onDestroy();
        if (speech != null) { speech.stop(); speech.shutdown(); }
        super.onDestroy();
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (mapView != null) mapView.onSaveInstanceState(out);
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ROTATION_VECTOR) {
            float[] matrix = new float[9];
            float[] orientation = new float[3];
            SensorManager.getRotationMatrixFromVector(matrix, event.values);
            SensorManager.getOrientation(matrix, orientation);
            int degrees = (int) ((Math.toDegrees(orientation[0]) + 360.0) % 360.0);
            if (headingValue != null) headingValue.setText(String.format(Locale.getDefault(), "%03d °", degrees));
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
    @Override public void onProviderEnabled(String provider) { }
    @Override public void onProviderDisabled(String provider) { if (gpsValue != null) gpsValue.setText("INDISP."); }
}
