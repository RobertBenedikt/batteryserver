package cz.baterie.straz;
import android.app.*;
import android.app.job.*;
import android.content.*;
import android.os.*;
import android.graphics.drawable.*;
import android.widget.*;
import android.view.*;
public class Main extends Activity {
 LinearLayout box; TextView level,log; SharedPreferences s; Handler timer=new Handler();
 int green=0xff006857,ink=0xff102f32;
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 void add(View v,int color){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(17));v.setBackground(d);
  v.setPadding(dp(16),dp(13),dp(16),dp(13));
  LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.bottomMargin=dp(9);box.addView(v,l);
 }
 TextView label(String t,int size,int bg){
  TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(bg==green?-1:ink);add(v,bg);return v;
 }
 void button(String t,int bg,Runnable f){
  Button b=new Button(this);b.setText(t);b.setAllCaps(false);b.setTextColor(bg==green?-1:ink);add(b,bg);b.setOnClickListener(v->f.run());
 }
 Runnable refresh=new Runnable(){public void run(){
  Check.Reading r=new Check.Reading(Main.this);
  level.setText((r.p<0?"—":r.p)+" %    "+(r.t==-999?"?":String.format("%.1f",r.t/10f))+" °C\n"+(r.power?"Napájení připojeno":"Na baterii"));
  boolean on=s.getBoolean("active",false);
  log.setText((on?"Aktivní • "+names[s.getInt("mode",0)]+(s.getBoolean("direct",false)?" • Note8":getSharedPreferences("settings",0).getString("url","").isEmpty()?" • upozornění":" • zásuvka")+"\n"+s.getString("last","Kontroluji…"):"Dohled vypnut")+(getSystemService(NotificationManager.class).areNotificationsEnabled()?"":"\nOznámení jsou zakázaná"));
  timer.postDelayed(this,2500);
 }};
 String[] names={"Stálý provoz","Každý den","Rezerva","Server 24/7"};
 protected void onResume(){super.onResume();refresh.run();}
 protected void onPause(){timer.removeCallbacks(refresh);super.onPause();}
 public void onCreate(Bundle b){
  super.onCreate(b);s=Check.prefs(this);
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xffeff5f3);
  box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(16),dp(18),dp(16),dp(24));scroll.addView(box);
  if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(0,i.getSystemWindowInsetTop(),0,Math.max(i.getSystemWindowInsetBottom(),dp(24)));return i;});
  setContentView(scroll);
  label("Battery Saver",25,0);
  Updates.schedule(this);
  level=label("",22,green);log=label("",15,0xffd5f3e7);
  label("Režim nabíjení",19,0);
  RadioGroup modes=new RadioGroup(this);
  String[] hints={"Telefon trvale u zásuvky","Běžné používání","Pro časté výpadky proudu","Úzké pásmo pro trvalé připojení"};
  for(int j=0;j<4;j++){
   RadioButton v=new RadioButton(this);v.setId(101+j);v.setText(names[j]+"   "+Rules.low[j]+"–"+Rules.high[j]+" %\n"+hints[j]);v.setTextSize(16);v.setTextColor(ink);v.setPadding(dp(8),dp(10),0,dp(10));modes.addView(v);
  }
  modes.check(101+s.getInt("mode",0));add(modes,-1);
  label("Na dolní mezi připojit, na horní odpojit. Od 40 °C pauza do 36 °C. Kontrola přibližně po 15 minutách, systém ji může odložit.",15,0);
  CheckBox direct=new CheckBox(this);
  direct.setText("Přímé řízení Note8 • "+(Watch.available()?"vyžaduje správce root":"nepodporované zařízení"));
  direct.setChecked(s.getBoolean("direct",false));add(direct,-1);
  label("V přímém režimu telefon při pauze vybíjí baterii. Kontrola při změně stavu a po 30 s za běhu. Před ukončením použijte Vypnout dohled. Po restartu se dohled obnoví automaticky. Povolte trvalý přístup v aplikaci Magisk. Samotné ladění ROOT nestačí.",14,0);
  EditText url=new EditText(this);url.setHint("HTTPS webhook • volitelné");url.setSingleLine();url.setInputType(129);url.setText(getSharedPreferences("settings",0).getString("url",""));add(url,-1);
  label("Bez přímého řízení a adresy aplikace pouze upozorňuje. S adresou ihned po aktivaci odešle pokyn do Home Assistantu. Použijte jen zásuvku vyhrazenou pro nabíječku.",14,0);
  JobScheduler js=getSystemService(JobScheduler.class);
  button("Uložit a spustit kontrolu",green,()->{
   String u=url.getText().toString().trim();
   if(direct.isChecked()&&(!Watch.available()||!u.isEmpty())){
    Toast.makeText(this,"Vyžaduje Note8 s Androidem 13 a prázdnou adresu",1).show();return;}
   if(s.getBoolean("direct",false)&&!direct.isChecked()){
    Toast.makeText(this,"Nejprve vypněte dohled",1).show();return;}
   if(!u.isEmpty()&&!u.matches("https://[^/\\s]+/api/webhook/[A-Za-z0-9_-]+")){url.setError("Zadejte HTTPS adresu /api/webhook/…");return;}
   if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
   if(js.schedule(new JobInfo.Builder(71,new ComponentName(this,Check.class)).setPeriodic(900000).setPersisted(true).build())!=1){Toast.makeText(this,"Plánování selhalo",1).show();return;}
   getSharedPreferences("settings",0).edit().putString("url",u).apply();
   s.edit().putBoolean("active",true).putBoolean("direct",direct.isChecked()).putInt("mode",modes.getCheckedRadioButtonId()-101).remove("last").apply();
   if(direct.isChecked())startForegroundService(new Intent(this,Watch.class));
   Check.queue.execute(()->Check.runCheck(getApplicationContext()));
   timer.removeCallbacks(refresh);refresh.run();
  });
  button("Vypnout dohled", -1,()->{
   boolean wasDirect=s.getBoolean("direct",false);
   s.edit().putBoolean("active",false).putBoolean("direct",false).remove("paused").apply();
   if(wasDirect)Check.queue.execute(()->{
    try{Watch.set(0);}
    catch(Exception e){
     runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Ověřte napájení")
      .setMessage("Obnovení nabíjení se nepodařilo. Zkontrolujte oprávnění root a restartujte telefon.").setPositiveButton("OK",null).show());
    }
   });
   direct.setChecked(false);stopService(new Intent(this,Watch.class));js.cancel(71);getSystemService(NotificationManager.class).cancel(1);
   timer.removeCallbacks(refresh);refresh.run();
   if(!wasDirect)Toast.makeText(this,"Zkontrolujte ručně napájení zásuvky.",1).show();
  });
  Updates.controls(this);
  button("Nastavení baterie telefonu",-1,()->{
   try{startActivity(new Intent("android.intent.action.POWER_USAGE_SUMMARY"));}catch(Exception e){startActivity(new Intent("android.settings.SETTINGS"));}
  });
 }
}
