package app.androidcommander.local;
public class ProbeStateTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  String good="PREP=1\nRDC=0\nADB=1\nTHERMAL=0\n";
  check(ProbeState.complete(good));
  check(ProbeState.flag(good,"RDC")==0);
  check(ProbeState.flag("PREP=10","PREP")==-1);
  check(ProbeState.flag("PREP=1\nPREP=0","PREP")==-1);
  check(ProbeState.flag("xPREP=1","PREP")==-1);
  check(ProbeState.complete("PREP=0\r\nRDC=1\r\nADB=0\r\n"));
  check(!ProbeState.complete("PREP=1\nRDC=1"));
  check(!ProbeState.complete(null));
  check(ProbeState.fresh(good,0,10,10,100,200));
  check(!ProbeState.fresh(good,0,11,10,100,200));
  check(!ProbeState.fresh(good,1,10,10,100,200));
  check(!ProbeState.fresh(good,0,10,10,100,30100));
  check(!ProbeState.fresh(good,0,10,10,100,99));
  check(!ProbeState.fresh(good,0,0,0,100,200));
  System.out.println("PROBE_STATE_TESTS_OK");
 }
}
