package br.com.projetohorizonte.navigator;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.GnssStatus;
import android.os.Build;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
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
    private static final String MAP_STYLE = "https://tiles.openfreemap.org/styles/positron";
    private static final LatLng RIO_DEFAULT = new LatLng(-22.8529, -43.2530);
    private static final String ROUTE_SOURCE = "horizonte-route-source";
    private static final String ROUTE_LAYER = "horizonte-route-layer";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private MapView mapView;
    private MapLibreMap map;
    private SensorManager sensorManager;
    private LocationManager locationManager;
    private TextView speedValue, headingValue, gpsValue, satellitesValue, statusValue, routeSummary, nextInstruction, weatherValue;
    private EditText destinationInput;
    private Spinner modeSpinner;
    private LinearLayout alternativesRow;
    private Location lastLocation;
    private RoutePlanner.Point mapDestination;
    private List<RoutePlanner.RouteOption> routeOptions = new ArrayList<>();
    private int selectedRoute = -1;
    private RoutePlanner.Point activeDestination;
    private boolean navigationActive;
    private int currentStepIndex;
    private int offRouteReadings;
    private long lastRerouteAt;
    private long lastWeatherRequestAt;
    private GnssStatus.Callback gnssCallback;
    private int satellitesInView, satellitesUsed;
    private String constellationSummary = "GNSS: aguardando sinais";
    private boolean mapReady;
    private TextToSpeech speech;
    private LinearLayout cockpitLeftRail, cockpitRightRail;
    private TextView startNavigationButton;
    private boolean cockpitVisible;
    private TextView altitudeValue;
    private TextView securityValue;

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
        // Layout de navegação: mapa permanece como superfície principal;
        // instrumentos laterais compactos e painéis flutuantes não substituem o mapa.
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(4, 11, 19));

        mapView = new MapView(this);
        mapView.onCreate(state);
        root.addView(mapView, new FrameLayout.LayoutParams(-1, -1));

        cockpitVisible = getPreferences(MODE_PRIVATE)
                .getBoolean("cockpit_instruments_visible", true);

        LinearLayout topPanel = new LinearLayout(this);
        topPanel.setOrientation(LinearLayout.VERTICAL);
        topPanel.setPadding(dp(9), dp(3), dp(9), dp(4));
        topPanel.setBackgroundColor(Color.argb(238, 5, 17, 29));

        TextView title = new TextView(this);
        title.setText("HORIZONTE  •  NAVEGAÇÃO INTELIGENTE");
        title.setTextColor(Color.rgb(91, 222, 248));
        title.setTextSize(11);
        title.setTypeface(null, 1);
        title.setGravity(Gravity.CENTER_VERTICAL);
        topPanel.addView(title, new LinearLayout.LayoutParams(-1, dp(18)));

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        destinationInput = new EditText(this);
        destinationInput.setSingleLine(true);
        destinationInput.setTextColor(Color.WHITE);
        destinationInput.setHintTextColor(Color.rgb(157, 181, 198));
        destinationInput.setHint("Para onde vamos?");
        destinationInput.setTextSize(14);
        destinationInput.setPadding(dp(10), 0, dp(8), 0);
        destinationInput.setBackgroundColor(Color.rgb(19, 39, 56));
        searchRow.addView(destinationInput, new LinearLayout.LayoutParams(0, dp(34), 1f));

        TextView calculate = cockpitButton("IR  ›");
        calculate.setTextSize(10);
        calculate.setOnClickListener(v -> calculateRoutes());
        searchRow.addView(calculate, new LinearLayout.LayoutParams(dp(54), dp(38)));

        TextView googleMaps = cockpitButton("MAPS  ↗");
        googleMaps.setTextSize(9);
        googleMaps.setOnClickListener(v -> openGoogleMapsNavigation());
        searchRow.addView(googleMaps, new LinearLayout.LayoutParams(dp(68), dp(38)));
        topPanel.addView(searchRow);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        modeSpinner = new Spinner(this);
        String[] modes = {"CARRO", "MOTO • BETA", "A PÉ", "TRANSP. PÚBLICO • EXP."};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, modes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modeSpinner.setAdapter(adapter);
        controls.addView(modeSpinner, new LinearLayout.LayoutParams(dp(138), dp(30)));

        TextView cockpitToggle = cockpitButton(cockpitVisible ? "COCKPIT  ●" : "COCKPIT  ○");
        cockpitToggle.setTextSize(9);
        cockpitToggle.setOnClickListener(v -> {
            setCockpitVisible(!cockpitVisible);
            cockpitToggle.setText(cockpitVisible ? "COCKPIT  ●" : "COCKPIT  ○");
        });
        controls.addView(cockpitToggle, new LinearLayout.LayoutParams(dp(108), dp(30)));

        TextView hudButton = cockpitButton("HUD  ◈");
        hudButton.setTextSize(9);
        hudButton.setOnClickListener(v -> requestHudOverlay());
        controls.addView(hudButton, new LinearLayout.LayoutParams(dp(58), dp(30)));

        TextView corButton = cockpitButton("COR  LIVE");
        corButton.setTextSize(8);
        corButton.setOnClickListener(v -> openCorApp());
        controls.addView(corButton, new LinearLayout.LayoutParams(dp(76), dp(30)));

        TextView corBulletinsButton = cockpitButton("INFORMES");
        corBulletinsButton.setTextSize(8);
        corBulletinsButton.setOnClickListener(v -> openCorBulletins());
        controls.addView(corBulletinsButton, new LinearLayout.LayoutParams(dp(78), dp(30)));

        TextView weatherButton = cockpitButton("ALERTA RIO");
        weatherButton.setTextSize(8);
        weatherButton.setOnClickListener(v -> openPublicInformation("https://alertario.rio.rj.gov.br/", "Alerta Rio"));
        controls.addView(weatherButton, new LinearLayout.LayoutParams(dp(88), dp(30)));

        TextView dataButton = cockpitButton("DADOS RIO");
        dataButton.setTextSize(8);
        dataButton.setOnClickListener(v -> openPublicInformation("https://www.data.rio/", "DATA.RIO"));
        controls.addView(dataButton, new LinearLayout.LayoutParams(dp(82), dp(30)));

        TextView securityButton = cockpitButton("SEGURANÇA");
        securityButton.setTextSize(8);
        securityButton.setOnClickListener(v -> openPublicInformation("https://www.ispdados.rj.gov.br/", "ISP Dados"));
        controls.addView(securityButton, new LinearLayout.LayoutParams(dp(92), dp(30)));
        HorizontalScrollView controlsScroll = new HorizontalScrollView(this);
        controlsScroll.setHorizontalScrollBarEnabled(false);
        controlsScroll.addView(controls, new HorizontalScrollView.LayoutParams(-2, -1));
        topPanel.addView(controlsScroll, new LinearLayout.LayoutParams(-1, dp(34)));

        FrameLayout.LayoutParams topParams = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        topParams.setMargins(dp(6), dp(6), dp(6), 0);
        root.addView(topPanel, topParams);

        cockpitLeftRail = new LinearLayout(this);
        cockpitLeftRail.setTag("cockpit_left_rail");
        cockpitLeftRail.setOrientation(LinearLayout.VERTICAL);
        cockpitLeftRail.setPadding(dp(3), dp(3), dp(3), dp(3));
        cockpitLeftRail.setBackgroundColor(Color.argb(224, 5, 18, 31));
        cockpitLeftRail.addView(sideInstrument("SPEED", "—", "km/h"));
        View leftDivider = new View(this);
        leftDivider.setBackgroundColor(Color.rgb(39, 103, 128));
        cockpitLeftRail.addView(leftDivider, new LinearLayout.LayoutParams(-1, dp(1)));
        cockpitLeftRail.addView(sideInstrument("HEADING", "—", "graus"));
        FrameLayout.LayoutParams leftParams = new FrameLayout.LayoutParams(dp(76), -2,
                Gravity.CENTER_VERTICAL | Gravity.LEFT);
        leftParams.setMargins(dp(5), dp(8), 0, dp(8));
        root.addView(cockpitLeftRail, leftParams);

        cockpitRightRail = new LinearLayout(this);
        cockpitRightRail.setTag("cockpit_right_rail");
        cockpitRightRail.setOrientation(LinearLayout.VERTICAL);
        cockpitRightRail.setPadding(dp(3), dp(3), dp(3), dp(3));
        cockpitRightRail.setBackgroundColor(Color.argb(224, 5, 18, 31));
        cockpitRightRail.addView(sideInstrument("GPS FIX", "—", "precisão"));
        View rightDivider = new View(this);
        rightDivider.setBackgroundColor(Color.rgb(39, 103, 128));
        cockpitRightRail.addView(rightDivider, new LinearLayout.LayoutParams(-1, dp(1)));
        cockpitRightRail.addView(sideInstrument("GNSS", "— / —", "satélites"));
        View altitudeDivider = new View(this);
        altitudeDivider.setBackgroundColor(Color.rgb(39, 103, 128));
        cockpitRightRail.addView(altitudeDivider, new LinearLayout.LayoutParams(-1, dp(1)));
        cockpitRightRail.addView(sideInstrument("ALTITUDE", "—", "metros"));
        FrameLayout.LayoutParams rightParams = new FrameLayout.LayoutParams(dp(68), -2,
                Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        rightParams.setMargins(0, dp(8), dp(5), dp(8));
        root.addView(cockpitRightRail, rightParams);
        applyCockpitVisibility();

        LinearLayout lowerPanel = new LinearLayout(this);
        lowerPanel.setOrientation(LinearLayout.VERTICAL);
        lowerPanel.setPadding(dp(8), dp(4), dp(8), dp(4));
        lowerPanel.setBackgroundColor(Color.argb(242, 5, 17, 29));

        nextInstruction = new TextView(this);
        nextInstruction.setText("AGUARDANDO DESTINO  •  Pesquise ou marque um ponto no mapa.");
        nextInstruction.setTextColor(Color.rgb(255, 218, 130));
        nextInstruction.setTextSize(10);
        nextInstruction.setTypeface(null, 1);
        nextInstruction.setPadding(dp(6), dp(3), dp(6), dp(3));
        nextInstruction.setBackgroundColor(Color.rgb(18, 38, 54));
        lowerPanel.addView(nextInstruction, new LinearLayout.LayoutParams(-1, -2));

        routeSummary = new TextView(this);
        routeSummary.setText("ROTA  •  aguardando planejamento");
        routeSummary.setTextColor(Color.WHITE);
        routeSummary.setTextSize(9);
        routeSummary.setPadding(dp(2), dp(3), dp(2), dp(2));
        lowerPanel.addView(routeSummary, new LinearLayout.LayoutParams(-1, -2));

        securityValue = new TextView(this);
        securityValue.setText("SEGURANÇA • índice indisponível até conectar fonte oficial georreferenciada e referência estatística");
        securityValue.setTextColor(Color.rgb(255, 205, 130));
        securityValue.setTextSize(9);
        securityValue.setPadding(dp(2), dp(3), dp(2), dp(3));
        lowerPanel.addView(securityValue, new LinearLayout.LayoutParams(-1, -2));

        HorizontalScrollView alternativesScroll = new HorizontalScrollView(this);
        alternativesRow = new LinearLayout(this);
        alternativesRow.setOrientation(LinearLayout.HORIZONTAL);
        alternativesScroll.addView(alternativesRow);
        lowerPanel.addView(alternativesScroll, new LinearLayout.LayoutParams(-1, dp(28)));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        startNavigationButton = cockpitButton("INICIAR  ▶");
        startNavigationButton.setTextSize(9);
        startNavigationButton.setEnabled(false);
        startNavigationButton.setOnClickListener(v -> startNavigation());
        actions.addView(startNavigationButton, new LinearLayout.LayoutParams(0, dp(34), 1.1f));

        TextView speak = cockpitButton("VOZ  ♪");
        speak.setTextSize(9);
        speak.setOnClickListener(v -> speakCurrentInstruction());
        actions.addView(speak, new LinearLayout.LayoutParams(0, dp(34), 0.8f));

        TextView center = cockpitButton("CENTRALIZAR  ⊙");
        center.setTextSize(9);
        center.setOnClickListener(v -> centerOnUser());
        actions.addView(center, new LinearLayout.LayoutParams(0, dp(38), 1f));
        lowerPanel.addView(actions);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        statusValue = new TextView(this);
        statusValue.setText("MAPA ONLINE  •  GPS AGUARDANDO");
        statusValue.setTextColor(Color.rgb(126, 211, 232));
        statusValue.setTextSize(8);
        footer.addView(statusValue, new LinearLayout.LayoutParams(0, dp(15), 1f));
        weatherValue = new TextView(this);
        weatherValue.setText("CLIMA: —");
        weatherValue.setTextColor(Color.rgb(180, 205, 221));
        weatherValue.setTextSize(8);
        footer.addView(weatherValue, new LinearLayout.LayoutParams(0, dp(15), 1f));
        lowerPanel.addView(footer);

        FrameLayout.LayoutParams lowerParams = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        lowerParams.setMargins(dp(6), 0, dp(6), dp(6));
        root.addView(lowerPanel, lowerParams);

        setContentView(root);

        mapView.getMapAsync(mapLibreMap -> {
            map = mapLibreMap;
            map.setStyle(new Style.Builder().fromUri(MAP_STYLE), style -> {
                mapReady = true;
                map.setCameraPosition(new CameraPosition.Builder().target(RIO_DEFAULT).zoom(12.0).build());
                statusValue.setText("MAPA ONLINE  •  OPENFREEMAP / OSM");
                map.addOnMapLongClickListener(point -> {
                    mapDestination = new RoutePlanner.Point(point.getLatitude(), point.getLongitude());
                    destinationInput.setText("");
                    statusValue.setText(String.format(Locale.getDefault(),
                            "DESTINO MARCADO  •  %.5f, %.5f", point.getLatitude(), point.getLongitude()));
                    Toast.makeText(this, "Destino marcado. Toque em IR.", Toast.LENGTH_SHORT).show();
                    return true;
                });
                if (lastLocation != null) centerOnUser();
            });
        });
    }

    /**
     * Prova de conceito: entrega o destino ao Google Maps oficial.
     * O Horizonte não lê ETA, trânsito ou manobras internas do Google Maps.
     */
    private void openGoogleMapsNavigation() {
        String destination = destinationInput.getText().toString().trim();
        if (destination.isEmpty() && mapDestination != null) {
            destination = String.format(Locale.US, "%.6f,%.6f",
                    mapDestination.lat, mapDestination.lon);
        }
        if (destination.isEmpty()) {
            Toast.makeText(this, "Informe um destino ou marque um ponto no mapa.", Toast.LENGTH_LONG).show();
            return;
        }

        String travelMode;
        switch (modeSpinner.getSelectedItemPosition()) {
            case 2: travelMode = "walking"; break;
            case 3: travelMode = "transit"; break;
            case 1: travelMode = "two-wheeler"; break;
            default: travelMode = "driving";
        }

        Uri uri = Uri.parse("https://www.google.com/maps/dir/")
                .buildUpon()
                .appendQueryParameter("api", "1")
                .appendQueryParameter("destination", destination)
                .appendQueryParameter("travelmode", travelMode)
                .build();
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Não foi possível abrir o Google Maps ou um navegador compatível.",
                    Toast.LENGTH_LONG).show();
        }
    }

    /** Abre o aplicativo oficial COR.Rio, gratuito, para câmeras, alertas e dados municipais. */
    private void openCorApp() {
        final String packageName = "bugarin.t.comando";
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch != null) { startActivity(launch); return; }
            Intent store = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            startActivity(store);
            Toast.makeText(this, "Instale o aplicativo oficial gratuito COR.Rio para consultar câmeras e alertas municipais.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://cor.rio/"))); }
            catch (Exception ignored) { Toast.makeText(this, "Não foi possível abrir o COR.Rio neste aparelho.", Toast.LENGTH_LONG).show(); }
        }
    }

    /** Abre os informes públicos do COR sobre ocorrências, interdições e mobilidade. */
    private void openCorBulletins() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://cor.rio/ultimas-noticias/")));
        } catch (Exception e) { Toast.makeText(this, "Não foi possível abrir os informes públicos do COR.", Toast.LENGTH_LONG).show(); }
    }

    /** Abre portais públicos gratuitos da Prefeitura; não requer API ou assinatura. */
    private void openPublicInformation(String url, String sourceName) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível abrir " + sourceName + ".", Toast.LENGTH_LONG).show();
        }
    }

    private static final int HUD_OVERLAY_REQUEST = 73;

    private void requestHudOverlay() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Autorize a sobreposição do Horizonte na próxima tela para exibir o painel sobre o Maps.", Toast.LENGTH_LONG).show();
            Intent permissionIntent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(permissionIntent, HUD_OVERLAY_REQUEST);
            return;
        }
        startHudService();
    }

    private void startHudService() {
        Intent serviceIntent = new Intent(this, HorizonHudService.class);
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent);
            else startService(serviceIntent);
            Toast.makeText(this, "HUD solicitado. Abra o Google Maps pelo botão MAPS.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível iniciar o HUD neste aparelho.", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == HUD_OVERLAY_REQUEST) {
            if (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)) startHudService();
            else Toast.makeText(this, "Permissão não concedida. O Horizonte continuará disponível sem HUD.", Toast.LENGTH_LONG).show();
        }
    }

    private void setCockpitVisible(boolean visible) {
        cockpitVisible = visible;
        applyCockpitVisibility();
        getPreferences(MODE_PRIVATE).edit()
                .putBoolean("cockpit_instruments_visible", visible).apply();
    }

    private void applyCockpitVisibility() {
        if (cockpitLeftRail != null)
            cockpitLeftRail.setVisibility(cockpitVisible ? View.VISIBLE : View.GONE);
        if (cockpitRightRail != null)
            cockpitRightRail.setVisibility(cockpitVisible ? View.VISIBLE : View.GONE);
    }

    /** Controles visuais próprios do cockpit; evita o estilo padrão de botões Android. */
    private TextView cockpitButton(String label) {
        TextView control = new TextView(this);
        control.setText(label);
        control.setTextColor(Color.rgb(154, 231, 247));
        control.setTextSize(10);
        control.setTypeface(null, 1);
        control.setGravity(Gravity.CENTER);
        control.setPadding(dp(9), 0, dp(9), 0);
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.rgb(20, 48, 67), Color.rgb(8, 24, 39)});
        background.setCornerRadius(dp(7));
        background.setStroke(dp(1), Color.rgb(48, 126, 151));
        control.setBackground(background);
        control.setClickable(true);
        control.setFocusable(true);
        control.setMinHeight(dp(32));
        control.setOnTouchListener((view, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                view.setAlpha(0.72f);
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP
                    || event.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                view.setAlpha(1f);
            }
            return false;
        });
        return control;
    }

    private LinearLayout sideInstrument(String label, String value, String unit) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(2), dp(5), dp(2), dp(5));
        card.setBackgroundColor(Color.argb(238, 12, 31, 48));
        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(Color.rgb(105, 205, 226));
        name.setTextSize(8);
        name.setTypeface(null, 1);
        name.setGravity(Gravity.CENTER);
        card.addView(name, new LinearLayout.LayoutParams(-1, dp(17)));
        TextView reading = new TextView(this);
        reading.setText(value);
        reading.setTextColor(Color.WHITE);
        reading.setTextSize(14);
        reading.setTypeface(null, 1);
        reading.setGravity(Gravity.CENTER);
        card.addView(reading, new LinearLayout.LayoutParams(-1, dp(25)));
        if ("SPEED".equals(label)) speedValue = reading;
        else if ("HEADING".equals(label)) headingValue = reading;
        else if ("GPS FIX".equals(label)) gpsValue = reading;
        else if ("GNSS".equals(label)) satellitesValue = reading;
        else if ("ALTITUDE".equals(label)) altitudeValue = reading;
        TextView units = new TextView(this);
        units.setText(unit);
        units.setTextColor(Color.rgb(145, 174, 191));
        units.setTextSize(7);
        units.setGravity(Gravity.CENTER);
        card.addView(units, new LinearLayout.LayoutParams(-1, dp(15)));
        return card;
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
                    if (!routes.isEmpty() && !routes.get(0).points.isEmpty()) {
                        RoutePlanner.Point end = routes.get(0).points.get(routes.get(0).points.size() - 1);
                        activeDestination = end;
                    }
                    navigationActive = false;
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
        navigationActive = false;
        currentStepIndex = 0;
        offRouteReadings = 0;
        RoutePlanner.RouteOption route = routeOptions.get(index);
        drawRoute(route);
        updateSecurityAssessment(route);
        routeSummary.setText(String.format(Locale.getDefault(),
                "PRÉVIA %d • %.1f km • aproximadamente %d min",
                index + 1, route.distanceKm, Math.round(route.durationMinutes)));
        if (startNavigationButton != null) startNavigationButton.setEnabled(true);
        if (!route.steps.isEmpty()) {
            nextInstruction.setText("PRÉVIA DA ROTA • " + route.steps.get(0).instruction
                    + " • Toque em INICIAR para começar.");
        } else {
            nextInstruction.setText("Rota desenhada. O servidor não forneceu instruções detalhadas.");
        }
        statusValue.setText("PRÉVIA DE ROTA • NAVEGAÇÃO AINDA NÃO INICIADA");
    }

    
    /**
     * Exibe o resultado do analisador junto da rota. Até existir um adaptador
     * de dados oficiais com cobertura e baseline calibrado, o índice permanece
     * indisponível — ausência de ocorrências carregadas nunca vira risco zero.
     */
    private void updateSecurityAssessment(RoutePlanner.RouteOption route) {
        if (securityValue == null || route == null) return;
        List<SecurityRouteAnalyzer.Point> geometry = new ArrayList<>();
        for (RoutePlanner.Point point : route.points) {
            geometry.add(new SecurityRouteAnalyzer.Point(point.lat, point.lon));
        }
        SecurityRouteAnalyzer.Result result = SecurityRouteAnalyzer.analyze(
                geometry,
                new ArrayList<SecurityRouteAnalyzer.Occurrence>(),
                SecurityRouteAnalyzer.DEFAULT_CORRIDOR_METERS,
                0.0,
                0L,
                null,
                System.currentTimeMillis());
        securityValue.setText("SEGURANÇA • " + result.status
                + " Nenhuma ocorrência foi presumida ou inventada.");
    }

    private void startNavigation() {
        if (selectedRoute < 0 || selectedRoute >= routeOptions.size()) return;
        RoutePlanner.RouteOption route = routeOptions.get(selectedRoute);
        if (route.steps.isEmpty()) {
            Toast.makeText(this, "Esta rota não possui instruções de manobra.", Toast.LENGTH_LONG).show();
            return;
        }
        navigationActive = true;
        currentStepIndex = 0;
        offRouteReadings = 0;
        String first = route.steps.get(0).instruction;
        nextInstruction.setText("NAVEGAÇÃO ATIVA • " + first);
        speakText(first);
        currentStepIndex = 1;
        statusValue.setText("NAVEGAÇÃO ATIVA • SIGA AS ORIENTAÇÕES E A SINALIZAÇÃO");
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
            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), dp(82)));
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
        String text = route.steps.get(Math.max(0, Math.min(currentStepIndex, route.steps.size() - 1))).instruction;
        speakText(text);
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
        if (navigationActive) updateNavigation(location);
        if (System.currentTimeMillis() - lastWeatherRequestAt >= 15L * 60L * 1000L) refreshWeather(location);
        if (speedValue != null) speedValue.setText(location.hasSpeed()
                ? String.format(Locale.getDefault(), "%.0f km/h", location.getSpeed() * 3.6f) : "-- km/h");
        if (gpsValue != null) gpsValue.setText(location.hasAccuracy()
                ? String.format(Locale.getDefault(), "±%.0f m", location.getAccuracy()) : "ATIVO");
        if (altitudeValue != null) altitudeValue.setText(location.hasAltitude()
                ? String.format(Locale.getDefault(), "%.0f m", location.getAltitude()) : "N/D");
        if (mapReady && map != null && map.getCameraPosition().zoom < 13.0) centerOnUser();
    }

    private void refreshWeather(Location location) {
        lastWeatherRequestAt = System.currentTimeMillis();
        if (weatherValue != null) weatherValue.setText("CLIMA • atualizando previsão...");
        WeatherClient.fetch(location.getLatitude(), location.getLongitude(), summary ->
                mainHandler.post(() -> {
                    if (weatherValue != null)
                        weatherValue.setText(summary + " • Weather data by Open-Meteo");
                }));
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
        registerGnss();
        Sensor rotation = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        if (rotation != null) sensorManager.registerListener(this, rotation, SensorManager.SENSOR_DELAY_UI);
        else if (headingValue != null) headingValue.setText("N/D");
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) startLocation();
    }

    @Override protected void onPause() {
        if (mapView != null) mapView.onPause();
        sensorManager.unregisterListener(this);
        unregisterGnss();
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

    private void speakText(String text) {
        if (speech != null && text != null && !text.isEmpty())
            speech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "horizonte-navigation");
    }

    private void updateNavigation(Location location) {
        if (selectedRoute < 0 || selectedRoute >= routeOptions.size()) return;

        // Não avance manobras nem recalcule a rota com uma posição GNSS imprecisa.
        // Isso evita instruções precipitadas e recálculos causados por saltos do GPS.
        if (!location.hasAccuracy() || location.getAccuracy() > 40f) {
            offRouteReadings = 0;
            return;
        }

        RoutePlanner.RouteOption route = routeOptions.get(selectedRoute);
        if (currentStepIndex < route.steps.size()) {
            RoutePlanner.Step step = route.steps.get(currentStepIndex);
            if (step.point != null) {
                float[] distance = new float[1];
                Location.distanceBetween(location.getLatitude(), location.getLongitude(),
                        step.point.lat, step.point.lon, distance);
                if (distance[0] <= 140f) {
                    String instruction = step.instruction;
                    nextInstruction.setText("PRÓXIMA ORIENTAÇÃO • " + instruction);
                    speakText(instruction);
                    currentStepIndex++;
                    if (currentStepIndex >= route.steps.size()) {
                        navigationActive = false;
                        statusValue.setText("DESTINO ALCANÇADO • CONFIRME SUA CHEGADA");
                    }
                }
            }
        }
        float nearest = distanceToRouteMeters(location.getLatitude(), location.getLongitude(), route.points);
        if (nearest > 75f) offRouteReadings++; else offRouteReadings = 0;
        if (offRouteReadings >= 3 && System.currentTimeMillis() - lastRerouteAt > 30000L
                && activeDestination != null) {
            lastRerouteAt = System.currentTimeMillis();
            offRouteReadings = 0;
            statusValue.setText("DESVIO DETECTADO • TENTANDO RECALCULAR");
            nextInstruction.setText("Você parece estar fora do trajeto. Recalculando uma rota...");
            String costing;
            switch (modeSpinner.getSelectedItemPosition()) {
                case 1: costing = "motorcycle"; break;
                case 2: costing = "pedestrian"; break;
                case 3: costing = "multimodal"; break;
                default: costing = "auto";
            }
            RoutePlanner.calculate(location, activeDestination, "", costing, new RoutePlanner.Callback() {
                @Override public void onSuccess(List<RoutePlanner.RouteOption> routes, String label) {
                    mainHandler.post(() -> {
                        if (routes.isEmpty()) return;
                        routeOptions = routes;
                        selectedRoute = 0;
                        currentStepIndex = 0;
                        selectRoute(0);
                        statusValue.setText("NOVA ROTA CALCULADA APÓS DESVIO");
                    });
                }
                @Override public void onError(String message) {
                    mainHandler.post(() -> {
                        navigationActive = false;
                        statusValue.setText("RECÁLCULO INDISPONÍVEL • SIGA AS REGRAS DE TRÂNSITO");
                        nextInstruction.setText(message);
                    });
                }
            });
        }
    }

    // Distância aproximada ao segmento mais próximo da rota, não apenas ao vértice.
    private float distanceToRouteMeters(double lat, double lon, List<RoutePlanner.Point> points) {
        if (points == null || points.isEmpty()) return Float.MAX_VALUE;
        if (points.size() == 1) {
            float[] d = new float[1];
            Location.distanceBetween(lat, lon, points.get(0).lat, points.get(0).lon, d);
            return d[0];
        }
        double cosLat = Math.cos(Math.toRadians(lat));
        double px = lon * cosLat * 111320.0, py = lat * 110540.0;
        double best = Double.MAX_VALUE;
        for (int i = 1; i < points.size(); i++) {
            RoutePlanner.Point a = points.get(i - 1), b = points.get(i);
            double ax = a.lon * cosLat * 111320.0, ay = a.lat * 110540.0;
            double bx = b.lon * cosLat * 111320.0, by = b.lat * 110540.0;
            double dx = bx - ax, dy = by - ay, len2 = dx * dx + dy * dy;
            double t = len2 == 0 ? 0 : ((px - ax) * dx + (py - ay) * dy) / len2;
            t = Math.max(0, Math.min(1, t));
            double ex = px - (ax + t * dx), ey = py - (ay + t * dy);
            best = Math.min(best, Math.sqrt(ex * ex + ey * ey));
        }
        return (float) best;
    }

    private void registerGnss() {
        if (Build.VERSION.SDK_INT < 24 ||
                checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;
        try {
            if (gnssCallback == null) gnssCallback = new GnssStatus.Callback() {
                @Override public void onSatelliteStatusChanged(GnssStatus status) {
                    int visible = status.getSatelliteCount(), used = 0;
                    int gps = 0, galileo = 0, glonass = 0, beidou = 0, other = 0;
                    for (int i = 0; i < visible; i++) {
                        if (status.usedInFix(i)) used++;
                        switch (status.getConstellationType(i)) {
                            case GnssStatus.CONSTELLATION_GPS: gps++; break;
                            case GnssStatus.CONSTELLATION_GALILEO: galileo++; break;
                            case GnssStatus.CONSTELLATION_GLONASS: glonass++; break;
                            case GnssStatus.CONSTELLATION_BEIDOU: beidou++; break;
                            default: other++; break;
                        }
                    }
                    satellitesInView = visible;
                    satellitesUsed = used;
                    constellationSummary = "GPS " + gps + " • GAL " + galileo + " • GLO " + glonass
                            + " • BDS " + beidou + (other > 0 ? " • OUT " + other : "");
                    mainHandler.post(() -> {
                        if (satellitesValue != null)
                            satellitesValue.setText(satellitesUsed + "/" + satellitesInView + "\n" + constellationSummary);
                    });
                }
            };
            locationManager.registerGnssStatusCallback(gnssCallback, mainHandler);
        } catch (SecurityException ignored) { }
    }

    private void unregisterGnss() {
        if (Build.VERSION.SDK_INT >= 24 && gnssCallback != null) {
            try { locationManager.unregisterGnssStatusCallback(gnssCallback); }
            catch (Exception ignored) { }
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
    @Override public void onProviderEnabled(String provider) { }
    @Override public void onProviderDisabled(String provider) { if (gpsValue != null) gpsValue.setText("INDISP."); }
}
