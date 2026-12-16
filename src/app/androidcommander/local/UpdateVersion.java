package app.androidcommander.local;
final class UpdateVersion {
 private static final java.util.regex.Pattern VERSION=java.util.regex.Pattern.compile("[0-9]{1,6}(?:\\.[0-9]{1,6}){1,3}(?:-beta)?");
 static int[] parse(String v){
  if(v==null||!VERSION.matcher(v).matches())return null;
  boolean beta=v.endsWith("-beta");String[] parts=(beta?v.substring(0,v.length()-5):v).split("\\.");
  int[] result=new int[5];for(int i=0;i<parts.length;i++)result[i]=Integer.parseInt(parts[i]);result[4]=beta?0:1;return result;
 }
 static boolean newer(String candidate,String current){
  int[] a=parse(candidate),b=parse(current);if(a==null||b==null)return false;
  for(int i=0;i<a.length;i++){if(a[i]!=b[i])return a[i]>b[i];}return false;
 }
}
