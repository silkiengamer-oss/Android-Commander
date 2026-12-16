package app.androidcommander.local;
public class UpdateVersionTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  check(UpdateVersion.newer("0.9.1-beta","0.9.0-beta"));
  check(!UpdateVersion.newer("0.8-beta","0.8.0-beta"));
  check(!UpdateVersion.newer("0.8-beta","0.9.0-beta"));
  check(UpdateVersion.newer("0.9.0","0.9.0-beta"));
  check(!UpdateVersion.newer("0.9-beta","0.9.0"));
  check(UpdateVersion.newer("0.10-beta","0.9.9-beta"));
  check(!UpdateVersion.newer("9999999999.1-beta","0.9-beta"));
  check(!UpdateVersion.newer("bad","0.9-beta"));
  check(!UpdateVersion.newer("0.9.1-beta",null));
  System.out.println("UPDATE_VERSION_TESTS_OK");
 }
}
