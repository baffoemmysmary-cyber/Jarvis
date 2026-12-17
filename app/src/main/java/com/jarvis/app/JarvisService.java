package com.jarvis.app;
import android.app.*;
import android.content.Intent;
import android.os.*;
public class JarvisService extends Service {
    public IBinder onBind(Intent i){ return null; }
    public int onStartCommand(Intent i,int f,int s){
        String ch="jarvis";
        if(Build.VERSION.SDK_INT>=26){
            NotificationManager nm=getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel(ch,"Jarvis",NotificationManager.IMPORTANCE_LOW));
        }
        Notification n=new Notification.Builder(this,ch)
            .setContentTitle("Jarvis is listening")
            .setContentText("Say Hey Jarvis")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build();
        startForeground(1,n);
        return START_STICKY;
    }
        }
