package br.com.projetohorizonte.navigator;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Tela principal do Horizonte: centro de comando periférico.
 * O Google Maps é aberto como aplicativo hospedeiro; o mapa MapLibre permanece
 * acessível como modo alternativo pela MainActivity.
 */
public class HostActivity extends Activity {
    private static final int OVERLAY_REQUEST = 81;
    private static final int LOCATION_REQUEST = 82;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildHome();
        handleIncomingShare(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingShare(intent);
    }

    private void handleIncomingShare(Intent intent) {
        if (intent == null || !Intent.ACTION_SEND.equals(intent.getAction())) return;
        String shared = intent.getStringExtra(Intent.EXTRA_TEXT);
        if (shared == null || shared.trim().isEmpty()) {
            if (status != null) status.setText("COMPARTILHAMENTO RECEBIDO SEM TEXTO.");
            return;
        }
        shared = shared.trim();
        double[] coordinates = extractCoordinates(shared);
        String label = shared.replaceAll("https?://\\S+", " ").replaceAll("\\s+", " ").trim();
        if (label.isEmpty()) label = extractPlaceLabel(shared);
        if (label.isEmpty()) label = shared;
        if (label.length() > 100) label = label.substring(0, 97) + "...";

        android.content.SharedPreferences prefs = getSharedPreferences("horizonte_context", MODE_PRIVATE);
        android.content.SharedPreferences.Editor edit = prefs.edit();
        edit.putString("destination_label", label);
        edit.putString("destination_raw", shared);
        edit.putBoolean("destination_has_coordinates", coordinates != null);
        if (coordinates != null) {
            edit.putString("destination_latitude", Double.toString(coordinates[0]));
            edit.putString("destination_longitude", Double.toString(coordinates[1]));
        } else {
            edit.remove("destination_latitude");
            edit.remove("destination_longitude");
        }
        edit.apply();
        if (status != null) status.setText(coordinates == null
                ? "DESTINO RECEBIDO  •  coordenadas não identificadas; confira o local compartilhado."
                : "DESTINO RECEBIDO  •  coordenadas reconhecidas; ative o HUD para ver distância e direção.");
        Toast.makeText(this, "Destino recebido pelo Horizonte.", Toast.LENGTH_LONG).show();
        if (coordinates == null) resolveShortMapLinkAsync(shared, label);
    }

    private void resolveShortMapLinkAsync(String shared, String originalLabel) {
        Matcher linkMatcher = Pattern.compile("https?://\\S+").matcher(shared);
        String link = null;
        if (linkMatcher.find()) {
            String candidate = linkMatcher.group().replaceAll("[),.;]+$", "");
            Uri parsed = Uri.parse(candidate);
            String host = parsed.getHost();
            if (host != null && (host.equalsIgnoreCase("maps.app.goo.gl")
                    || host.equalsIgnoreCase("goo.gl"))) link = candidate;
        }

        if (status != null) status.setText("DESTINO RECEBIDO  •  identificando as coordenadas do endereço...");
        final String shortLink = link;
        new Thread(() -> {
            String resolved = null;
            if (shortLink != null) {
                HttpURLConnection connection = null;
                try {
                    connection = (HttpURLConnection) new URL(shortLink).openConnection();
                    connection.setInstanceFollowRedirects(true);
                    connection.setConnectTimeout(8000);
                    connection.setReadTimeout(8000);
                    connection.setRequestMethod("GET");
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36");
                    int response = connection.getResponseCode();
                    if (response >= 200 && response < 400) resolved = connection.getURL().toString();
                } catch (Exception ignored) {
                } finally {
                    if (connection != null) connection.disconnect();
                }
            }

            double[] resolvedCoordinates = resolved == null ? null : extractCoordinates(resolved);
            String resolvedLabel = resolved == null ? "" : extractPlaceLabel(resolved);
            String query = originalLabel;
            if (resolved != null && !resolved.isEmpty()) {
                android.content.SharedPreferences.Editor linkEdit =
                        getSharedPreferences("horizonte_context", MODE_PRIVATE).edit();
                linkEdit.putString("destination_resolved_url", resolved);
                if (!resolvedLabel.isEmpty()) {
                    linkEdit.putString("destination_label", resolvedLabel);
                    query = resolvedLabel;
                }
                linkEdit.apply();
            }

            // Fallback gratuito do Android: tenta converter o endereço compartilhado em coordenadas.
            // Geocoder depende do serviço de localização/rede disponível no aparelho.
            if (resolvedCoordinates == null && query != null && !query.trim().isEmpty()
                    && !query.matches("(?i)^https?://.*")) {
                try {
                    Geocoder geocoder = new Geocoder(this, java.util.Locale.getDefault());
                    java.util.List<Address> matches = geocoder.getFromLocationName(query, 1);
                    if (matches != null && !matches.isEmpty()) {
                        Address address = matches.get(0);
                        if (address.hasLatitude() && address.hasLongitude()) {
                            double lat = address.getLatitude();
                            double lon = address.getLongitude();
                            if (lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180) {
                                resolvedCoordinates = new double[]{lat, lon};
                            }
                        }
                    }
                } catch (Exception ignored) { }
            }

            final double[] coordinates = resolvedCoordinates;
            if (coordinates != null) {
                android.content.SharedPreferences.Editor coordinateEdit =
                        getSharedPreferences("horizonte_context", MODE_PRIVATE).edit();
                coordinateEdit.putBoolean("destination_has_coordinates", true);
                coordinateEdit.putString("destination_latitude", Double.toString(coordinates[0]));
                coordinateEdit.putString("destination_longitude", Double.toString(coordinates[1]));
                coordinateEdit.apply();
            }
            final boolean hasCoordinates = coordinates != null;
            runOnUiThread(() -> {
                if (status != null) status.setText(hasCoordinates
                        ? "DESTINO IDENTIFICADO  •  coordenadas obtidas; confira distância e azimute no HUD."
                        : "DESTINO RECEBIDO  •  endereço reconhecido, mas as coordenadas não foram localizadas.");
            });
        }).start();
    }

