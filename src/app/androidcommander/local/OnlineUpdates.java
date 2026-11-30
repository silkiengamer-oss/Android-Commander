package app.androidcommander.local;
import android.content.*;
import android.content.pm.*;
import java.io.*;
import java.net.*;
import org.json.*;
import java.util.regex.Pattern;

final class OnlineUpdates {
 static final String DEFAULT_REPO="silkiengamer-oss/Android-Commander";
 static final Pattern REPO=Pattern.compile("[A-Za-z0-9][A-Za-z0-9-]{0,38}/[A-Za-z0-9_.-]{1,100}");
 static final Pattern APK=Pattern.compile("Android-Commander-[0-9]+(?:\\.[0-9]+){1,3}(?:-beta)?\\.apk");
 static final long LIMIT=30L*1024*1024;
 static boolean repoValid(String s){return s!=null&&REPO.matcher(s).matches()&&!s.endsWith("/.")&&!s.endsWith("/..");}
 static final class Release {final String tag,url,name,digest;final long size;Release(String t,String u,String n,long s,String d){tag=t;url=u;name=n;size=s;digest=d;}}
 static HttpURLConnection connect(String url,boolean metadata)throws IOException{
 for(int i=0;i<6;i++){
 URL u=new URL(url);String host=u.getHost().toLowerCase(java.util.Locale.ROOT);
 if(!"https".equals(u.getProtocol())||u.getUserInfo()!=null||u.getPort()!=-1&&u.getPort()!=443||!(metadata?host.equals("api.github.com"):host.equals("github.com")||host.equals("release-assets.githubusercontent.com")||host.equals("objects.githubusercontent.com")))throw new IOException("Unexpected download host");
 HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(20000);c.setRequestProperty("User-Agent","AndroidCommander/0.9");if(metadata)c.setRequestProperty("Accept","application/vnd.github+json");
 int code=c.getResponseCode();if(code>=300&&code<400){String loc=c.getHeaderField("Location");c.disconnect();if(loc==null)throw new IOException("Redirect missing");url=new URL(u,loc).toString();continue;}
 if(code!=200){c.disconnect();throw new IOException("HTTP "+code);}return c;
 }throw new IOException("Too many redirects");
 }
 static long copy(InputStream in,OutputStream out,long limit)throws IOException{byte[] b=new byte[16384];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>limit)throw new IOException("File too large");out.write(b,0,n);}return total;}
 static Release find(String repo,String current)throws Exception{
 if(!repoValid(repo))throw new IOException("Invalid repository");
 HttpURLConnection c=connect("https://api.github.com/repos/"+repo+"/releases?per_page=10",true);
 ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){copy(in,out,2*1024*1024);}finally{c.disconnect();}
 JSONArray releases=new JSONArray(out.toString("UTF-8"));
 Release best=null;String bestVersion=current;
 for(int j=0;j<releases.length();j++){JSONObject r=releases.getJSONObject(j);if(r.optBoolean("draft"))continue;JSONArray assets=r.optJSONArray("assets");if(assets==null)continue;
 for(int i=0;i<assets.length();i++){JSONObject a=assets.getJSONObject(i);String n=a.optString("name"),u=a.optString("browser_download_url");long size=a.optLong("size",0);
 if(APK.matcher(n).matches()&&size>0&&size<=LIMIT&&u.startsWith("https://github.com/"+repo+"/releases/download/")){String version=n.substring("Android-Commander-".length(),n.length()-4);if(UpdateVersion.newer(version,bestVersion)){best=new Release(r.optString("tag_name"),u,n,size,a.optString("digest",""));bestVersion=version;}}
 }}
 return best;
 }
 static File download(Context c,Release r)throws Exception{
 File tmp=File.createTempFile("ac-download-",".apk",c.getCacheDir());boolean ok=false;
 try{HttpURLConnection h=connect(r.url,false);long size;try(InputStream in=h.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){size=copy(in,out,LIMIT);}finally{h.disconnect();}
 if(size!=r.size)throw new IOException("Size mismatch");
 if(!r.digest.isEmpty()&&!r.digest.equals("null")){if(!r.digest.matches("sha256:[0-9a-fA-F]{64}"))throw new SecurityException("Invalid asset digest");java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(tmp)){byte[] b=new byte[16384];int n;while((n=in.read(b))!=-1)md.update(b,0,n);}StringBuilder hex=new StringBuilder();for(byte b:md.digest())hex.append(String.format(java.util.Locale.ROOT,"%02x",b&255));if(!r.digest.equalsIgnoreCase("sha256:"+hex))throw new SecurityException("Asset digest mismatch");}
 ok=true;return tmp;}finally{if(!ok)tmp.delete();}
 }
 static PackageInfo verify(Context c,File f)throws Exception{
 PackageManager pm=c.getPackageManager();PackageInfo candidate=pm.getPackageArchiveInfo(f.getPath(),PackageManager.GET_SIGNING_CERTIFICATES),current=pm.getPackageInfo(c.getPackageName(),PackageManager.GET_SIGNING_CERTIFICATES);
 if(candidate==null||!c.getPackageName().equals(candidate.packageName)||candidate.signingInfo==null||current.signingInfo==null)throw new SecurityException("Package or signature mismatch");
 Signature[] a=candidate.signingInfo.getApkContentsSigners(),b=current.signingInfo.getApkContentsSigners();
 if(a==null||b==null||a.length==0||!new java.util.HashSet<>(java.util.Arrays.asList(a)).equals(new java.util.HashSet<>(java.util.Arrays.asList(b))))throw new SecurityException("Package or signature mismatch");
 return candidate;
 }
}
