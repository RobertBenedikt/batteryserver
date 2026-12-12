package cz.baterie.straz;
import android.app.*;
import android.app.job.*;
import android.content.*;
import android.os.*;
import java.util.concurrent.*;
import javax.net.ssl.HttpsURLConnection;
import java.net.URL;

public class Check extends JobService {
 static final ExecutorService queue=Executors.newSingleThreadExecutor();
 static SharedPreferences prefs(Context c){return c.createDeviceProtectedStorageContext().getSharedPreferences("boot",0);}
 static class Reading {
  int p=-1,t=-999; boolean power,charging; int mv,ma=Integer.MIN_VALUE;
  Reading(Context c){
   Intent i=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
   if(i==null)return;
   int size=i.getIntExtra("scale",0),l=i.getIntExtra("level",-1);
   if(size>0&&l>=0&&l<=size)p=Math.round(100f*l/size);
   t=i.getIntExtra("temperature",-999);
   mv=i.getIntExtra("voltage",0);
   charging=i.getIntExtra("status",0)==BatteryManager.BATTERY_STATUS_CHARGING;
   int ua=c.getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
   if(ua!=Integer.MIN_VALUE)ma=ua/1000;
   power=i.getIntExtra("plugged",0)!=0;
  }
 }
 static void runCheck(Context c){
  SharedPreferences s=prefs(c);
  if(!s.getBoolean("active",false))return;
  Reading r=new Reading(c);
  int profile=s.getInt("mode",0);
  int lo=profile==4?s.getInt("lo",45):Rules.low[profile];
  int hi=profile==4?s.getInt("hi",60):Rules.high[profile];
  String action=Rules.decide(lo,hi,r.p,r.t,s.getBoolean("hot",false));
  s.edit().putBoolean("hot",action.equals("hot")).apply();
  boolean direct=s.getBoolean("direct",false);
  String url=direct?"":c.getSharedPreferences("settings",0).getString("url","");
  boolean error=false;
  String msg=action.equals("hot")?"Vysoká teplota • odpojte a nechte vychladnout":
   action.equals("off")?(r.power?"Horní mez • odpojte napájení":"Nad horní mezí"):
   action.equals("on")?(r.power?"Napájení připojeno":"Dolní mez • připojte nabíječku"):
   action.equals("hold")?"V pásmu • beze změny":"Chybí údaj o teplotě nebo nabití";
  if(direct){
   try{
    String state=Watch.apply(c,s,action);
    if(!action.equals("unknown"))msg=state+(action.equals("hot")?" • teplotní pauza":"");
   }catch(java.io.IOException e){error=true;msg="Automatika selhala • "+e.getMessage()+" • ověřte napájení";}
  }else if(!url.isEmpty()&&!action.equals("unknown")){
   HttpsURLConnection h=null;
   try{
    h=(HttpsURLConnection)new URL(url).openConnection();
    h.setConnectTimeout(7000);h.setReadTimeout(7000);h.setInstanceFollowRedirects(false);
    h.setRequestMethod("POST");h.setDoOutput(true);h.setRequestProperty("Content-Type","application/json");
    try(java.io.OutputStream o=h.getOutputStream()){o.write(("{\"command\":\""+action+"\"}").getBytes("UTF-8"));}
    if(h.getResponseCode()/100!=2)throw new java.io.IOException();
    msg+="\nWebhook přijat • stav zásuvky neověřen";
   }catch(Exception e){error=true;msg+="\nChyba spojení se zásuvkou";}
   finally{if(h!=null)h.disconnect();}
  }
  if(!s.getBoolean("active",false)||direct!=s.getBoolean("direct",false)||(!direct&&!url.equals(c.getSharedPreferences("settings",0).getString("url",""))))return;
  History.record(c,r,action,error);
  s.edit().putString("last",android.text.format.DateFormat.format("dd.MM. HH:mm",System.currentTimeMillis())+"   "+msg).apply();
  NotificationManager n=c.getSystemService(NotificationManager.class);
  n.createNotificationChannel(new NotificationChannel("limits","Meze baterie",4));
  if(error||action.equals("hot")||action.equals("unknown")||(!direct&&r.power&&action.equals("off"))||(!r.power&&action.equals("on"))){
   PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE);
   n.notify(1,new Notification.Builder(c,"limits").setSmallIcon(R.drawable.cell).setContentTitle("Battery Saver • "+(r.p<0?"?":r.p)+" %").setContentText(msg).setStyle(new Notification.BigTextStyle().bigText(msg)).setContentIntent(open).setOnlyAlertOnce(true).build());
  }else n.cancel(1);
 }
 public boolean onStartJob(JobParameters p){
  queue.execute(()->{try{runCheck(this);}finally{new Handler(Looper.getMainLooper()).post(()->jobFinished(p,false));}});
  return true;
 }
 public boolean onStopJob(JobParameters p){return true;}
}