    private String extractPlaceLabel(String value) {
        Matcher matcher = Pattern.compile("/place/([^/?]+)").matcher(value);
        if (matcher.find()) {
            String decoded = Uri.decode(matcher.group(1)).replace('+', ' ').trim();
            return decoded.length() > 100 ? decoded.substring(0, 97) + "..." : decoded;
        }
        Uri uri = Uri.parse(value);
        for (String key : new String[]{"q", "query", "destination"}) {
            String candidate = uri.getQueryParameter(key);
            if (candidate != null && !candidate.trim().isEmpty()
                    && !candidate.matches("-?\\\\d+(?:\\\\.\\\\d+)?,\\\\s*-?\\\\d+(?:\\\\.\\\\d+)?")) {
                candidate = candidate.trim();
                return candidate.length() > 100 ? candidate.substring(0, 97) + "..." : candidate;
            }
        }
        return "";
    }

    private double[] extractCoordinates(String value) {
        String[] patterns = {
                "@(-?[0-9]{1,2}(?:\\.[0-9]+)?),\\s*(-?[0-9]{1,3}(?:\\.[0-9]+)?)",
                "!3d(-?[0-9]{1,2}(?:\\.[0-9]+)?)!4d(-?[0-9]{1,3}(?:\\.[0-9]+)?)",
                "(-?[0-9]{1,2}\\.[0-9]+)\\s*,\\s*(-?[0-9]{1,3}\\.[0-9]+)"
        };
        for (String expression : patterns) {
            Matcher matcher = Pattern.compile(expression).matcher(value);
            if (matcher.find()) {
                try {
                    double lat = Double.parseDouble(matcher.group(1));
                    double lon = Double.parseDouble(matcher.group(2));
                    if (lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180) return new double[]{lat, lon};
                } catch (NumberFormatException ignored) { }
            }
        }
        return null;
    }

