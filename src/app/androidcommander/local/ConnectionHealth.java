package app.androidcommander.local;
final class ConnectionHealth {
 enum State {NO_TERMUX,NO_PERMISSION,UNKNOWN,ADB_MISSING,NODE_MISSING,ADB_SERVER_ERROR,NEED_SETUP,NO_ADB,RDC_ONLY,ADB_ONLY,STARTING,STOPPING,SESSION_FAILED,READY}
 // The auxiliary refresh is needed only when the primary diagnostics action does something else.
 static boolean diagnosticsPrimaryRefresh(State state){return state==State.UNKNOWN||state==State.STOPPING||state==State.READY;}
 private static boolean binary(int value){return value==0||value==1;}
 static State assess(boolean termux,boolean permission,boolean known,int prep,int rdc,int adb,int adbTool,int nodeTool,int server,int session){
  if(!termux)return State.NO_TERMUX;
  if(!permission)return State.NO_PERMISSION;
  if(!known||!binary(prep)||!binary(rdc)||!binary(adb)||!binary(adbTool)||!binary(nodeTool)||!binary(server)||server>adbTool||adb>server||!ProbeState.sessionConsistent(session,rdc))return State.UNKNOWN;
  if(session==1)return State.STARTING;
  if(session==3)return State.STOPPING;
  if(adbTool==0)return State.ADB_MISSING;
  if(nodeTool==0)return State.NODE_MISSING;
  if(server==0)return State.ADB_SERVER_ERROR;
  if(prep==0)return State.NEED_SETUP;
  if(adb==0)return rdc==1?State.RDC_ONLY:State.NO_ADB;
  return rdc==1?State.READY:session==4?State.SESSION_FAILED:State.ADB_ONLY;
 }
}
