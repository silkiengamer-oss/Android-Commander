package app.androidcommander.local;
final class ProbeState {
 static int flag(String out,String key){
  if(out==null)return -1;
  int result=-1;String prefix=key+"=";
  for(String line:out.split("\\r?\\n")){
   if(!line.startsWith(prefix))continue;
   if(result!=-1)return -1;
   if(line.equals(prefix+"0"))result=0;else if(line.equals(prefix+"1"))result=1;else return -1;
  }
  return result;
 }
 static int session(String out){
  if(out==null)return -1;int value=-1;
  for(String line:out.split("\\r?\\n")){
   if(!line.startsWith("SESSION="))continue;
   if(value!=-1||!line.matches("SESSION=[0-6]"))return -1;
   value=line.charAt(8)-'0';
  }
  return value;
 }
 static boolean sessionConsistent(int state,int rdc){
  return state>=0&&state<=6&&(rdc==0||rdc==1)&&(state==3||(rdc==1)==(state==2||state==6));
 }
 static boolean complete(String out){int adb=flag(out,"ADB"),tool=flag(out,"ADB_TOOL"),server=flag(out,"ADB_SERVER"),node=flag(out,"NODE_TOOL");
  return flag(out,"PREP")>=0&&sessionConsistent(session(out),flag(out,"RDC"))&&adb>=0&&tool>=0&&server>=0&&node>=0&&adb<=server&&server<=tool;}
 static boolean recent(long received,long now){return received>0&&received<=now&&now-received<30000;}
 static boolean fresh(String out,int exit,long requested,long completed,long received,long now){
  return exit==0&&requested>0&&requested==completed&&recent(received,now)&&complete(out);
 }
 // A previous accepted result remains displayable during a refresh, for at most 30 seconds.
 static boolean displayable(String out,int exit,long requested,long completed,long received,long now){
  return exit==0&&completed>0&&requested>=completed&&recent(received,now)&&complete(out);
 }
 static boolean pending(long requested,long completed,long now){return requested>completed&&requested>0&&requested<=now&&now-requested<20000;}
 static boolean canRequest(long requested,long completed,long now,boolean manual){
  if(pending(requested,completed,now))return false;
  return requested<=0||requested>now||now-requested>=(manual?3000:15000);
 }
 static boolean accept(long id,long requested,long completed,long now){return id>0&&id==requested&&pending(requested,completed,now);}
}
