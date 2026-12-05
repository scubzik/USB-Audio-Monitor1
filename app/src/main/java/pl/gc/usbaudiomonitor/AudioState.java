package pl.gc.usbaudiomonitor;

import android.media.*;
import java.util.*;

final class AudioState {
    static boolean usb(AudioDeviceInfo d) {
        if(d==null) return false;
        int t=d.getType(); return t==AudioDeviceInfo.TYPE_USB_DEVICE || t==AudioDeviceInfo.TYPE_USB_HEADSET || t==AudioDeviceInfo.TYPE_USB_ACCESSORY;
    }
    static boolean builtin(AudioDeviceInfo d) { return d!=null && d.getType()==AudioDeviceInfo.TYPE_BUILTIN_MIC; }
    static String group(AudioDeviceInfo d) { return d==null?"NIEUSTALONE":usb(d)?"USB":builtin(d)?"REDMI":"INNE (typ "+d.getType()+")"; }
    static String desc(AudioDeviceInfo d) { return d==null?"brak informacji":group(d)+" · "+d.getProductName()+" · ID "+d.getId(); }
    static AudioDeviceInfo pick(AudioManager a, boolean external) {
        for(AudioDeviceInfo d:a.getDevices(AudioManager.GET_DEVICES_INPUTS)) if(external?usb(d):builtin(d)) return d;
        return null;
    }
    static final class Snapshot {
        String phone="Niewykryty", external="Niewykryty", summary="Brak aktywnego nagrywania", details="", key="";
        int live=0, phoneLive=0, usbLive=0, unknown=0; boolean error=false, phonePresent=false, usbPresent=false;
    }
    static Snapshot scan(AudioManager a) {
        Snapshot s=new Snapshot(); StringBuilder p=new StringBuilder(),u=new StringBuilder(),b=new StringBuilder();
        try {
            for(AudioDeviceInfo d:a.getDevices(AudioManager.GET_DEVICES_INPUTS)) {
                StringBuilder target=builtin(d)?p:usb(d)?u:null;
                if(target!=null) { if(target.length()>0) target.append('\n'); target.append(desc(d)); }
            }
            s.phonePresent=p.length()>0; s.usbPresent=u.length()>0;
            if(s.phonePresent) s.phone=p.toString(); if(s.usbPresent) s.external=u.toString();
            List<AudioRecordingConfiguration> configs=a.getActiveRecordingConfigurations();
            for(AudioRecordingConfiguration c:configs) {
                AudioDeviceInfo d=null; try { d=c.getAudioDevice(); } catch(RuntimeException ignored) {}
                boolean muted=c.isClientSilenced();
                b.append("Sesja ").append(c.getClientAudioSessionId()).append(" · źródło ").append(c.getClientAudioSource()).append('\n');
                b.append(desc(d)).append(muted?" · WYCISZONA":" · aktywna").append('\n');
                AudioFormat f=c.getFormat(); b.append("Format systemu: ").append(f.getSampleRate()).append(" Hz / ").append(f.getChannelCount()).append(" kan.\n\n");
                if(!muted) { s.live++; if(usb(d)) s.usbLive++; else if(builtin(d)) s.phoneLive++; else s.unknown++; }
            }
            if(s.live==0 && !configs.isEmpty()) s.summary="Tylko wyciszone sesje";
            else if(s.live>0) {
                if(s.unknown>0) s.summary="NIEUSTALONE / niepełne dane";
                else if(s.usbLive==s.live) s.summary="USB — aktywna sesja audio";
                else if(s.phoneLive==s.live) s.summary="REDMI — aktywna sesja audio";
                else s.summary="USB + REDMI — wiele sesji";
            }
            s.details=b.length()==0?"Brak sesji zwróconych przez Androida.":b.toString().trim();
        } catch(RuntimeException e) { s.error=true; s.summary="Brak dostępu do danych Androida"; s.details=e.toString(); }
        s.key=s.phone+"\n"+s.external+"\n"+s.summary+"\n"+s.details;
        return s;
    }
}
