package cz.baterie.straz;
import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;

public class Watch extends Service {
 static final File node=new File("/sys/class/power_supply/battery/batt_slate_mode");
 static boolean available(){
  return "greatlte".equals(Build.DEVICE)&&Build.VERSION.SDK_INT==33&&node.exists();
 }
 static int read() throws IOException {
  try(FileInputStream f=new FileInputStream(node)){
   int v=f.read()-48;
   if(v<0||v>1)throw new IOException();
   return v;
  }
 }
 private static long verified=-1, retryAt=0;
 // Only literal commands for this one driver, no arguments from intents or settings.
 static synchronized void root(int operation)throws IOException{
  String command;
  switch(operation){
   case -1: command="test -w /sys/class/power_supply/battery/batt_slate_mode";break;
   case 0: command="echo 0 > /sys/class/power_supply/battery/batt_slate_mode";break;
   case 1: command="echo 1 > /sys/class/power_supply/battery/batt_slate_mode";break;
   default: throw new IOException();
  }
  if(!available())throw new IOException();
  ProcessBuilder builder=new ProcessBuilder("su","-c",command);
  java.lang.Process child=builder.start();
  try{
   if(!child.waitFor(25,java.util.concurrent.TimeUnit.SECONDS)||child.exitValue()!=0)throw new IOException();
  }catch(InterruptedException e){Thread.currentThread().interrupt();throw new IOException(e);}
  finally{if(child.isAlive())child.destroyForcibly();}
 }
 static synchronized void set(int v)throws IOException{
  if(!available())throw new IOException();
  if(read()==v)return;
  root(v);
  if(read()!=v)throw new IOException();
 }
 static synchronized String apply(SharedPreferences s,String a)throws IOException{
  if(!s.getBoolean("active",false)||!s.getBoolean("direct",false))return "";
  long now=SystemClock.elapsedRealtime();
  if(now<retryAt)throw new IOException();
  try{
   if(verified<0||now-verified>=900000){root(-1);verified=now;}
   if(!s.getBoolean("direct",false))return "";
   boolean paused=s.getBoolean("paused",false);
   if(a.equals("hot")||a.equals("off"))paused=true;
   if(a.equals("on")||a.equals("unknown"))paused=false;
   set(paused?1:0);
   s.edit().putBoolean("paused",paused).apply();
   return read()==1?"Nabíjení pozastaveno":"Nabíjení povoleno";
  }catch(IOException e){verified=-1;retryAt=SystemClock.elapsedRealtime()+60000;throw e;}
 }
 Handler h=new Handler(Looper.getMainLooper());
 Runnable tick=new Runnable(){public void run(){
  if(!Check.prefs(Watch.this).getBoolean("direct",false)){stopSelf();return;}
  Check.queue.execute(()->Check.runCheck(getApplicationContext()));
  h.postDelayed(this,30000);
 }};
 BroadcastReceiver receiver=new BroadcastReceiver(){public void onReceive(Context c,Intent i){
  h.removeCallbacks(tick);h.post(tick);
 }};
 public void onCreate(){
  super.onCreate();
  NotificationManager n=getSystemService(NotificationManager.class);
  n.createNotificationChannel(new NotificationChannel("watch","Dohled Note8",2));
  startForeground(2,new Notification.Builder(this,"watch").setSmallIcon(R.drawable.cell)
    .setContentTitle("Note8 • řízení nabíjení").setContentText("Klepnutím otevřete stav a nastavení")
    .setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE)).setOngoing(true).build());
  registerReceiver(receiver,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
  h.removeCallbacks(tick);h.post(tick);
 }
 public int onStartCommand(Intent i,int flags,int id){return START_STICKY;}
 public void onDestroy(){h.removeCallbacks(tick);unregisterReceiver(receiver);super.onDestroy();}
 public IBinder onBind(Intent i){return null;}
}
