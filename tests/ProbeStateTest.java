package app.androidcommander.local;
public class ProbeStateTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  String good="PREP=1\nRDC=0\nADB=1\nADB_TOOL=1\nNODE_TOOL=1\nADB_SERVER=1\nSESSION=0\nTHERMAL=0\n";
  check(ProbeState.complete(good));
  check(ProbeState.flag(good,"RDC")==0);
  check(ProbeState.flag("PREP=10","PREP")==-1);
  check(ProbeState.flag("PREP=1\nPREP=0","PREP")==-1);
  check(ProbeState.flag("xPREP=1","PREP")==-1);
  check(ProbeState.complete("PREP=0\r\nRDC=1\r\nADB=0\r\nADB_TOOL=1\r\nNODE_TOOL=1\r\nADB_SERVER=1\r\nSESSION=2\r\n"));
  check(!ProbeState.complete("PREP=1\nRDC=1"));
  check(!ProbeState.complete(null));
  check(!ProbeState.complete("PREP=1\nRDC=1\nADB=1"));
  check(!ProbeState.complete(good.replace("ADB_SERVER=1","ADB_SERVER=0")));
  check(!ProbeState.complete(good.replace("ADB_TOOL=1","ADB_TOOL=0")));
  check(ProbeState.complete("PREP=0\nRDC=1\nADB=0\nADB_TOOL=0\nNODE_TOOL=1\nADB_SERVER=0\nSESSION=2"));
  check(ProbeState.fresh(good,0,10,10,100,200));
  check(!ProbeState.fresh(good,0,11,10,100,200));
  check(!ProbeState.fresh(good,1,10,10,100,200));
  check(!ProbeState.fresh(good,0,10,10,100,30100));
  check(!ProbeState.fresh(good,0,10,10,100,99));
  check(!ProbeState.fresh(good,0,0,0,100,200));
  check(ProbeState.displayable(good,0,11,10,100,200));
  check(!ProbeState.displayable(good,0,9,10,100,200));
  check(!ProbeState.displayable(good,1,11,10,100,200));
  check(!ProbeState.displayable(good,0,11,10,100,30100));
  check(!ProbeState.displayable(good,0,0,0,100,200));
  check(ProbeState.pending(1000,0,20999));
  check(!ProbeState.pending(1000,0,21000));
  check(!ProbeState.pending(1000,1000,2000));
  check(!ProbeState.pending(1000,0,999));
  check(ProbeState.canRequest(0,0,1000,false));
  check(!ProbeState.canRequest(1000,0,17000,true));
  check(ProbeState.canRequest(1000,0,21000,false));
  check(!ProbeState.canRequest(1000,1000,3999,true));
  check(ProbeState.canRequest(1000,1000,4000,true));
  check(!ProbeState.canRequest(1000,1000,15999,false));
  check(ProbeState.canRequest(1000,1000,16000,false));
  check(ProbeState.canRequest(2000,2000,1000,false));
  check(ProbeState.accept(1000,1000,0,2000));
  check(!ProbeState.accept(1000,1000,1000,2000));
  check(!ProbeState.accept(1000,2000,0,3000));
  check(!ProbeState.accept(1000,1000,0,21000));
  check(!ProbeState.accept(1000,1000,0,999));
  check(ProbeState.session(good)==0);
  check(ProbeState.session("SESSION=3")==3);
  check(ProbeState.session("SESSION=7")==-1);
  check(ProbeState.session("SESSION=1\nSESSION=2")==-1);
  check(!ProbeState.complete(good.replace("SESSION=0","SESSION=2")));
  check(ProbeState.complete(good.replace("SESSION=0","SESSION=3")));
  System.out.println("PROBE_STATE_TESTS_OK");
 }
}
