package br.com.projetohorizonte.navigator;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int LOCATION_REQUEST = 41;
    private EditText destination;
    private TextView status;
    private TextView locationStatus;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 34, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFFF3F6FA);

        TextView brand = new TextView(this);
        brand.setText("HORIZONTE");
        brand.setTextSize(28);
        brand.setTextColor(0xFF173B63);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand, match());

        TextView subtitle = new TextView(this);
        subtitle.setText("ASSISTENTE DE NAVEGAÇÃO");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFF52677D);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 4, 0, 28);
        root.addView(subtitle, match());

        TextView explanation = new TextView(this);
        explanation.setText("O Google Maps continua sendo o aplicativo de navegação. O Horizonte inicia a rota nele; esta versão é uma etapa inicial de integração.");
        explanation.setTextSize(15);
        explanation.setTextColor(0xFF26394D);
        explanation.setPadding(14, 14, 14, 14);
        explanation.setBackgroundColor(0xFFE5EBF1);
        root.addView(explanation, match());

        TextView label = new TextView(this);
        label.setText("Destino");
        label.setTextSize(17);
        label.setTextColor(0xFF172B40);
        label.setPadding(0, 24, 0, 4);
        root.addView(label, match());

        destination = new EditText(this);
        destination.setSingleLine(true);
        destination.setHint("Digite o endereço ou destino");
        destination.setTextSize(16);
        destination.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        root.addView(destination, match());

        Button route = new Button(this);
        route.setText("NAVEGAR NO GOOGLE MAPS");
        route.setOnClickListener(v -> openRoute());
        LinearLayout.LayoutParams bp = match();
        bp.topMargin = 18;
        root.addView(route, bp);

        status = new TextView(this);
        status.setText("Pronto para abrir o Google Maps.");
        status.setTextSize(14);
        status.setTextColor(0xFF34495E);
        status.setPadding(0, 14, 0, 8);
        root.addView(status, match());

        Button location = new Button(this);
        location.setText("CONSULTAR LOCALIZAÇÃO DO APARELHO");
        location.setOnClickListener(v -> requestLocation());
        root.addView(location, match());

        locationStatus = new TextView(this);
        locationStatus.setText("A localização só será consultada após sua autorização.");
        locationStatus.setTextSize(13);
        locationStatus.setTextColor(0xFF52677D);
        locationStatus.setPadding(0, 8, 0, 12);
        root.addView(locationStatus, match());

        TextView note = new TextView(this);
        note.setText("TESTE DE INTEGRAÇÃO 0.2.0\n\nEsta versão testa a abertura do aplicativo Google Maps instalado no aparelho. Ainda não monitora trânsito, ocorrências, riscos, câmeras ou clima em tempo real e não controla a interface interna do Maps. Esses recursos exigem integrações adicionais e fontes verificáveis. Não substitui serviços de emergência.");
        note.setTextSize(13);
        note.setTextColor(0xFF5B6570);
        note.setPadding(14, 14, 14, 14);
        note.setBackgroundColor(0xFFE5EBF1);
        LinearLayout.LayoutParams np = match();
        np.topMargin = 14;
        root.addView(note, np);

        setContentView(root);
    }

    private LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void openRoute() {
        String target = destination.getText().toString().trim();
        if (target.isEmpty()) {
            destination.setError("Digite um destino");
            return;
        }

        // Prefer the native Google Maps navigation URI and address the Maps package directly.
        Uri navigationUri = Uri.parse("google.navigation:q=" + Uri.encode(target) + "&mode=d");
        Intent mapsIntent = new Intent(Intent.ACTION_VIEW, navigationUri);
        mapsIntent.setPackage("com.google.android.apps.maps");

        try {
            startActivity(mapsIntent);
            status.setText("Solicitação enviada ao Google Maps.");
            return;
        } catch (ActivityNotFoundException ignored) {
            // Continue with compatible Google Maps URL and then a generic map handler.
        } catch (Exception ignored) {
            // Continue to the fallbacks below.
        }

        Uri webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination="
                + Uri.encode(target) + "&travelmode=driving");
        Intent webIntent = new Intent(Intent.ACTION_VIEW, webUri);
        webIntent.setPackage("com.google.android.apps.maps");
        try {
            startActivity(webIntent);
            status.setText("Rota enviada ao Google Maps.");
            return;
        } catch (Exception ignored) {
            // Maps may not be installed or may not accept this URI.
        }

        Intent genericIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=" + Uri.encode(target)));
        try {
            startActivity(genericIntent);
            status.setText("Rota enviada ao aplicativo de mapas disponível.");
        } catch (Exception ex) {
            status.setText("Não foi possível abrir um aplicativo de mapas. Verifique se o Google Maps está instalado e atualizado.");
            Toast.makeText(this, "Nenhum aplicativo de mapas conseguiu abrir a rota.", Toast.LENGTH_LONG).show();
        }
    }

    private void requestLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            showLastLocation();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_REQUEST);
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == LOCATION_REQUEST) {
            boolean granted = false;
            for (int result : results) {
                if (result == PackageManager.PERMISSION_GRANTED) granted = true;
            }
            if (granted) showLastLocation();
            else locationStatus.setText("Localização não autorizada. A navegação no Google Maps continua disponível.");
        }
    }

    private void showLastLocation() {
        try {
            LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
            Location loc = null;
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            }
            if (loc == null && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
            if (loc == null) locationStatus.setText("Permissão concedida; ainda não há última localização disponível.");
            else locationStatus.setText(String.format(java.util.Locale.US,
                    "Última localização conhecida: %.5f, %.5f", loc.getLatitude(), loc.getLongitude()));
        } catch (SecurityException ex) {
            locationStatus.setText("Não foi possível consultar a localização.");
        } catch (Exception ex) {
            locationStatus.setText("Localização indisponível neste momento.");
        }
    }
}
