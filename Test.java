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
  System.out.println(count+" OK");
 }
}
