package app.androidcommander.local;
public class MetricHistoryTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  MetricHistory h=new MetricHistory(3,1800);
  check(h.size()==0);check(h.add(100,30));check(!h.add(100,32));check(!h.add(1899,33));
  check(h.add(1900,35));check(h.add(4000,32));check(h.size()==3);check(h.min()==30);check(h.max()==35);
  check(h.add(7000,31));check(h.size()==3);check(h.time(0)==1900);check(h.value(2)==31);check(h.min()==31);check(h.max()==35);
  check(!h.add(6000,36));check(!h.add(9000,Float.NaN));check(!h.add(9000,Float.POSITIVE_INFINITY));
  try{h.value(3);throw new AssertionError();}catch(IndexOutOfBoundsException expected){}
  System.out.println("METRIC_HISTORY_TESTS_OK");
 }
}
