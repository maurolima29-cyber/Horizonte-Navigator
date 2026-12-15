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
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.Style;

import java.util.Locale;

public class MainActivity extends Activity implements SensorEventListener, LocationListener {
    private static final int LOCATION_REQUEST = 41;
    private static final String MAP_STYLE = "https://tiles.openfreemap.org/styles/liberty";
    private static final LatLng RIO_DEFAULT = new LatLng(-22.8529, -43.2530);

    private MapView mapView;
    private MapLibreMap map;
    private SensorManager sensorManager;
    private LocationManager locationManager;
    private TextView speedValue;
    private TextView headingValue;
    private TextView gpsValue;
    private TextView statusValue;
    private Location lastLocation;
    private boolean mapReady;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        MapLibre.getInstance(this);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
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
        title.setPadding(dp(16), dp(10), dp(16), dp(8));
        title.setTypeface(null, 1);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(46)));

        LinearLayout instruments = new LinearLayout(this);
        instruments.setOrientation(LinearLayout.HORIZONTAL);
        instruments.setPadding(dp(8), dp(4), dp(8), dp(8));
        instruments.setBackgroundColor(Color.rgb(12, 29, 46));
        speedValue = instrument(instruments, "VELOCIDADE", "--", "km/h");
        headingValue = instrument(instruments, "PROA", "---", "°");
        gpsValue = instrument(instruments, "GPS", "AGUARD.", "");
        root.addView(instruments, new LinearLayout.LayoutParams(-1, dp(82)));

        FrameLayout mapFrame = new FrameLayout(this);
        mapView = new MapView(this);
        mapView.onCreate(state);
        mapFrame.addView(mapView, new FrameLayout.LayoutParams(-1, -1));
        root.addView(mapFrame, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(dp(12), dp(8), dp(12), dp(10));
        bottom.setBackgroundColor(Color.rgb(7, 17, 29));

        statusValue = new TextView(this);
        statusValue.setText("MAPA ABERTO • AGUARDANDO LOCALIZAÇÃO");
        statusValue.setTextColor(Color.rgb(119, 210, 235));
        statusValue.setTextSize(11);
        statusValue.setGravity(Gravity.CENTER);
        bottom.addView(statusValue, new LinearLayout.LayoutParams(-1, dp(25)));

        Button center = new Button(this);
        center.setText("CENTRALIZAR MINHA POSIÇÃO");
        center.setOnClickListener(v -> centerOnUser());
        bottom.addView(center, new LinearLayout.LayoutParams(-1, dp(48)));
        root.addView(bottom, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);

        mapView.getMapAsync(mapLibreMap -> {
            map = mapLibreMap;
            map.setStyle(new Style.Builder().fromUri(MAP_STYLE), style -> {
                mapReady = true;
                map.setCameraPosition(new CameraPosition.Builder()
                        .target(RIO_DEFAULT).zoom(12.0).build());
                statusValue.setText("MAPA ONLINE • OPENFREEMAP / OPENSTREETMAP");
                if (lastLocation != null) centerOnUser();
            });
        });
    }

    private TextView instrument(LinearLayout parent, String label, String value, String unit) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setBackgroundColor(Color.rgb(20, 43, 64));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(68), 1f);
        cp.setMargins(dp(3), 0, dp(3), 0);
        parent.addView(card, cp);

        TextView heading = new TextView(this);
        heading.setText(label);
        heading.setTextColor(Color.rgb(150, 183, 205));
        heading.setTextSize(10);
        card.addView(heading);

        TextView reading = new TextView(this);
        reading.setText(value + (unit.isEmpty() ? "" : " " + unit));
        reading.setTextColor(Color.WHITE);
        reading.setTextSize(19);
        reading.setTypeface(null, 1);
        card.addView(reading);
        return reading;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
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
            gpsValue.setText("SEM ACESSO");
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
        if (location.hasSpeed()) speedValue.setText(String.format(Locale.getDefault(), "%.0f km/h", location.getSpeed() * 3.6f));
        else speedValue.setText("-- km/h");
        gpsValue.setText(location.hasAccuracy()
                ? String.format(Locale.getDefault(), "±%.0f m", location.getAccuracy()) : "ATIVO");
        if (mapReady && map != null && map.getCameraPosition().zoom < 13.0) centerOnUser();
        statusValue.setText("GPS ATIVO • PRECISÃO " +
                (location.hasAccuracy() ? String.format(Locale.getDefault(), "%.0f m", location.getAccuracy()) : "N/D"));
    }

    private void centerOnUser() {
        if (!mapReady || map == null) return;
        LatLng target = lastLocation == null ? RIO_DEFAULT :
                new LatLng(lastLocation.getLatitude(), lastLocation.getLongitude());
        map.animateCamera(org.maplibre.android.camera.CameraUpdateFactory.newLatLngZoom(target, 16.0));
    }

    @Override protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
        Sensor rotation = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        if (rotation != null) sensorManager.registerListener(this, rotation, SensorManager.SENSOR_DELAY_UI);
        else headingValue.setText("N/D");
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
    @Override protected void onDestroy() { if (mapView != null) mapView.onDestroy(); super.onDestroy(); }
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
            headingValue.setText(String.format(Locale.getDefault(), "%03d °", degrees));
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
    @Override public void onProviderEnabled(String provider) { }
    @Override public void onProviderDisabled(String provider) {
        gpsValue.setText("INDISP.");
    }
}
