package app.androidcommander.local;
public class AdbPortTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  check(AdbPort.parse("43175")==43175);
  check(AdbPort.parse(" 43175 ")==43175);
  check(AdbPort.parse("192.168.1.83:43175")==43175);
  check(AdbPort.parse("127.0.0.1:1")==1);
  check(AdbPort.parse("65535")==65535);
  check(AdbPort.parse("65536")==-1);
  check(AdbPort.parse("0")==-1);
  check(AdbPort.parse("341111")==-1);
  check(AdbPort.parse("012345")==-1);
  check(AdbPort.looksLikeCode(" 012345 "));
  check(!AdbPort.looksLikeCode("43175"));
  check(AdbPort.parse("256.0.0.1:12345")==-1);
  check(AdbPort.parse("127.0.0.1:12345;ls")==-1);
  check(AdbPort.parse("host:12345")==-1);
  check(AdbPort.parse(null)==-1);
  System.out.println("ADB_PORT_TESTS_OK");
 }
}
