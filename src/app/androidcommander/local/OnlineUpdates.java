package app.androidcommander.local;
import android.content.*;
import android.content.pm.*;
import java.io.*;
import java.net.*;
import org.json.*;

final class OnlineUpdates {
 static final String DEFAULT_REPO="silkiengamer-oss/Android-Commander";
 static final long LIMIT=ReleasePolicy.LIMIT;
 static boolean repoValid(String s){return ReleasePolicy.repoValid(s);}
 static HttpURLConnection connect(String url,boolean metadata)throws IOException{
 for(int i=0;i<6;i++){
 if(!ReleasePolicy.safeHttps(url,metadata))throw new IOException("Unexpected download host");
 URL u=new URL(url);
 HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(20000);c.setRequestProperty("User-Agent","AndroidCommander/0.9");if(metadata)c.setRequestProperty("Accept","application/vnd.github+json");
 int code=c.getResponseCode();if(code>=300&&code<400){String loc=c.getHeaderField("Location");c.disconnect();if(loc==null)throw new IOException("Redirect missing");url=new URL(u,loc).toString();continue;}
 if(code!=200){c.disconnect();throw new IOException("HTTP "+code);}return c;
 }throw new IOException("Too many redirects");
 }
 static long copy(InputStream in,OutputStream out,long limit)throws IOException{byte[] b=new byte[16384];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>limit)throw new IOException("File too large");out.write(b,0,n);}return total;}
 static ReleasePolicy.Asset find(String repo,String current)throws Exception{
 if(!repoValid(repo))throw new IOException("Invalid repository");
 HttpURLConnection c=connect("https://api.github.com/repos/"+repo+"/releases?per_page=10",true);
 ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){copy(in,out,2*1024*1024);}finally{c.disconnect();}
 JSONArray releases=new JSONArray(out.toString("UTF-8"));
 java.util.ArrayList<ReleasePolicy.Asset> candidates=new java.util.ArrayList<>();
 for(int j=0;j<releases.length();j++){JSONObject r=releases.optJSONObject(j);if(r==null||r.optBoolean("draft"))continue;JSONArray assets=r.optJSONArray("assets");if(assets==null)continue;
 for(int i=0;i<assets.length();i++){JSONObject a=assets.optJSONObject(i);if(a==null)continue;
 candidates.add(new ReleasePolicy.Asset(r.optString("tag_name"),a.optString("browser_download_url"),a.optString("name"),a.optLong("size",0),a.optString("digest",""),a.optString("state"),false,r.optBoolean("prerelease")));
 }}
 return ReleasePolicy.newest(repo,current,candidates);
 }
 static File download(Context c,ReleasePolicy.Asset r)throws Exception{
 File tmp=File.createTempFile("ac-download-",".apk",c.getCacheDir());boolean ok=false;
 try{HttpURLConnection h=connect(r.url,false);long size;try(InputStream in=h.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){size=copy(in,out,LIMIT);}finally{h.disconnect();}
 if(size!=r.size)throw new IOException("Size mismatch");
 try(InputStream in=new FileInputStream(tmp)){if(!ReleasePolicy.digestMatches(in,r.digest))throw new SecurityException("Asset digest mismatch");}
 ok=true;return tmp;}finally{if(!ok)tmp.delete();}
 }
 static PackageInfo verify(Context c,File f)throws Exception{
 PackageManager pm=c.getPackageManager();PackageInfo candidate=pm.getPackageArchiveInfo(f.getPath(),PackageManager.GET_SIGNING_CERTIFICATES),current=pm.getPackageInfo(c.getPackageName(),PackageManager.GET_SIGNING_CERTIFICATES);
 if(candidate==null||!c.getPackageName().equals(candidate.packageName)||candidate.signingInfo==null||current.signingInfo==null)throw new SecurityException("Package or signature mismatch");
 Signature[] a=candidate.signingInfo.getApkContentsSigners(),b=current.signingInfo.getApkContentsSigners();
 if(a==null||b==null||a.length==0||!new java.util.HashSet<>(java.util.Arrays.asList(a)).equals(new java.util.HashSet<>(java.util.Arrays.asList(b))))throw new SecurityException("Package or signature mismatch");
 if(candidate.applicationInfo==null||candidate.applicationInfo.minSdkVersion>android.os.Build.VERSION.SDK_INT)throw new SecurityException("Incompatible Android version");
 return candidate;
 }
}
