package br.com.projetohorizonte.navigator;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.GnssStatus;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.IBinder;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public class HorizonHudService extends Service implements LocationListener, SensorEventListener {
    private static final String CHANNEL_ID = "horizonte_hud";
    private static final long WEATHER_REFRESH_MS = 15L * 60L * 1000L;
    private WindowManager windowManager;
    private View hudView;
    private TextView speedText, headingText, gpsText, gnssText, positionText, altitudeText, destinationText, distanceText, weatherText;
    private Location lastLocation;
    private LinearLayout detailsContainer;
    private TextView compactToggle;
    private boolean compactMode;
    private LocationManager locationManager;
    private SensorManager sensorManager;
    private boolean locationStarted;
    private GnssStatus.Callback gnssStatusCallback;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private long lastWeatherRequestAt;
    private double lastWeatherLatitude = Double.NaN;
    private double lastWeatherLongitude = Double.NaN;

    @Override public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1746, buildNotification());
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }
        createHud();
        refreshDestinationFromPreferences();
        startSensorsAndLocation();
    }

    private Notification buildNotification() {
        if (Build.VERSION.SDK_INT >= 26) {
            return new Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("Horizonte HUD ativo")
                    .setContentText("Instrumentos de GPS e direção sobre o Google Maps")
                    .setSmallIcon(android.R.drawable.ic_menu_compass)
                    .setOngoing(true)
                    .build();
        }
        return new Notification.Builder(this)
                .setContentTitle("Horizonte HUD ativo")
                .setContentText("Instrumentos de GPS e direção")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .setOngoing(true)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Horizonte — painel flutuante", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Mantém o painel de navegação ativo enquanto o Google Maps está aberto.");
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
                    .createNotificationChannel(channel);
        }
    }

    private void createHud() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(12, 8, 12, 8);
        panel.setBackgroundColor(Color.argb(232, 5, 18, 31));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("HORIZONTE  •  HUD");
        title.setTextColor(Color.rgb(91, 222, 248));
        title.setTextSize(11);
        title.setTypeface(null, 1);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        compactToggle = new TextView(this);
        compactToggle.setText("−");
        compactToggle.setTextSize(18);
        compactToggle.setTextColor(Color.rgb(91, 222, 248));
        compactToggle.setGravity(Gravity.CENTER);
        compactToggle.setContentDescription("Recolher ou expandir painel");
        compactToggle.setOnClickListener(v -> toggleCompactMode());
        header.addView(compactToggle, new LinearLayout.LayoutParams(36, 34));

        TextView close = new TextView(this);
        close.setText("×");
        close.setTextSize(20);
        close.setTextColor(Color.rgb(255, 190, 160));
        close.setGravity(Gravity.CENTER);
        GradientDrawable closeFace = new GradientDrawable();
        closeFace.setColor(Color.rgb(28, 43, 55));
        closeFace.setCornerRadius(10);
        closeFace.setStroke(1, Color.rgb(115, 91, 83));
        close.setBackground(closeFace);
        close.setOnClickListener(v -> stopSelf());
        header.addView(close, new LinearLayout.LayoutParams(36, 34));
        panel.addView(header);

        detailsContainer = new LinearLayout(this);
        detailsContainer.setOrientation(LinearLayout.VERTICAL);
        speedText = instrument(detailsContainer, "VELOCIDADE", "-- km/h");
        headingText = instrument(detailsContainer, "RUMO", "---°");
        gpsText = instrument(detailsContainer, "GPS", "Aguardando sinal");
        gnssText = instrument(detailsContainer, "GNSS", "Satélites aguardando");
        positionText = instrument(detailsContainer, "POSIÇÃO", "Aguardando coordenadas");
        altitudeText = instrument(detailsContainer, "ALTITUDE", "Indisponível");
        destinationText = instrument(detailsContainer, "DESTINO", "Nenhum local compartilhado");
        distanceText = instrument(detailsContainer, "DISTÂNCIA DIRETA / AZIMUTE", "--");
        weatherText = instrument(detailsContainer, "CLIMA", "Aguardando posição GPS");
        panel.addView(detailsContainer);

        TextView dragHint = new TextView(this);
        dragHint.setText("Arraste pelo cabeçalho • − recolher • × fechar");
        dragHint.setTextColor(Color.LTGRAY);
        dragHint.setTextSize(8);
        panel.addView(dragHint);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= 26
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.END;
        params.x = 16;
        params.y = 140;
        header.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float downX, downY;
            @Override public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x; startY = params.y;
                    downX = event.getRawX(); downY = event.getRawY();
                    return true;
                }
                if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = startX - (int) (event.getRawX() - downX);
                    params.y = startY + (int) (event.getRawY() - downY);
                    try { windowManager.updateViewLayout(panel, params); } catch (Exception ignored) { }
                    return true;
                }
                return event.getAction() == MotionEvent.ACTION_UP;
            }
        });
        hudView = panel;
        try { windowManager.addView(hudView, params); }
        catch (Exception e) { stopSelf(); }
    }

    private void toggleCompactMode() {
        compactMode = !compactMode;
        if (detailsContainer != null) {
            detailsContainer.setVisibility(compactMode ? View.GONE : View.VISIBLE);
        }
        if (compactToggle != null) {
            compactToggle.setText(compactMode ? "+" : "−");
            compactToggle.setContentDescription(compactMode
                    ? "Expandir painel" : "Recolher painel");
        }
    }

    private TextView instrument(LinearLayout parent, String label, String initial) {
        TextView value = new TextView(this);
        value.setText(label + "  " + initial);
        value.setTextColor(Color.WHITE);
        value.setTextSize(12);
        value.setPadding(2, 3, 2, 3);
        parent.addView(value);
        return value;
    }

    private void startSensorsAndLocation() {
        Sensor rotation = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        if (rotation != null) sensorManager.registerListener(this, rotation, SensorManager.SENSOR_DELAY_UI);
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            try {
                if (Build.VERSION.SDK_INT >= 24) {
                    gnssStatusCallback = new GnssStatus.Callback() {
                        @Override public void onSatelliteStatusChanged(GnssStatus status) {
                            int visible = status.getSatelliteCount();
                            int used = 0;
                            for (int i = 0; i < visible; i++) if (status.usedInFix(i)) used++;
                            if (gnssText != null) gnssText.setText("GNSS  " + visible
                                    + " visíveis  •  " + used + " usados no fix");
                        }
                        @Override public void onStarted() {
                            if (gnssText != null) gnssText.setText("GNSS  buscando satélites");
                        }
                        @Override public void onStopped() {
                            if (gnssText != null) gnssText.setText("GNSS  sinal interrompido");
                        }
                    };
                    locationManager.registerGnssStatusCallback(gnssStatusCallback);
                }
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, this);
                locationStarted = true;
                Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (last != null) onLocationChanged(last);
            } catch (SecurityException ignored) { }
        } else if (gpsText != null) gpsText.setText("GPS  sem permissão precisa");
    }

    @Override public void onLocationChanged(Location location) {
        lastLocation = location;
        if (speedText != null) speedText.setText("VELOCIDADE  " +
                (location.hasSpeed() ? String.format(Locale.getDefault(), "%.0f km/h", location.getSpeed() * 3.6f) : "-- km/h"));
        if (gpsText != null) gpsText.setText("GPS  " +
                (location.hasAccuracy() ? String.format(Locale.getDefault(), "±%.0f m", location.getAccuracy()) : "fix ativo"));
        if (positionText != null) positionText.setText(String.format(Locale.US,
                "POSIÇÃO  %.5f, %.5f", location.getLatitude(), location.getLongitude()));
        if (altitudeText != null) {
            if (!location.hasAltitude()) {
                altitudeText.setText("ALTITUDE  indisponível");
            } else if (Build.VERSION.SDK_INT >= 26 && location.hasVerticalAccuracy()) {
                altitudeText.setText(String.format(Locale.getDefault(),
                        "ALTITUDE  %.0f m  •  precisão ±%.0f m",
                        location.getAltitude(), location.getVerticalAccuracyMeters()));
            } else {
                altitudeText.setText(String.format(Locale.getDefault(),
                        "ALTITUDE  %.0f m  •  precisão vertical n/d", location.getAltitude()));
            }
        }
        refreshDestinationFromPreferences();
        refreshWeatherIfNeeded(location);
    }

    private void refreshWeatherIfNeeded(Location location) {
        long now = SystemClock.elapsedRealtime();
        boolean first = lastWeatherRequestAt == 0L;
        boolean timeElapsed = now - lastWeatherRequestAt >= WEATHER_REFRESH_MS;
        boolean moved = false;
        if (!Double.isNaN(lastWeatherLatitude) && !Double.isNaN(lastWeatherLongitude)) {
            float[] distance = new float[1];
            Location.distanceBetween(lastWeatherLatitude, lastWeatherLongitude,
                    location.getLatitude(), location.getLongitude(), distance);
            moved = distance[0] >= 1500f;
        }
        if (!first && !timeElapsed && !moved) return;
        lastWeatherRequestAt = now;
        lastWeatherLatitude = location.getLatitude();
        lastWeatherLongitude = location.getLongitude();
        if (weatherText != null) weatherText.setText("CLIMA  consultando modelo meteorológico...");
        WeatherClient.fetch(lastWeatherLatitude, lastWeatherLongitude, summary ->
                mainHandler.post(() -> {
                    if (weatherText != null && hudView != null) weatherText.setText("CLIMA  " + summary);
                }));
    }

    private void refreshDestinationFromPreferences() {
        if (destinationText == null || distanceText == null) return;
        android.content.SharedPreferences prefs = getSharedPreferences("horizonte_context", MODE_PRIVATE);
        String label = prefs.getString("destination_label", "");
        boolean hasCoordinates = prefs.getBoolean("destination_has_coordinates", false);
        if (label == null || label.trim().isEmpty()) {
            destinationText.setText("DESTINO  Nenhum local compartilhado");
            distanceText.setText("DISTÂNCIA DIRETA / AZIMUTE  --");
            return;
        }
        destinationText.setText("DESTINO  " + label);
        if (!hasCoordinates) {
            distanceText.setText("DISTÂNCIA DIRETA / AZIMUTE  aguardando coordenadas do destino");
            return;
        }
        if (lastLocation == null) {
            distanceText.setText("DISTÂNCIA DIRETA / AZIMUTE  aguardando sinal GPS");
            return;
        }
        try {
            double targetLat = Double.parseDouble(prefs.getString("destination_latitude", "NaN"));
            double targetLon = Double.parseDouble(prefs.getString("destination_longitude", "NaN"));
            float[] result = new float[2];
            Location.distanceBetween(lastLocation.getLatitude(), lastLocation.getLongitude(),
                    targetLat, targetLon, result);
            String distance = result[0] >= 1000f
                    ? String.format(Locale.getDefault(), "%.1f km", result[0] / 1000f)
                    : String.format(Locale.getDefault(), "%.0f m", result[0]);
            String bearing = String.format(Locale.getDefault(), "%03.0f°", (result[1] + 360f) % 360f);
            distanceText.setText("DISTÂNCIA DIRETA / AZIMUTE  " + distance + "  •  " + bearing);
        } catch (Exception ignored) {
            distanceText.setText("DISTÂNCIA DIRETA / AZIMUTE  coordenadas inválidas");
        }
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ROTATION_VECTOR) return;
        float[] matrix = new float[9], orientation = new float[3];
        SensorManager.getRotationMatrixFromVector(matrix, event.values);
        SensorManager.getOrientation(matrix, orientation);
        int degrees = (int) ((Math.toDegrees(orientation[0]) + 360.0) % 360.0);
        if (headingText != null) headingText.setText(String.format(Locale.getDefault(), "RUMO  %03d°", degrees));
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
    @Override public void onProviderEnabled(String provider) { }
    @Override public void onProviderDisabled(String provider) {
        if (gpsText != null) gpsText.setText("GPS  indisponível");
    }
    @Override public void onStatusChanged(String provider, int status, android.os.Bundle extras) { }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override public void onDestroy() {
        if (locationStarted) {
            try { locationManager.removeUpdates(this); } catch (Exception ignored) { }
        }
        if (Build.VERSION.SDK_INT >= 24 && gnssStatusCallback != null) {
            try { locationManager.unregisterGnssStatusCallback(gnssStatusCallback); } catch (Exception ignored) { }
        }
        if (sensorManager != null) sensorManager.unregisterListener(this);
        mainHandler.removeCallbacksAndMessages(null);
        if (hudView != null && windowManager != null) {
            try { windowManager.removeView(hudView); } catch (Exception ignored) { }
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
