package app.androidcommander.local;
public class AutoUpdatePolicyTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  long now=2*AutoUpdatePolicy.DAY;
  check(AutoUpdatePolicy.due(0,0,now));
  check(!AutoUpdatePolicy.due(now,0,now));
  check(!AutoUpdatePolicy.due(now-AutoUpdatePolicy.HOUR+1,0,now));
  check(AutoUpdatePolicy.due(now-AutoUpdatePolicy.HOUR,0,now));
  check(!AutoUpdatePolicy.due(0,now,now));
  check(!AutoUpdatePolicy.due(0,now-AutoUpdatePolicy.DAY+1,now));
  check(AutoUpdatePolicy.due(0,now-AutoUpdatePolicy.DAY,now));
  check(!AutoUpdatePolicy.due(now,now-AutoUpdatePolicy.DAY,now));
  check(AutoUpdatePolicy.due(now+1000,now+1000,now));
  System.out.println("AUTO_UPDATE_POLICY_TESTS_OK");
 }
}
