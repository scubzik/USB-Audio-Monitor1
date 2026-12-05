package pl.gc.usbaudiomonitor;

import android.app.*;
import android.content.*;
import android.media.AudioManager;
import android.os.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MonitorService extends Service {
    static volatile boolean running=false;
    static final String STOP="pl.gc.usbaudiomonitor.STOP";
    private final Handler h=new Handler(Looper.getMainLooper());
    private NotificationManager nm; private AudioManager audio; private String last="";
    private final Runnable tick=new Runnable(){ public void run(){
        if(!running) return;
        AudioState.Snapshot s=AudioState.scan(audio);
        if(!s.key.equals(last)) {
            last=s.key; String stamp=new SimpleDateFormat("HH:mm:ss",Locale.ROOT).format(new Date());
            String line=stamp+" | "+s.summary+" | USB "+s.usbPresent+" | Redmi "+s.phonePresent+"\n"+s.details+"\n\n";
            android.content.SharedPreferences pref=getSharedPreferences("monitor",MODE_PRIVATE);
            String old=pref.getString("history",""); String all=line+old; if(all.length()>50000) all=all.substring(0,50000);
            pref.edit().putString("history",all).apply();
        }
        nm.notify(21, notification(s.summary,"Redmi: "+(s.phonePresent?"TAK":"NIE")+" | USB: "+(s.usbPresent?"TAK":"NIE")+" | Sesje: "+s.live));
        h.postDelayed(this,1000);
    }};
    private Notification notification(String title,String body){
        PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,MonitorService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this,"usbmonitor").setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle(title).setContentText(body).setStyle(new Notification.BigTextStyle().bigText(body+"\nSesje anonimowe — nie identyfikuje YouTube.")).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"Zatrzymaj",stop).build()).build();
    }
    @Override public void onCreate(){ super.onCreate(); audio=(AudioManager)getSystemService(AUDIO_SERVICE); nm=getSystemService(NotificationManager.class); nm.createNotificationChannel(new NotificationChannel("usbmonitor","Monitor wejść audio",NotificationManager.IMPORTANCE_LOW)); }
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(intent!=null && STOP.equals(intent.getAction())){ stopSelf(); return START_NOT_STICKY; }
        running=true; last=""; startForeground(21,notification("USB Audio Monitor","Odczyt sesji…")); h.removeCallbacks(tick); h.post(tick); return START_NOT_STICKY;
    }
    @Override public void onDestroy(){ running=false; h.removeCallbacks(tick); stopForeground(STOP_FOREGROUND_REMOVE); super.onDestroy(); }
    @Override public IBinder onBind(Intent intent){ return null; }
}
