package br.com.projetohorizonte.navigator;

import android.accessibilityservice.AccessibilityService;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.view.accessibility.AccessibilityEvent;
import java.util.Locale;

public class MapsCompanionService extends AccessibilityService {
    private static final String MAPS_PACKAGE = "com.google.android.apps.maps";
    private static final String CHANNEL_ID = "horizonte_maps_companion";
    private static final int NOTIFICATION_ID = 1746;
    private boolean mapsWasForeground = false;
    private long lastAnnouncement = 0L;
    private TextToSpeech speech;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        speech = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS && speech != null) speech.setLanguage(new Locale("pt", "BR"));
        });
        createNotificationChannel();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        String packageName = event.getPackageName().toString();
        if (MAPS_PACKAGE.equals(packageName)) {
            if (!mapsWasForeground && event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                mapsWasForeground = true;
                announceMapsDetected();
            }
        } else if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            mapsWasForeground = false;
        }
    }

    private void announceMapsDetected() {
        long now = SystemClock.elapsedRealtime();
        if (now - lastAnnouncement < 10000L) return;
        lastAnnouncement = now;
        if (speech != null) speech.speak(
                "Google Maps detectado. Horizonte está ativo como assistente complementar.",
                TextToSpeech.QUEUE_FLUSH, null, "horizonte_maps_detected");
        showNotification();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Assistente do Google Maps", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Aviso quando o Google Maps é aberto com o Horizonte habilitado.");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void showNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null) return;
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID) : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Horizonte — Google Maps detectado")
                .setContentText("Assistente complementar ativo. Alertas de trânsito e segurança ainda não estão conectados.")
                .setContentIntent(pending).setAutoCancel(true);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) builder.setPriority(Notification.PRIORITY_LOW);
        if (Build.VERSION.SDK_INT < 33 ||
                checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED) {
            manager.notify(NOTIFICATION_ID, builder.build());
        }
    }

    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        if (speech != null) { speech.stop(); speech.shutdown(); speech = null; }
        super.onDestroy();
    }
}
