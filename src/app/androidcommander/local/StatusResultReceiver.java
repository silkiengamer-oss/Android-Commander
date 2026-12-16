package app.androidcommander.local;
import android.content.*;
import android.os.Bundle;
public class StatusResultReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
 if(!"app.androidcommander.local.STATUS_RESULT".equals(i.getAction()))return;
 Bundle b=i.getBundleExtra("result");if(b==null)return;
 long id=i.getLongExtra("request",0);
 SharedPreferences p=c.getSharedPreferences("telemetry",Context.MODE_PRIVATE);
 long received=System.currentTimeMillis();
 if(!ProbeState.accept(id,p.getLong("requested",0),p.getLong("completed",0),received))return;
 String out=b.getString("stdout","");if(out==null)out="";int exit=b.getInt("exitCode",-1);
 p.edit().putLong("completed",id).putLong("received",received).putString("output",out.length()>2000?out.substring(0,2000):out).putInt("exit",exit).apply();
 SessionNotice.update(c,out,exit,received);
 }
}
