package app.androidcommander.local;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class SessionNotice {
 static final String CHANNEL="ac_connection_status";
 static final int ID=704;
 static boolean enabled(Context c){return c.getSharedPreferences("ui",Context.MODE_PRIVATE).getBoolean("connectionNotice",false);}
 static boolean allowed(Context c){return c.getSystemService(NotificationManager.class).areNotificationsEnabled()&&(Build.VERSION.SDK_INT<33||c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")==PackageManager.PERMISSION_GRANTED);}
 static String tr(Context c,String s){return c.getSharedPreferences("ui",Context.MODE_PRIVATE).getBoolean("en",false)?EnglishStrings.translate(s):s;}
 static void cancel(Context c){c.getSystemService(NotificationManager.class).cancel(ID);}
 static void update(Context c,String out,int exit,long received){
 if(!enabled(c)||!allowed(c)){cancel(c);return;}
 if(exit!=0||System.currentTimeMillis()-received>30000||!out.contains("PREP="))return;
 boolean rdc=false,adb=false;
 for(String line:out.split("\\r?\\n")){if(line.equals("RDC=1"))rdc=true;if(line.equals("ADB=1"))adb=true;}
 if(!rdc){cancel(c);return;}
 NotificationManager manager=c.getSystemService(NotificationManager.class);
 NotificationChannel channel=new NotificationChannel(CHANNEL,tr(c,"Estado de conexión"),NotificationManager.IMPORTANCE_LOW);
 channel.setDescription(tr(c,"Última comprobación local de RDC y ADB"));manager.createNotificationChannel(channel);
 Intent open=new Intent(c,MainActivity.class).setAction("app.androidcommander.local.OPEN_CONTROLS").addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
 PendingIntent intent=PendingIntent.getActivity(c,704,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 String detail=tr(c,adb?"RDC activo · ADB conectado":"RDC activo · ADB no conectado")+" · "+new SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(new Date(received));
 String description=detail+"\n"+tr(c,"Última comprobación local; no confirma el servidor remoto.");
 Notification n=new Notification.Builder(c,CHANNEL)
  .setSmallIcon(c.getResources().getIdentifier("ic_notice","drawable",c.getPackageName()))
  .setContentTitle(tr(c,"Android Commander · estado verificado"))
  .setContentText(detail).setStyle(new Notification.BigTextStyle().bigText(description))
  .setContentIntent(intent).addAction(new Notification.Action.Builder(null,tr(c,"Abrir controles"),intent).build())
  .setWhen(received).setShowWhen(true).setOnlyAlertOnce(true).setTimeoutAfter(90000L)
  .setVisibility(Notification.VISIBILITY_PRIVATE).setCategory(Notification.CATEGORY_STATUS).build();
 manager.notify(ID,n);
 }
}
