package app.androidcommander.local;

import java.net.URI;

/** Private receipt for a verified APK saved to MediaStore, not proof it still exists. */
final class SavedUpdate {
 final String uri,name,displayName,version,digest;
 final long size,versionCode,savedAt;
 SavedUpdate(String uri,String name,String displayName,String version,String digest,long size,long versionCode,long savedAt){
  this.uri=uri;this.name=name;this.displayName=displayName;this.version=version;this.digest=digest;this.size=size;this.versionCode=versionCode;this.savedAt=savedAt;
 }
 static boolean safeUri(String raw){
  try{URI u=new URI(raw);return "content".equals(u.getScheme())&&"media".equals(u.getAuthority())&&u.getQuery()==null&&u.getFragment()==null&&u.getPath()!=null&&u.getPath().matches("/[A-Za-z0-9_-]+/downloads/[0-9]+");}
  catch(Exception e){return false;}
 }
 static boolean safeName(String s){
  return s!=null&&s.length()<=180&&s.endsWith(".apk")&&!s.matches("(?s).*[\\\\/\\p{Cntrl}].*");
 }
 boolean validFor(String current,long installedCode){
  return safeUri(uri)&&safeName(displayName)&&size>0&&size<=ReleasePolicy.LIMIT&&savedAt>0&&digest!=null&&!digest.isEmpty()&&ReleasePolicy.digestValid(digest)&&ReleasePolicy.actualVersionMatches(ReleasePolicy.version(name),version,current,versionCode,installedCode);
 }
}
