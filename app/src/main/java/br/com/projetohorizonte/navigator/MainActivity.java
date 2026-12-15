package br.com.projetohorizonte.navigator;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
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

    @Override protected void onResume() {
        super.onResume();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 30, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFFF3F6FA);
        scroll.addView(root);

        TextView brand = new TextView(this);
        brand.setText("HORIZONTE");
        brand.setTextSize(28);
        brand.setTextColor(0xFF173B63);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand, match());

        TextView subtitle = new TextView(this);
        subtitle.setText("ASSISTENTE COMPLEMENTAR DO GOOGLE MAPS");
        subtitle.setTextSize(13);
        subtitle.setTextColor(0xFF52677D);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 4, 0, 22);
        root.addView(subtitle, match());

        TextView explanation = new TextView(this);
        explanation.setText("O Google Maps continua sendo o navegador real. O Horizonte permite informar um destino, abrir a navegação e consultar a última localização conhecida mediante sua autorização. Esta versão não usa serviço de Acessibilidade.");
        stylePanel(explanation);
        root.addView(explanation, match());

        TextView label = new TextView(this);
        label.setText("Destino");
        label.setTextSize(17);
        label.setTextColor(0xFF172B40);
        label.setPadding(0, 12, 0, 4);
        root.addView(label, match());

        destination = new EditText(this);
        destination.setSingleLine(true);
        destination.setHint("Digite o endereço ou destino");
        destination.setTextSize(16);
        destination.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        root.addView(destination, match());

        Button route = new Button(this);
        route.setText("NAVEGAR NO GOOGLE MAPS");
        route.setOnClickListener(v -> openRoute());
        LinearLayout.LayoutParams bp = match();
        bp.topMargin = 12;
        root.addView(route, bp);

        status = new TextView(this);
        status.setText("Pronto para abrir o Google Maps.");
        status.setTextSize(14);
        status.setTextColor(0xFF34495E);
        status.setPadding(0, 10, 0, 8);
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

        TextView limits = new TextView(this);
        limits.setText("O QUE ESTA VERSÃO FAZ E NÃO FAZ\n\n✓ Abre a navegação no Google Maps real.\n✓ Detecta quando o Maps aparece em primeiro plano, se você ativar o serviço.\n✓ Emite um aviso de voz e uma notificação ao entrar no Maps.\n\nAinda não analisa trânsito, assaltos, acidentes, bloqueios, clima ou câmeras em tempo real. Não acompanha instruções de rota nem calcula desvios. Essas funções dependem de fontes de dados verificáveis e integrações futuras. Não substitui serviços de emergência.");
        stylePanel(limits);
        LinearLayout.LayoutParams lp = match();
        lp.topMargin = 12;
        root.addView(limits, lp);

        setContentView(scroll);
        refreshCompanionStatus();
    }

    private void stylePanel(TextView view) {
        view.setTextSize(14);
        view.setTextColor(0xFF26394D);
        view.setPadding(14, 14, 14, 14);
        view.setBackgroundColor(0xFFE5EBF1);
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

        Uri navigationUri = Uri.parse("google.navigation:q=" + Uri.encode(target) + "&mode=d");
        Intent mapsIntent = new Intent(Intent.ACTION_VIEW, navigationUri);
        mapsIntent.setPackage("com.google.android.apps.maps");
        try {
            startActivity(mapsIntent);
            status.setText("Solicitação enviada ao Google Maps.");
            return;
        } catch (ActivityNotFoundException ignored) {
        } catch (Exception ignored) {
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
            for (int result : results) if (result == PackageManager.PERMISSION_GRANTED) granted = true;
            if (granted) showLastLocation();
            else locationStatus.setText("Localização não autorizada. A navegação no Google Maps continua disponível.");
        }
    }

    private void showLastLocation() {
        try {
            LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
            Location loc = null;
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
                loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (loc == null && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)
                loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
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
