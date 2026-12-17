 package com.jarvis.app;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
public class MainActivity extends Activity {
    TextToSpeech tts;
    TextView t;
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(50,50,50,50);
        t = new TextView(this);
        t.setText("JARVIS\n\nTap SPEAK and talk to me.");
        t.setTextSize(24);
        Button btn = new Button(this);
        btn.setText("SPEAK");
        l.addView(t);
        l.addView(btn);
        setContentView(l);
        tts = new TextToSpeech(this, s -> {
            if (s == TextToSpeech.SUCCESS) tts.setLanguage(Locale.US);
        });
        btn.setOnClickListener(v -> {
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US");
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now");
            try { startActivityForResult(i, 1); }
            catch (Exception e) { reply("Sorry, speech recognition is not available on this phone."); }
        });
    }
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 1 && res == RESULT_OK && data != null) {
            ArrayList<String> r = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (r != null && !r.isEmpty()) handle(r.get(0).toLowerCase());
        }
    }
    void handle(String s) {
        t.setText("JARVIS\n\nYou: " + s);
        if (s.contains("hello") || s.contains("hi")) reply("Hello Mr Emmanuel. How can I help you?");
        else if (s.contains("time")) reply("The time is " + new SimpleDateFormat("h:mm a", Locale.US).format(new Date()));
        else if (s.contains("date") || s.contains("today")) reply("Today is " + new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.US).format(new Date()));
        else if (s.contains("your name")) reply("I am Jarvis, your personal assistant.");
        else if (s.contains("how are you")) reply("I am fine, thank you. How are you?");
        else reply("You said: " + s);
    }
    void reply(String s) {
        t.append("\n\nJarvis: " + s);
        if (tts != null) tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
    }
                     }
