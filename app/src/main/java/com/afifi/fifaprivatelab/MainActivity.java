package com.afifi.fifaprivatelab;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    // Replace this with the HTTPS address after the independent demo server is hosted.
    private static final String API_BASE_URL = "https://YOUR-SERVER-URL";
    private TextView statusText;
    private TextView dataText;
    private Button refreshButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 32, 24, 24);
        root.setBackgroundColor(0xFF101820);

        TextView title = new TextView(this);
        title.setText("FIFA SERVER LAB");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = new TextView(this);
        subtitle.setText("Independent community test client • No gameplay");
        subtitle.setTextColor(0xFFB8C7D1);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = 8;
        root.addView(subtitle, subParams);

        statusText = new TextView(this);
        statusText.setText("SERVER: NOT CHECKED");
        statusText.setTextColor(0xFFFFD166);
        statusText.setTextSize(16);
        statusText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        statusText.setPadding(0, 28, 0, 18);
        root.addView(statusText);

        refreshButton = new Button(this);
        refreshButton.setText("CHECK SERVER");
        root.addView(refreshButton, new LinearLayout.LayoutParams(-1, -2));

        TextView section = new TextView(this);
        section.setText("SERVER DATA");
        section.setTextColor(0xFFFFFFFF);
        section.setTextSize(17);
        section.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams sectionParams = new LinearLayout.LayoutParams(-1, -2);
        sectionParams.topMargin = 24;
        root.addView(section, sectionParams);

        dataText = new TextView(this);
        dataText.setText("Player and club data will appear here after the server is connected.");
        dataText.setTextColor(0xFFE5EDF2);
        dataText.setTextSize(14);
        dataText.setPadding(0, 12, 0, 12);
        root.addView(dataText, new LinearLayout.LayoutParams(-1, -2));

        TextView footer = new TextView(this);
        footer.setText("Unofficial demo project. Not connected to EA services.");
        footer.setTextColor(0xFF8FA3B0);
        footer.setTextSize(11);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = 24;
        root.addView(footer, footerParams);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);

        refreshButton.setOnClickListener(v -> checkServer());
    }

    private void checkServer() {
        refreshButton.setEnabled(false);
        statusText.setText("SERVER: CONNECTING...");
        dataText.setText("Requesting demo data from the project server...");

        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(API_BASE_URL + "/api/health");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);

                int code = connection.getResponseCode();
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(code >= 200 && code < 300
                        ? connection.getInputStream() : connection.getErrorStream())
                );
                StringBuilder body = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
                reader.close();

                JSONObject health = new JSONObject(body.toString());
                boolean online = code >= 200 && code < 300 && health.optBoolean("ok", false);
                String result = online
                    ? "SERVER: ONLINE • " + health.optString("version", "unknown")
                    : "SERVER: ERROR • HTTP " + code;

                runOnUiThread(() -> {
                    statusText.setText(result);
                    if (online) loadPlayers();
                    else {
                        dataText.setText("The server returned an error. Check the server URL and deployment.");
                        refreshButton.setEnabled(true);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    statusText.setText("SERVER: OFFLINE");
                    dataText.setText("Cannot connect. The server may not be hosted yet, or its HTTPS URL is not configured.");
                    refreshButton.setEnabled(true);
                });
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }

    private void loadPlayers() {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(API_BASE_URL + "/api/v1/players");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder body = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
                reader.close();

                JSONObject response = new JSONObject(body.toString());
                StringBuilder display = new StringBuilder();
                display.append("Demo players: ").append(response.optInt("count", 0)).append("\n\n");
                org.json.JSONArray players = response.optJSONArray("players");
                if (players != null) {
                    for (int i = 0; i < players.length(); i++) {
                        JSONObject player = players.getJSONObject(i);
                        display.append(player.optString("name"))
                            .append("  •  ").append(player.optString("position"))
                            .append("  •  OVR ").append(player.optInt("overall"))
                            .append("\n").append(player.optString("club"))
                            .append("\n\n");
                    }
                }
                String finalDisplay = display.toString();
                runOnUiThread(() -> {
                    dataText.setText(finalDisplay);
                    refreshButton.setEnabled(true);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    dataText.setText("Server is online, but player data could not be loaded.");
                    refreshButton.setEnabled(true);
                });
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }
}
