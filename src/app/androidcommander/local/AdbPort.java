package app.androidcommander.local;
final class AdbPort {
 static boolean looksLikeCode(String text){return text!=null&&text.trim().matches("[0-9]{6}");}
 static int parse(String text){
  if(text==null)return -1;
  String s=text.trim();
  if(s.matches("[0-9]{1,3}(?:\\.[0-9]{1,3}){3}:[0-9]{1,5}")){
   int colon=s.indexOf(':');String[] address=s.substring(0,colon).split("\\.");
   for(String octet:address)if(Integer.parseInt(octet)>255)return -1;
   s=s.substring(colon+1);
  }
  if(!s.matches("[0-9]{1,5}"))return -1;
  int p=Integer.parseInt(s);return p>=1&&p<=65535?p:-1;
 }
}
