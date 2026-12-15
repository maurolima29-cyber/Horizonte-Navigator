package br.com.projetohorizonte.navigator;

import android.Manifest;
import android.app.Activity;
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
    private TextView locationStatus;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
        requestLocation();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 42, 32, 32);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFFF3F6FA);

        TextView brand = new TextView(this);
        brand.setText("HORIZONTE");
        brand.setTextSize(30);
        brand.setTextColor(0xFF173B63);
        brand.setGravity(Gravity.CENTER);
        brand.setPadding(0, 22, 0, 4);
        root.addView(brand, match());

        TextView subtitle = new TextView(this);
        subtitle.setText("NAVEGADOR INTELIGENTE");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFF52677D);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 30);
        root.addView(subtitle, match());

        TextView label = new TextView(this);
        label.setText("Para onde vamos?");
        label.setTextSize(17);
        label.setTextColor(0xFF172B40);
        root.addView(label, match());

        destination = new EditText(this);
        destination.setSingleLine(true);
        destination.setHint("Digite o endereço ou destino");
        destination.setTextSize(16);
        root.addView(destination, match());

        Button route = new Button(this);
        route.setText("ABRIR ROTA NO GOOGLE MAPS");
        route.setOnClickListener(v -> openRoute());
        LinearLayout.LayoutParams bp = match();
        bp.topMargin = 18;
        root.addView(route, bp);

        locationStatus = new TextView(this);
        locationStatus.setText("Localização: aguardando permissão");
        locationStatus.setTextSize(14);
        locationStatus.setTextColor(0xFF34495E);
        locationStatus.setPadding(0, 22, 0, 16);
        root.addView(locationStatus, match());

        TextView notice = new TextView(this);
        notice.setText("VERSÃO DE TESTE 0.1.0\n\nEsta versão abre rotas no Google Maps e tenta obter a última localização conhecida do aparelho. Alertas de assaltos, acidentes, câmeras públicas, meteorologia e conectividade via satélite ainda NÃO estão integrados. Não use esta versão como serviço de segurança ou emergência.");
        notice.setTextSize(14);
        notice.setTextColor(0xFF5B6570);
        notice.setPadding(16, 18, 16, 18);
        notice.setBackgroundColor(0xFFE5EBF1);
        LinearLayout.LayoutParams np = match();
        np.topMargin = 22;
        root.addView(notice, np);

        setContentView(root);
    }

    private LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void openRoute() {
        String target = destination.getText().toString().trim();
        if (target.isEmpty()) {
            destination.setError("Digite um destino");
            return;
        }
        Uri uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" +
                Uri.encode(target) + "&travelmode=driving");
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        if (intent.resolveActivity(getPackageManager()) != null) startActivity(intent);
        else Toast.makeText(this, "Não foi possível abrir o Google Maps.", Toast.LENGTH_LONG).show();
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
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) showLastLocation();
            else locationStatus.setText("Localização não autorizada. A rota ainda pode ser aberta.");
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
            if (loc == null) locationStatus.setText("Permissão concedida; aguardando uma localização disponível.");
            else locationStatus.setText(String.format(java.util.Locale.US,
                    "Última localização conhecida: %.5f, %.5f", loc.getLatitude(), loc.getLongitude()));
        } catch (SecurityException ex) {
            locationStatus.setText("Não foi possível consultar a localização.");
        }
    }
}
