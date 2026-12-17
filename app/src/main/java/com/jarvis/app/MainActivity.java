package com.jarvis.app;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    TextToSpeech tts;
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(50,50,50,50);
        TextView t = new TextView(this);
        t.setText("Hello Mr Emmanuel, I am Jarvis");
        t.setTextSize(24);
        Button btn = new Button(this);
        btn.setText("SPEAK");
        l.addView(t);
        l.addView(btn);
        setContentView(l);
        tts = new TextToSpeech(this, s -> {
            if (s == TextToSpeech.SUCCESS) tts.setLanguage(Locale.US);
        });
        btn.setOnClickListener(v ->
            tts.speak("Hello Mr Emmanuel, I am Jarvis, at your service", TextToSpeech.QUEUE_FLUSH, null, null));
    }
}
