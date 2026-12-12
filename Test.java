package cz.baterie.straz;
class Test{
 public static void main(String[] args){
  int count=0;
  for(int m=0;m<4;m++)for(int p=0;p<=100;p++){
   String normal=p<=Rules.low[m]?"on":p>=Rules.high[m]?"off":"hold";
   assert Rules.decide(m,p,399,false).equals(normal);
   assert Rules.decide(m,p,400,false).equals("hot");
   assert Rules.decide(m,p,361,true).equals("hot");
   assert Rules.decide(m,p,360,true).equals(normal);
   assert Rules.decide(m,p,-999,true).equals("hot");
   assert Rules.decide(m,p,-999,false).equals("unknown");
   assert Rules.decide(m,-1,300,false).equals("unknown");
   count+=7;
  }
  for(int lo=1;lo<=98;lo++)for(int hi=lo+2;hi<=100;hi++){
   assert Rules.decide(lo,hi,lo,250,false).equals("on");
   assert Rules.decide(lo,hi,hi,250,false).equals("off");
   assert Rules.decide(lo,hi,lo+1,250,false).equals("hold");
   count+=3;
  }
  assert !Rules.valid(0,40)&&!Rules.valid(45,46)&&!Rules.valid(50,101);
  boolean paused=false;
  int[] levels={44,54,60,61,59,46,45,46};
  boolean[] expected={false,false,true,true,true,true,false,false};
  for(int j=0;j<levels.length;j++){
   paused=Rules.pause(Rules.decide(45,60,levels[j],275,false),paused);
   assert paused==expected[j]; count++;
  }
  assert Rules.pause("hot",false)&&!Rules.pause("unknown",true);
  count+=2;
  System.out.println(count+" OK");
 }
}
