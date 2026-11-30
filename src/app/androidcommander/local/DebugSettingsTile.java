package app.androidcommander.local;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
public class DebugSettingsTile extends TileService {
 @Override public void onStartListening(){super.onStartListening(); Tile t=getQsTile(); if(t!=null){t.setState(Tile.STATE_INACTIVE);t.setLabel("Ajustes ADB");t.setSubtitle("Abrir desarrollador");t.updateTile();}}
 @Override public void onClick(){super.onClick(); Intent i=new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);try{if(Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));else startActivityAndCollapse(i);}catch(Exception e){Intent a=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);if(Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,1,a,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));else startActivityAndCollapse(a);}}
}
