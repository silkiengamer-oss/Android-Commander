package app.androidcommander.local;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class SavedUpdateTest {
 static String hash="sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
 static String name="Android-Commander-0.9.9-beta.apk";
 static void check(boolean value){if(!value)throw new AssertionError();}
 static SavedUpdate receipt(String uri,String display,String version,String digest,long size,long code){
  return new SavedUpdate(uri,name,display,version,digest,size,code,123);
 }
 public static void main(String[] args)throws Exception{
  String uri="content://media/external/downloads/42",current="0.9.8-beta";
  check(SavedUpdate.safeUri(uri));
  check(SavedUpdate.safeUri("content://media/external_primary/downloads/42"));
  check(!SavedUpdate.safeUri("content://evil/external/downloads/42"));
  check(!SavedUpdate.safeUri("file:///data/local/tmp/test.apk"));
  check(!SavedUpdate.safeUri("content://media/external/downloads/42?x=1"));
  check(!SavedUpdate.safeUri("content://media/external/downloads/42#x"));
  check(!SavedUpdate.safeUri("content://media/external/file/42"));
  check(!SavedUpdate.safeUri("content://media/external/downloads/../42"));
  check(SavedUpdate.safeName("Android-Commander-0.9.9-beta (1).apk"));
  check(!SavedUpdate.safeName("../bad.apk"));
  check(!SavedUpdate.safeName("folder\\bad.apk"));
  check(!SavedUpdate.safeName("bad\n.apk"));
  check(!SavedUpdate.safeName("bad.txt"));
  check(receipt(uri,name,"0.9.9-beta",hash,123,19).validFor(current,18));
  check(!receipt(uri,name,"0.9.9-beta",hash,123,19).validFor("0.9.9-beta",19));
  check(!receipt(uri,name,"0.9.8-beta",hash,123,19).validFor(current,18));
  check(!receipt(uri,name,"0.9.9-beta","",123,19).validFor(current,18));
  check(!receipt(uri,name,"0.9.9-beta",hash,ReleasePolicy.LIMIT+1,19).validFor(current,18));
  check(!receipt(uri,name,"0.9.9-beta",hash,123,18).validFor(current,18));
  check(!receipt(uri,"bad/filename.apk","0.9.9-beta",hash,123,19).validFor(current,18));
  String digest=ReleasePolicy.sha256(new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)));
  check(hash.equals(digest));
  System.out.println("SAVED_UPDATE_TESTS_OK");
 }
}
