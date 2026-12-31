package com.alif.social;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private LinearLayout messageBox;
    private ScrollView scrollView;
    private EditText input;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("alif_chat", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B141A"));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(Color.parseColor("#1F2C34"));
        topBar.setPadding(30, 25, 20, 25);

        TextView name = new TextView(this);
        name.setText(isOnline() ? "আলিফ  •  অনলাইন" : "আলিফ  •  অফলাইন");
        name.setTextColor(Color.WHITE);
        name.setTextSize(20);
        name.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        topBar.addView(name);

        Button audioCall = new Button(this);
        audioCall.setText("📞");
        audioCall.setOnClickListener(v -> addMessage("📞 অডিও কল আসছে পরের ধাপে", false, true));
        topBar.addView(audioCall);

        Button videoCall = new Button(this);
        videoCall.setText("🎥");
        videoCall.setOnClickListener(v -> addMessage("🎥 ভিডিও কল আসছে পরের ধাপে", false, true));
        topBar.addView(videoCall);

        root.addView(topBar);

        messageBox = new LinearLayout(this);
        messageBox.setOrientation(LinearLayout.VERTICAL);
        messageBox.setPadding(25, 25, 25, 25);

        scrollView = new ScrollView(this);
        scrollView.addView(messageBox);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(scrollView);

        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER_VERTICAL);
        bottomBar.setPadding(20, 15, 20, 15);

        input = new EditText(this);
        input.setHint("মেসেজ লিখুন");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bottomBar.addView(input);

        Button voice = new Button(this);
        voice.setText("🎙️");
        voice.setOnClickListener(v -> sendMessage("🎙️ ভয়েস মেসেজ"));
        bottomBar.addView(voice);

        Button send = new Button(this);
        send.setText("পাঠান");
        send.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) {
                sendMessage(text);
                input.setText("");
            }
        });
        bottomBar.addView(send);

        root.addView(bottomBar);
        setContentView(root);

        loadMessages();
    }

    private boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    private void sendMessage(String text) {
        boolean online = isOnline();
        addMessage(text, true, online);
        saveMessage(text, true, online);
    }

    private void addMessage(String text, boolean mine, boolean sent) {
        String label = text;
        if (mine) label = text + (sent ? "  ✓" : "  🕐 জমা আছে");

        TextView bubble = new TextView(this);
        bubble.setText(label);
        bubble.setTextSize(17);
        bubble.setTextColor(Color.WHITE);
        bubble.setPadding(30, 20, 30, 20);
        bubble.setBackgroundColor(Color.parseColor(mine ? "#005C4B" : "#1F2C34"));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.gravity = mine ? Gravity.END : Gravity.START;
        params.topMargin = 12;
        bubble.setLayoutParams(params);

        messageBox.addView(bubble);
        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void saveMessage(String text, boolean mine, boolean sent) {
        try {
            JSONArray arr = new JSONArray(prefs.getString("messages", "[]"));
            JSONObject obj = new JSONObject();
            obj.put("text", text);
            obj.put("mine", mine);
            obj.put("sent", sent);
            arr.put(obj);
            prefs.edit().putString("messages", arr.toString()).apply();
        } catch (Exception e) {
        }
    }

    private void loadMessages() {
        try {
            JSONArray arr = new JSONArray(prefs.getString("messages", "[]"));
            if (arr.length() == 0) {
                addMessage("আসসালামু আলাইকুম বস, আলিফে স্বাগতম", false, true);
                return;
            }
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                addMessage(obj.getString("text"), obj.getBoolean("mine"), obj.getBoolean("sent"));
            }
        } catch (Exception e) {
        }
    }
}
