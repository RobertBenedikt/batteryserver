package cz.baterie.straz;
import android.app.*;
import android.app.job.*;
import android.content.*;
import android.os.*;
import android.graphics.drawable.*;
import android.widget.*;
import android.view.*;
public class Main extends Activity {
 LinearLayout box; TextView level,log,updateInfo,deviceInfo; Device device; SharedPreferences s; Handler timer=new Handler();
 Runnable plan;
 boolean dark;
 int green=0xff006857,ink=0xff102f32;
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 void add(View v,int color){
  if(dark&&color==-1)color=0xff203532;
  if(dark&&color==0xffd5f3e7)color=0xff18483f;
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
  level.append("\n"+(r.charging?"Nabíjí":"Nenabíjí")+" · "+History.current(r.ma,r.mv));
  int method=device.active(Main.this);
  int selected=Device.choice(Main.this);
  String state=(selected==Rules.AUTO?"Auto → ":"")+Device.methods[method];
  deviceInfo.setText(device.title()+"\nSystémový limit • "+device.limit());
  int profile=s.getInt("mode",0);
  int lo=profile==4?s.getInt("lo",45):Rules.low[profile];
  int hi=profile==4?s.getInt("hi",60):Rules.high[profile];
  log.setText((on?state+"\n"+names[profile]+" · "+lo+"–"+hi+" %"+(method==Rules.SYSTEM?" • meze pro upozornění":"")+"\n"+s.getString("last","Kontroluji…"):"Dohled vypnut")+(getSystemService(NotificationManager.class).areNotificationsEnabled()?"":"\nOznámení jsou zakázaná"));
  Updates.render(Main.this);
  timer.postDelayed(this,2500);
 }};
 String[] names={"Stálý provoz","Každý den","Rezerva","Server 24/7","Vlastní"};
 protected void onResume(){super.onResume();device=new Device(this);if(plan!=null)plan.run();refresh.run();}
 protected void onPause(){timer.removeCallbacks(refresh);super.onPause();}
 public void onCreate(Bundle b){
  dark=(getResources().getConfiguration().uiMode & 48)==32;
  if(dark){setTheme(android.R.style.Theme_Material_NoActionBar);ink=0xffecf7f3;}
  super.onCreate(b);s=Check.prefs(this);
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(dark?0xff0f1b1b:0xffeff5f3);
  box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(16),dp(18),dp(16),dp(24));scroll.addView(box);
  if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(0,i.getSystemWindowInsetTop(),0,Math.max(i.getSystemWindowInsetBottom(),dp(24)));return i;});
  setContentView(scroll);
  label("Battery Saver",25,0);
  Updates.schedule(this);
  level=label("",22,green);log=label("",15,0xffd5f3e7);
  device=new Device(this);
  deviceInfo=label(device.title(),15,-1);
  button("Diagnostika zařízení",-1,()->Device.show(this));
  button("Historie baterie a odběru",-1,()->History.show(this));
  label("Režim nabíjení",19,0);
  RadioGroup modes=new RadioGroup(this);
  String[] hints={"Telefon trvale u zásuvky","Běžné používání","Pro časté výpadky proudu","Úzké pásmo pro trvalé připojení"};
  for(int j=0;j<4;j++){
   RadioButton v=new RadioButton(this);v.setId(101+j);v.setText(names[j]+"   "+Rules.low[j]+"–"+Rules.high[j]+" %\n"+hints[j]);v.setTextSize(16);v.setTextColor(ink);v.setPadding(dp(8),dp(10),0,dp(10));modes.addView(v);
  }
  RadioButton custom=new RadioButton(this);custom.setId(105);custom.setText("Vlastní meze");custom.setTextColor(ink);custom.setTextSize(16);modes.addView(custom);
  modes.check(101+s.getInt("mode",0));add(modes,-1);
  LinearLayout fields=new LinearLayout(this);
  fields.setOrientation(LinearLayout.VERTICAL);
  SeekBar lower=new SeekBar(this),upper=new SeekBar(this);
  int savedLow=s.getInt("lo",45),savedHigh=s.getInt("hi",60);
  if(!Rules.valid(savedLow,savedHigh)){savedLow=45;savedHigh=60;}
  for(SeekBar bar:new SeekBar[]{lower,upper}){
   bar.setMax(100);bar.setMin(1);bar.setKeyProgressIncrement(1);
   bar.setProgress(bar==lower?savedLow:savedHigh);
   bar.setMinimumHeight(dp(48));
  }
  for(SeekBar bar:new SeekBar[]{lower,upper}){
   String name=bar==lower?"Dolní mez":"Horní mez";
   TextView title=new TextView(this);title.setTextColor(ink);title.setTextSize(16);
   fields.addView(title);fields.addView(bar,-1,dp(48));
   Runnable display=()->{
    String value=name+"  ·  "+bar.getProgress()+" %";
    title.setText(value);bar.setContentDescription(value);
   };
   display.run();
   bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
    public void onProgressChanged(SeekBar changed,int value,boolean user){
     int constrained=Rules.slider(changed==lower,value,changed==lower?upper.getProgress():lower.getProgress());
     if(value!=constrained)changed.setProgress(constrained);
     display.run();
    }
    public void onStartTrackingTouch(SeekBar v){}
    public void onStopTrackingTouch(SeekBar v){}
   });
  }
  TextView gap=new TextView(this);gap.setTextColor(ink);gap.setTextSize(14);
  gap.setText("Meze musí být od sebe alespoň 2 procentní body.");fields.addView(gap);
  add(fields,-1);fields.setVisibility(modes.getCheckedRadioButtonId()==105?0:8);
  modes.setOnCheckedChangeListener((g,id)->fields.setVisibility(id==105?0:8));
  label("Na dolní mezi připojit, na horní odpojit. Od 40 °C pauza do 36 °C. Kontrola přibližně po 15 minutách, systém ji může odložit.",15,0);
  label("Způsob řízení",19,0);
  RadioGroup control=new RadioGroup(this);
  for(int j=0;j<Device.methods.length;j++){
   if(j==Rules.DIRECT&&!Watch.available())continue;
   RadioButton v=new RadioButton(this);v.setId(201+j);v.setText(Device.methods[j]);
   v.setTextColor(ink);v.setTextSize(16);v.setPadding(dp(6),dp(8),0,dp(8));control.addView(v);
  }
  control.check(201+Device.choice(this));add(control,-1);
  label("Automatika při uložení použije ověřený přepínač Note8, jinak zadanou zásuvku, dohled nad 80 % na Pixelu s GrapheneOS nebo upozornění. Dohled nad 80 % pouze hlídá překročení. Systémové nastavení nemění.",14,0);
  if(Watch.available())label("Přímé řízení vyžaduje oprávnění. Přístup přes ADB platí do restartu. Pro su nejprve ověřte přístup v diagnostice. Při pauze běží telefon na baterii.",14,0);
  EditText url=new EditText(this);url.setHint("HTTPS webhook • volitelné");url.setSingleLine();url.setInputType(129);url.setText(getSharedPreferences("settings",0).getString("url",""));add(url,-1);
  label("Zásuvku používejte pouze pro nabíječku. Uložením režimu se zásuvkou odešlete první povel.",14,0);
  TextView preview=label("",15,0xffd5f3e7);
  plan=()->{
   int pick=control.getCheckedRadioButtonId()-201;
   int target=Rules.select(pick,Watch.verifiedAccess()||s.getBoolean("direct",false),url.length()>0,device.monitor());
   preview.setText("Po uložení • "+Device.methods[target]+(target==Rules.SYSTEM&&device.cap!=1?"\nZapnutí limitu není potvrzené.":""));
  };
  control.setOnCheckedChangeListener((g,id)->plan.run());
  url.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence t,int a,int b,int n){}
   public void onTextChanged(CharSequence t,int a,int b,int n){plan.run();}
   public void afterTextChanged(android.text.Editable t){}
  });
  plan.run();
  java.util.function.IntSupplier target=()->Rules.select(control.getCheckedRadioButtonId()-201,
    Watch.verifiedAccess()||s.getBoolean("direct",false),url.length()>0,device.monitor());
  JobScheduler js=getSystemService(JobScheduler.class);
  Runnable save=()->{
   int low=lower.getProgress(),high=upper.getProgress();
   if(modes.getCheckedRadioButtonId()==105&&!Rules.valid(low,high)){
    Toast.makeText(this,"Zkontrolujte odstup mezí",1).show();return;
   }
   String u=url.getText().toString().trim();
   int pick=control.getCheckedRadioButtonId()-201;
   boolean direct=target.getAsInt()==Rules.DIRECT;
   if(pick==Rules.PLUG&&u.isEmpty()){url.setError("Vyplňte adresu zásuvky");return;}
   if(direct&&!Watch.available()){
    Toast.makeText(this,"Vyžaduje Note8 s Androidem 13",1).show();return;}
   if(s.getBoolean("direct",false)&&!direct){
    Toast.makeText(this,"Nejprve vypněte dohled",1).show();return;}
   if(!u.isEmpty()&&!u.matches("https://[^/\\s]+/api/webhook/[A-Za-z0-9_-]+")){url.setError("Zadejte HTTPS adresu /api/webhook/…");return;}
   if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
   if(js.schedule(new JobInfo.Builder(71,new ComponentName(this,Check.class)).setPeriodic(900000).setPersisted(true).build())!=1){Toast.makeText(this,"Plánování selhalo",1).show();return;}
   getSharedPreferences("settings",0).edit().putString("url",u).apply();
   SharedPreferences.Editor edit=s.edit();
   if(modes.getCheckedRadioButtonId()==105)edit.putInt("lo",low).putInt("hi",high);
   edit.putBoolean("controlSelected",true).putBoolean("active",true).putBoolean("direct",direct).putInt("choice",pick).remove("capSeen").remove("plugExpected").putInt("mode",modes.getCheckedRadioButtonId()-101).remove("last").apply();
   if(direct){
    try{startForegroundService(new Intent(this,Watch.class));}catch(RuntimeException e){Boot.warn(this);}
   }
   Check.queue.execute(()->Check.runCheck(getApplicationContext()));
   timer.removeCallbacks(refresh);refresh.run();
  };
  Runnable verify=()->{
   if(target.getAsInt()!=Rules.DIRECT){save.run();return;}

   Toast.makeText(this,"Ověřuji přístup k přepínači…",0).show();
   Check.queue.execute(()->{
    try{Watch.probe();runOnUiThread(()->{if(!isFinishing()&&!isDestroyed()&&target.getAsInt()==Rules.DIRECT)save.run();});}
    catch(java.io.IOException e){runOnUiThread(()->{
     if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle("Automatika nebyla aktivována")
      .setMessage(e.getMessage()+". Původní nastavení zůstává. Samotné ladění ROOT nestačí.").setPositiveButton("OK",null).show();
    });}
   });
  };
  if(Watch.available())button("Ověřit a zapnout automatiku Note8",green,()->{control.check(202);verify.run();});
  button("Uložit a spustit kontrolu",Watch.available()?-1:green,verify);
  button("Vypnout dohled", -1,()->{
   boolean wasDirect=s.getBoolean("direct",false);
   s.edit().putBoolean("controlSelected",true).putBoolean("active",false).putBoolean("direct",false).remove("paused").apply();
   if(wasDirect)Check.queue.execute(()->{
    try{Watch.set(0);}
    catch(Exception e){
     runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Ověřte napájení")
      .setMessage("Obnovení nabíjení se nepodařilo. Zkontrolujte oprávnění root a restartujte telefon.").setPositiveButton("OK",null).show());
    }
   });
   control.check(201);plan.run();stopService(new Intent(this,Watch.class));js.cancel(71);getSystemService(NotificationManager.class).cancel(1);
   timer.removeCallbacks(refresh);refresh.run();
   if(!wasDirect)Toast.makeText(this,"Zkontrolujte ručně napájení zásuvky.",1).show();
  });
  Updates.controls(this);
  button("Nastavení baterie telefonu",-1,()->{
   Device.settings(this);
  });
 }
}
