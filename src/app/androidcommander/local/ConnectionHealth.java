package app.androidcommander.local;
final class ConnectionHealth {
 enum State {NO_TERMUX,NO_PERMISSION,UNKNOWN,NEED_SETUP,NO_ADB,RDC_ONLY,ADB_ONLY,READY}
 static State assess(boolean termux,boolean permission,boolean known,int prep,int rdc,int adb){
  if(!termux)return State.NO_TERMUX;
  if(!permission)return State.NO_PERMISSION;
  if(!known||prep<0||prep>1||rdc<0||rdc>1||adb<0||adb>1)return State.UNKNOWN;
  if(prep==0)return State.NEED_SETUP;
  if(adb==0)return rdc==1?State.RDC_ONLY:State.NO_ADB;
  return rdc==1?State.READY:State.ADB_ONLY;
 }
}
