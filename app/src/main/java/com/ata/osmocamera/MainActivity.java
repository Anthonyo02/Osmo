package com.ata.osmocamera;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class MainActivity extends Activity {
    private ExoPlayer player;
    private PlayerView playerView;
    private EditText streamUrl;
    private TextView status;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(10, 15, 25));
        getWindow().setNavigationBarColor(Color.rgb(10, 15, 25));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 18, 22, 18);
        root.setBackgroundColor(Color.rgb(10, 15, 25));

        TextView title = new TextView(this);
        title.setText("ATA  OSMO CAMERA"); title.setTextColor(Color.WHITE); title.setTextSize(22); title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, 54));
        status = new TextView(this);
        status.setText("Prêt · Connectez le téléphone au Wi-Fi de votre caméra DJI dans les paramètres Android.");
        status.setTextColor(Color.LTGRAY); status.setTextSize(13);
        root.addView(status, new LinearLayout.LayoutParams(-1, 54));
        playerView = new PlayerView(this);
        playerView.setUseController(true);
        root.addView(playerView, new LinearLayout.LayoutParams(-1, 0, 1));
        streamUrl = new EditText(this);
        streamUrl.setSingleLine(true); streamUrl.setTextColor(Color.WHITE); streamUrl.setHintTextColor(Color.GRAY);
        streamUrl.setHint("URL du flux RTSP (si disponible)");
        streamUrl.setText("rtsp://192.168.0.1:8554/live");
        root.addView(streamUrl, new LinearLayout.LayoutParams(-1, 52));
        Button connect = new Button(this); connect.setText("CONNECTER AU FLUX");
        root.addView(connect, new LinearLayout.LayoutParams(-1, 56));
        connect.setOnClickListener(v -> startStream());
        Button stop = new Button(this); stop.setText("ARRÊTER LA LECTURE");
        root.addView(stop, new LinearLayout.LayoutParams(-1, 52));
        stop.setOnClickListener(v -> { if (player != null) player.stop(); status.setText("Lecture arrêtée."); });
        TextView note = new TextView(this);
        note.setText("Note : le protocole Wi-Fi Live View de l’Osmo Action 4 n’est pas publiquement documenté comme flux RTSP. Cette version teste un flux RTSP standard ; l’URL ci-dessus est un exemple, pas une adresse DJI vérifiée.");
        note.setTextColor(Color.rgb(255, 190, 100)); note.setTextSize(12);
        root.addView(note, new LinearLayout.LayoutParams(-1, 76));
        setContentView(root);
    }

    private void startStream() {
        String url = streamUrl.getText().toString().trim();
        if (!url.startsWith("rtsp://") && !url.startsWith("http://") && !url.startsWith("https://")) {
            Toast.makeText(this, "Entrez une URL RTSP ou HTTP valide", Toast.LENGTH_LONG).show(); return;
        }
        if (player != null) player.release();
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        player.addListener(new Player.Listener() {
            @Override public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_BUFFERING) status.setText("Connexion au flux vidéo…");
                else if (state == Player.STATE_READY) status.setText("Flux vidéo connecté.");
                else if (state == Player.STATE_ENDED) status.setText("Fin du flux.");
            }
            @Override public void onPlayerError(androidx.media3.common.PlaybackException error) {
                status.setText("Impossible de lire le flux : vérifiez l’URL et la compatibilité du protocole.");
                Toast.makeText(MainActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        player.setMediaItem(MediaItem.fromUri(url)); player.prepare(); player.play();
    }
    @Override protected void onStop() { super.onStop(); if (player != null) { player.release(); player = null; } }
}
