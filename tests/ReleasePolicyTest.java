package app.androidcommander.local;
import java.util.Arrays;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
public class ReleasePolicyTest {
 static final String REPO="silkiengamer-oss/Android-Commander";
 static final String DIGEST="sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
 static void check(boolean value){if(!value)throw new AssertionError();}
 static ReleasePolicy.Asset make(String version,boolean draft,boolean pre,String state,long size,String digest){
  String name="Android-Commander-"+version+".apk",tag="v"+version;
  return new ReleasePolicy.Asset(tag,"https://github.com/"+REPO+"/releases/download/"+tag+"/"+name,name,size,digest,state,draft,pre);
 }
 static ReleasePolicy.Asset withUrl(ReleasePolicy.Asset a,String url){return new ReleasePolicy.Asset(a.tag,url,a.name,a.size,a.digest,a.state,a.draft,a.prerelease);}
 static ByteArrayInputStream bytes(String s){return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8));}
 public static void main(String[] args)throws Exception{
  String beta="0.9.8-beta",stable="1.0.0";
  ReleasePolicy.Asset n=make("0.9.9-beta",false,true,"uploaded",1000,DIGEST);
  ReleasePolicy.Asset s=make("1.0.0",false,false,"uploaded",1000,"");
  ReleasePolicy.Asset old=make("0.9.7-beta",false,true,"uploaded",1000,"");
  ReleasePolicy.Asset future=make("9.0.0-beta",true,true,"uploaded",1000,"");
  check(ReleasePolicy.eligible(REPO,beta,n));
  check(!ReleasePolicy.eligible(REPO,beta,old));
  check(!ReleasePolicy.eligible(REPO,beta,future));
  check(ReleasePolicy.newest(REPO,beta,Arrays.asList(future,n,old,s))==s);
  check(!ReleasePolicy.eligible(REPO,stable,make("1.1.0-beta",false,true,"uploaded",1000,"")));
  check(!ReleasePolicy.eligible(REPO,stable,make("1.1.0-beta",false,false,"uploaded",1000,"")));
  check(!ReleasePolicy.eligible(REPO,stable,make("1.1.0",false,true,"uploaded",1000,"")));
  check(ReleasePolicy.eligible(REPO,stable,make("1.1.0",false,false,"uploaded",1000,"")));
  check(!ReleasePolicy.eligible(REPO,beta,make("1.1.0",false,false,"new",1000,"")));
  check(!ReleasePolicy.eligible(REPO,beta,make("1.1.0",false,false,"uploaded",0,"")));
  check(!ReleasePolicy.eligible(REPO,beta,make("1.1.0",false,false,"uploaded",ReleasePolicy.LIMIT+1,"")));
  check(!ReleasePolicy.eligible(REPO,beta,make("1.1.0",false,false,"uploaded",1000,"sha256:not-a-hash")));
  check(!ReleasePolicy.eligible(REPO,beta,withUrl(n,n.url.replace("github.com","github.com.example.org"))));
  check(!ReleasePolicy.eligible(REPO,beta,withUrl(n,n.url.replace("https:","http:"))));
  check(!ReleasePolicy.eligible(REPO,beta,withUrl(n,n.url.replace(REPO,"somebody/other-repo"))));
  check(!ReleasePolicy.eligible(REPO,beta,withUrl(n,n.url.replace(n.tag,"different-tag"))));
  check(!ReleasePolicy.eligible(REPO,beta,withUrl(n,n.url.replace(n.name,"different.apk"))));
  check(!ReleasePolicy.eligible(REPO,beta,withUrl(n,n.url+"?x=1")));
  check(!ReleasePolicy.eligible(REPO,beta,withUrl(n,n.url+"#fragment")));
  check(!ReleasePolicy.eligible(REPO,beta,withUrl(n,n.url.replace("github.com","user@github.com"))));
  check(!ReleasePolicy.eligible(REPO,beta,withUrl(n,n.url.replace("github.com","github.com:444"))));
  String lowerUrl=n.url.replace(REPO,REPO.toLowerCase(java.util.Locale.ROOT));
  check(ReleasePolicy.eligible(REPO,beta,withUrl(n,lowerUrl)));
  check(ReleasePolicy.version("Android-Commander-0.9.9-beta-UNSIGNED.apk")==null);
  check(ReleasePolicy.safeHttps("https://release-assets.githubusercontent.com/path?token=test",false));
  check(ReleasePolicy.safeHttps("https://api.github.com/repos/a/b/releases",true));
  check(!ReleasePolicy.safeHttps("https://api.github.com/repos/a/b/releases",false));
  check(!ReleasePolicy.safeHttps("https://release-assets.githubusercontent.com/path",true));
  check(!ReleasePolicy.safeHttps("https://objects.githubusercontent.com.evil.example/a",false));
  check(ReleasePolicy.digestMatches(bytes("abc"),DIGEST));
  check(!ReleasePolicy.digestMatches(bytes("abcd"),DIGEST));
  check(ReleasePolicy.digestMatches(bytes("abc"),""));
  check(!ReleasePolicy.digestMatches(bytes("abc"),"bad"));
  check(ReleasePolicy.actualVersionMatches("0.9.9-beta","0.9.9-beta",beta,19,18));
  check(ReleasePolicy.actualVersionMatches("0.10","0.10.0",beta,20,18));
  check(!ReleasePolicy.actualVersionMatches("0.9.9-beta","0.9.9",beta,19,18));
  check(!ReleasePolicy.actualVersionMatches("0.9.9-beta","0.9.9-beta",beta,18,18));
  check(!ReleasePolicy.actualVersionMatches("0.9.9-beta","0.9.8-beta",beta,19,18));
  check(!ReleasePolicy.actualVersionMatches("0.9.7-beta","0.9.7-beta",beta,19,18));
  System.out.println("RELEASE_POLICY_TESTS_OK");
 }
}
