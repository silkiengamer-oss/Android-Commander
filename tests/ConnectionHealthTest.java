package app.androidcommander.local;
public class ConnectionHealthTest {
 static void check(ConnectionHealth.State actual,ConnectionHealth.State expected){if(actual!=expected)throw new AssertionError(actual+" != "+expected);}
 public static void main(String[] args){
  check(ConnectionHealth.assess(false,false,false,-1,-1,-1,-1,-1,-1,-1),ConnectionHealth.State.NO_TERMUX);
  check(ConnectionHealth.assess(false,true,true,1,1,1,1,1,1,2),ConnectionHealth.State.NO_TERMUX);
  check(ConnectionHealth.assess(true,false,true,1,1,1,1,1,1,2),ConnectionHealth.State.NO_PERMISSION);
  check(ConnectionHealth.assess(true,true,false,1,1,1,1,1,1,2),ConnectionHealth.State.UNKNOWN);
  check(ConnectionHealth.assess(true,true,true,1,-1,1,1,1,1,-1),ConnectionHealth.State.UNKNOWN);
  check(ConnectionHealth.assess(true,true,true,1,1,2,1,1,1,2),ConnectionHealth.State.UNKNOWN);
  check(ConnectionHealth.assess(true,true,true,0,1,1,0,1,0,2),ConnectionHealth.State.UNKNOWN);
  check(ConnectionHealth.assess(true,true,true,0,1,0,0,1,0,2),ConnectionHealth.State.ADB_MISSING);
  check(ConnectionHealth.assess(true,true,true,0,0,0,1,0,1,0),ConnectionHealth.State.NODE_MISSING);
  check(ConnectionHealth.assess(true,true,true,1,0,0,1,1,0,0),ConnectionHealth.State.ADB_SERVER_ERROR);
  check(ConnectionHealth.assess(true,true,true,0,1,1,1,1,1,2),ConnectionHealth.State.NEED_SETUP);
  check(ConnectionHealth.assess(true,true,true,1,0,0,1,1,1,0),ConnectionHealth.State.NO_ADB);
  check(ConnectionHealth.assess(true,true,true,1,1,0,1,1,1,2),ConnectionHealth.State.RDC_ONLY);
  check(ConnectionHealth.assess(true,true,true,1,0,1,1,1,1,0),ConnectionHealth.State.ADB_ONLY);
  check(ConnectionHealth.assess(true,true,true,1,1,1,1,1,1,2),ConnectionHealth.State.READY);
  check(ConnectionHealth.assess(true,true,true,0,0,0,0,1,0,1),ConnectionHealth.State.STARTING);
  check(ConnectionHealth.assess(true,true,true,1,1,1,1,1,1,3),ConnectionHealth.State.STOPPING);
  check(ConnectionHealth.assess(true,true,true,1,0,1,1,1,1,4),ConnectionHealth.State.SESSION_FAILED);
  check(ConnectionHealth.assess(true,true,true,1,1,1,1,1,1,1),ConnectionHealth.State.UNKNOWN);
  check(ConnectionHealth.assess(true,true,true,1,1,1,1,1,1,6),ConnectionHealth.State.READY);
  java.util.EnumSet<ConnectionHealth.State> refresh=java.util.EnumSet.of(ConnectionHealth.State.UNKNOWN,ConnectionHealth.State.STOPPING,ConnectionHealth.State.READY);
  for(ConnectionHealth.State state:ConnectionHealth.State.values())if(ConnectionHealth.diagnosticsPrimaryRefresh(state)!=refresh.contains(state))throw new AssertionError("Diagnostics refresh action: "+state);
  System.out.println("CONNECTION_HEALTH_TESTS_OK");
 }
}
