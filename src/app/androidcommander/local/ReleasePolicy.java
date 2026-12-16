package app.androidcommander.local;

import java.net.URI;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;
import java.io.*;
import java.security.MessageDigest;

/** Pure rules used before showing an update and before accepting downloaded bytes. */
final class ReleasePolicy {
 static final long LIMIT=30L*1024*1024;
 private static final Pattern REPO=Pattern.compile("[A-Za-z0-9][A-Za-z0-9-]{0,38}/[A-Za-z0-9_.-]{1,100}");
 private static final Pattern APK=Pattern.compile("Android-Commander-([0-9]{1,6}(?:\\.[0-9]{1,6}){1,3}(?:-beta)?)\\.apk");
 private static final Pattern TAG=Pattern.compile("[A-Za-z0-9._/-]{1,120}");
 static boolean repoValid(String s){return s!=null&&REPO.matcher(s).matches()&&!s.endsWith("/.")&&!s.endsWith("/..");}
 static String version(String name){
  if(name==null)return null;
  java.util.regex.Matcher m=APK.matcher(name);return m.matches()?m.group(1):null;
 }
 static final class Asset {
  final String tag,url,name,digest,state,version;
  final long size;
  final boolean draft,prerelease;
  Asset(String tag,String url,String name,long size,String digest,String state,boolean draft,boolean prerelease){
   this.tag=tag;this.url=url;this.name=name;this.size=size;this.digest=digest==null||digest.equals("null")?"":digest;
   this.state=state;this.draft=draft;this.prerelease=prerelease;this.version=version(name);
  }
 }
 static boolean safeHttps(String raw,boolean metadata){
  try{
   URI u=new URI(raw);String host=u.getHost();
   if(!"https".equalsIgnoreCase(u.getScheme())||host==null||u.getUserInfo()!=null||u.getFragment()!=null||(u.getPort()!=-1&&u.getPort()!=443))return false;
   host=host.toLowerCase(Locale.ROOT);
   return metadata?host.equals("api.github.com"):host.equals("github.com")||host.equals("release-assets.githubusercontent.com")||host.equals("objects.githubusercontent.com");
  }catch(Exception e){return false;}
 }
 static boolean assetUrl(String repo,Asset a){
  if(!repoValid(repo)||a==null||a.tag==null||!TAG.matcher(a.tag).matches()||!safeHttps(a.url,false))return false;
  for(String segment:a.tag.split("/",-1))if(segment.isEmpty()||segment.equals(".")||segment.equals(".."))return false;
  try{
   URI u=new URI(a.url);
   if(!"github.com".equalsIgnoreCase(u.getHost())||u.getQuery()!=null)return false;
   String prefix="/"+repo+"/releases/download/",path=u.getPath();
   return path!=null&&path.length()>=prefix.length()&&path.regionMatches(true,0,prefix,0,prefix.length())&&path.substring(prefix.length()).equals(a.tag+"/"+a.name);
  }catch(Exception e){return false;}
 }
 static boolean eligible(String repo,String current,Asset a){
  if(a==null||a.draft||!"uploaded".equals(a.state)||a.version==null||a.size<=0||a.size>LIMIT||!digestValid(a.digest)||!assetUrl(repo,a)||!UpdateVersion.newer(a.version,current))return false;
  // Stable installs stay on stable releases; beta installs can advance to either channel.
  return current.endsWith("-beta")||(!a.prerelease&&!a.version.endsWith("-beta"));
 }
 static Asset newest(String repo,String current,Iterable<Asset> candidates){
  Asset best=null;String v=current;
  for(Asset a:candidates)if(eligible(repo,current,a)&&UpdateVersion.newer(a.version,v)){best=a;v=a.version;}
  return best;
 }
 static boolean digestValid(String digest){return digest!=null&&(digest.isEmpty()||digest.matches("sha256:[0-9a-fA-F]{64}"));}
 static String sha256(InputStream in)throws Exception{
  MessageDigest md=MessageDigest.getInstance("SHA-256");byte[] b=new byte[16384];int n;long size=0;
  while((n=in.read(b))!=-1){size+=n;if(size>LIMIT)throw new IOException("File too large");md.update(b,0,n);}
  StringBuilder hex=new StringBuilder();for(byte x:md.digest())hex.append(String.format(Locale.ROOT,"%02x",x&255));
  return "sha256:"+hex;
 }
 static boolean digestMatches(InputStream in,String expected)throws Exception{
  if(!digestValid(expected))return false;if(expected.isEmpty())return true;
  return expected.equalsIgnoreCase(sha256(in));
 }
 static boolean actualVersionMatches(String advertised,String actual,String current,long candidateCode,long installedCode){
  int[] a=UpdateVersion.parse(advertised),b=UpdateVersion.parse(actual);
  return a!=null&&b!=null&&Arrays.equals(a,b)&&UpdateVersion.newer(actual,current)&&candidateCode>installedCode;
 }
}
