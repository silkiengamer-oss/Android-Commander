package app.androidcommander.local;
final class AutoUpdatePolicy {
 static final long DAY=24L*60*60*1000,HOUR=60L*60*1000;
 static boolean recent(long time,long now,long interval){return time>0&&time<=now&&now-time<interval;}
 static boolean due(long attempt,long success,long now){return !recent(success,now,DAY)&&!recent(attempt,now,HOUR);}
}
