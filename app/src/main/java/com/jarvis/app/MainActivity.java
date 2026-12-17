 package com.jarvis.app;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    TextToSpeech tts; TextView status; FaceView face;
    SharedPreferences mem; boolean listening=false;

    class FaceView extends View {
        boolean talking=false; float blink=1;
        FaceView(Context c){super(c);}
        protected void onDraw(Canvas cv){
            super.onDraw(cv);
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            cv.drawColor(Color.BLACK);
            p.setColor(Color.CYAN); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(8);
            float cx=getWidth()/2f, cy=getHeight()/2f;
            cv.drawCircle(cx,cy,320,p);
            p.setStyle(Paint.Style.FILL);
            cv.drawOval(cx-160,cy-90*blink,cx-60,cy+10*blink,p);
            cv.drawOval(cx+60,cy-90*blink,cx+160,cy+10*blink,p);
            if(talking) cv.drawOval(cx-90,cy+110,cx+90,cy+190,p);
            else cv.drawRect(cx-90,cy+140,cx+90,cy+155,p);
        }
    }

    protected void onCreate(Bundle b){
        super.onCreate(b);
        mem=getSharedPreferences("jarvis",MODE_PRIVATE);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        face=new FaceView(this);
        root.addView(face,new LinearLayout.LayoutParams(-1,0,1));
        status=new TextView(this); status.setTextColor(Color.CYAN);
        status.setTextSize(20); status.setGravity(Gravity.CENTER);
        status.setText("Tap face and talk");
        root.addView(status);
        setContentView(root);
        requestPermissions(new String[]{"android.permission.RECORD_AUDIO","android.permission.READ_PHONE_STATE","android.permission.READ_CONTACTS","android.permission.POST_NOTIFICATIONS"},1);
        tts=new TextToSpeech(this,s->{ if(s==TextToSpeech.SUCCESS){tts.setLanguage(Locale.US); speak("Hello "+mem.getString("name","sir")+", Jarvis ready");}});
        face.setOnClickListener(v->listen());
        new Handler().postDelayed(new Runnable(){public void run(){
            face.blink=face.blink==1?0.1f:1; face.invalidate();
            new Handler().postDelayed(this,face.blink==1?2800:150);
        }},1000);
        try{startForegroundService(new Intent(this,JarvisService.class));}catch(Exception e){}
    }

    void speak(String t){
        status.setText(t); face.talking=true; face.invalidate();
        tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"1");
        new Handler().postDelayed(()->{face.talking=false;face.invalidate();},Math.max(1200,t.length()*70));
    }

    void listen(){
        if(listening) return; listening=true;
        status.setText("Listening...");
        SpeechRecognizer sr=SpeechRecognizer.createSpeechRecognizer(this);
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        sr.setRecognitionListener(new RecognitionListener(){
            public void onResults(Bundle r){
                listening=false;
                ArrayList<String> a=r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if(a!=null&&!a.isEmpty()) brain(a.get(0).toLowerCase());
            }
            public void onError(int e){listening=false;status.setText("Tap face and talk");}
            public void onReadyForSpeech(Bundle p){} public void onBeginningOfSpeech(){}
            public void onRmsChanged(float v){} public void onBufferReceived(byte[] b){}
            public void onEndOfSpeech(){} public void onPartialResults(Bundle p){}
            public void onEvent(int t,Bundle p){}
        });
        sr.startListening(i);
    }

    void brain(String q){
        status.setText("You: "+q);
        if(q.startsWith("my name is ")){
            String n=q.replace("my name is ","").trim();
            mem.edit().putString("name",n).apply(); speak("Saved. Hello "+n);
        } else if(q.contains("my name")){
            speak("Your name is "+mem.getString("name","not saved yet"));
        } else if(q.startsWith("remember ")){
            mem.edit().putString("note",q.replace("remember ","")).apply(); speak("I will remember that");
        } else if(q.contains("what did i tell you")||q.contains("remember what")){
            speak(mem.getString("note","You told me nothing yet"));
        } else if(q.contains("time")){
            speak("Time is "+new java.text.SimpleDateFormat("h:mm a").format(new Date()));
        } else if(q.contains("date")||q.contains("today")){
            speak("Today is "+new java.text.SimpleDateFormat("EEEE, d MMMM yyyy").format(new Date()));
        } else if(q.contains("hello")||q.contains("hi")){
            speak("Hello "+mem.getString("name","sir")+", how can I help?");
        } else if(q.contains("who are you")){
            speak("I am Jarvis, your assistant");
        } else {
            speak("I heard: "+q);
        }
    }
}
