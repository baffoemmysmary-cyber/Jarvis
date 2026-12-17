package com.jarvis.app;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.speech.tts.TextToSpeech;
import android.telephony.TelephonyManager;
import java.util.Locale;
public class CallReceiver extends BroadcastReceiver {
    static TextToSpeech tts;
    public void onReceive(Context c, Intent i){
        String state=i.getStringExtra(TelephonyManager.EXTRA_STATE);
        if(!TelephonyManager.EXTRA_STATE_RINGING.equals(state)) return;
        String num=i.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
        if(num==null) num="unknown number";
        String name=num;
        try{
            Uri uri=Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI,Uri.encode(num));
            Cursor cur=c.getContentResolver().query(uri,new String[]{ContactsContract.PhoneLookup.DISPLAY_NAME},null,null,null);
            if(cur!=null&&cur.moveToFirst()) name=cur.getString(0);
            if(cur!=null) cur.close();
        }catch(Exception e){}
        final String msg="Incoming call from "+name;
        tts=new TextToSpeech(c,s->{ if(s==TextToSpeech.SUCCESS){tts.setLanguage(Locale.US);tts.speak(msg,TextToSpeech.QUEUE_FLUSH,null,"call");} });
    }
           }