    private void buildHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(4, 11, 19));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(20));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("HORIZONTE");
        title.setTextColor(Color.rgb(91, 222, 248));
        title.setTextSize(26);
        title.setTypeface(null, 1);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("NAVEGAÇÃO INTELIGENTE  •  CENTRO DE COMANDO");
        subtitle.setTextColor(Color.rgb(164, 204, 221));
        subtitle.setTextSize(11);
        subtitle.setPadding(0, dp(3), 0, dp(18));
        root.addView(subtitle);

        TextView explanation = new TextView(this);
        explanation.setText("O Google Maps será sua tela principal de navegação. Digite o destino e escolha a rota diretamente nele. O Horizonte acompanha ao redor, com instrumentos e alertas próprios.");
        explanation.setTextColor(Color.WHITE);
        explanation.setTextSize(14);
        explanation.setLineSpacing(dp(3), 1f);
        explanation.setPadding(dp(13), dp(13), dp(13), dp(13));
        explanation.setBackground(face(Color.rgb(15, 34, 49), Color.rgb(40, 111, 137)));
        root.addView(explanation, matchWrap());
        
        TextView maps = command("ABRIR GOOGLE MAPS  ↗", true);
        maps.setOnClickListener(v -> openGoogleMaps());
        LinearLayout.LayoutParams mapsParams = matchWrap();
        mapsParams.topMargin = dp(22);
        root.addView(maps, mapsParams);

        TextView hud = command("ATIVAR PAINEL HUD  ◈", false);
        hud.setOnClickListener(v -> enableHud());
        LinearLayout.LayoutParams hudParams = matchWrap();
        hudParams.topMargin = dp(10);
        root.addView(hud, hudParams);

        TextView fallback = command("MAPA ALTERNATIVO DO HORIZONTE", false);
        fallback.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        LinearLayout.LayoutParams fallbackParams = matchWrap();
        fallbackParams.topMargin = dp(10);
        root.addView(fallback, fallbackParams);

        TextView sourcesTitle = new TextView(this);
        sourcesTitle.setText("CENTRAIS E FONTES PÚBLICAS");
        sourcesTitle.setTextColor(Color.rgb(91, 222, 248));
        sourcesTitle.setTextSize(12);
        sourcesTitle.setTypeface(null, 1);
        sourcesTitle.setPadding(0, dp(24), 0, dp(8));
        root.addView(sourcesTitle);

        addSource(root, "COR RIO  •  CÂMERAS E OCORRÊNCIAS", () -> openCor());
        addSource(root, "INFORMES DO COR", () -> openUrl("https://cor.rio/ultimas-noticias/"));
        addSource(root, "ALERTA RIO  •  TEMPO E CHUVAS", () -> openUrl("https://alertario.rio.rj.gov.br/"));
        addSource(root, "DATA.RIO  •  DADOS MUNICIPAIS", () -> openUrl("https://www.data.rio/"));
        addSource(root, "ISP DADOS  •  SEGURANÇA PÚBLICA", () -> openUrl("https://www.ispdados.rj.gov.br/"));

        status = new TextView(this);
        status.setText("SISTEMA PRONTO  •  MAPS E HUD SÃO INDEPENDENTES");
        status.setTextColor(Color.rgb(126, 211, 232));
        status.setTextSize(11);
        status.setPadding(0, dp(20), 0, 0);
        root.addView(status);
        setContentView(scroll);
    }

    private void enableHud() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            status.setText("AUTORIZAÇÃO NECESSÁRIA  •  habilite a sobreposição do Horizonte.");
            Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(permission, OVERLAY_REQUEST);
            return;
        }
        requestLocationAndStartHud();
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OVERLAY_REQUEST) {
            if (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)) {
                requestLocationAndStartHud();
            } else {
                status.setText("HUD DESATIVADO  •  permissão de sobreposição não concedida.");
            }
        }
    }

    private void requestLocationAndStartHud() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
            return;
        }
        startHud();
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == LOCATION_REQUEST) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startHud();
            else status.setText("HUD SEM GPS  •  permissão de localização não concedida.");
        }
    }

    private void startHud() {
        try {
            Intent service = new Intent(this, HorizonHudService.class);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
            else startService(service);
            status.setText("HUD SOLICITADO  •  abra o Google Maps para usar o painel sobre ele.");
            Toast.makeText(this, "Painel Horizonte ativado. Agora abra o Google Maps.", Toast.LENGTH_LONG).show();
        } catch (SecurityException e) {
            status.setText("NÃO FOI POSSÍVEL INICIAR O HUD  •  verifique as permissões.");
        }
    }

    private void openGoogleMaps() {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage("com.google.android.apps.maps");
            if (launch != null) {
                startActivity(launch);
            } else {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps")));
            }
        } catch (Exception e) {
            status.setText("GOOGLE MAPS NÃO PÔDE SER ABERTO NESTE APARELHO.");
            Toast.makeText(this, "Instale ou atualize o Google Maps para continuar.", Toast.LENGTH_LONG).show();
        }
    }

    private void openCor() {
        final String packageName = "bugarin.t.comando";
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch != null) startActivity(launch);
            else openUrl("https://play.google.com/store/apps/details?id=" + packageName);
        } catch (Exception e) { openUrl("https://cor.rio/"); }
    }

    private void openUrl(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { Toast.makeText(this, "Não foi possível abrir a fonte selecionada.", Toast.LENGTH_SHORT).show(); }
    }

    private void addSource(LinearLayout parent, String label, Runnable action) {
        TextView item = command(label, false);
        item.setTextSize(10);
        item.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = matchWrap();
        p.topMargin = dp(6);
        parent.addView(item, p);
    }

    private TextView command(String label, boolean primary) {
        TextView view = new TextView(this);
        view.setText(label);
        view.setTextColor(primary ? Color.rgb(5, 22, 33) : Color.rgb(154, 231, 247));
        view.setTextSize(primary ? 15 : 12);
        view.setTypeface(null, 1);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(12), dp(15), dp(12), dp(15));
        view.setBackground(face(primary ? Color.rgb(91, 222, 248) : Color.rgb(13, 32, 47),
                primary ? Color.rgb(145, 239, 255) : Color.rgb(48, 133, 160)));
        view.setClickable(true);
        view.setFocusable(true);
        return view;
    }

    private GradientDrawable face(int fill, int stroke) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{fill, Color.rgb(Math.max(0, Color.red(fill)-5),
                        Math.max(0, Color.green(fill)-5), Math.max(0, Color.blue(fill)-5))});
        d.setCornerRadius(dp(10));
        d.setStroke(dp(1), stroke);
        return d;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
