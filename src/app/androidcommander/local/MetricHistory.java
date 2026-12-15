package app.androidcommander.local;

/** Small, in-memory time series. Timestamps are monotonic elapsed milliseconds. */
final class MetricHistory {
 private final long[] times;
 private final float[] values;
 private final long interval;
 private int start=0,count=0;
 MetricHistory(int capacity,long interval){if(capacity<1||interval<0)throw new IllegalArgumentException();times=new long[capacity];values=new float[capacity];this.interval=interval;}
 boolean add(long time,float value){
  if(time<0||Float.isNaN(value)||Float.isInfinite(value))return false;
  if(count>0&&(time<time(count-1)||time-time(count-1)<interval))return false;
  if(count==times.length){start=(start+1)%times.length;count--;}
  int end=(start+count)%times.length;times[end]=time;values[end]=value;count++;return true;
 }
 int size(){return count;}
 private int index(int i){if(i<0||i>=count)throw new IndexOutOfBoundsException();return (start+i)%times.length;}
 long time(int i){return times[index(i)];}
 float value(int i){return values[index(i)];}
 float min(){float v=value(0);for(int i=1;i<count;i++)v=Math.min(v,value(i));return v;}
 float max(){float v=value(0);for(int i=1;i<count;i++)v=Math.max(v,value(i));return v;}
}
