package cz.baterie.straz;
class Rules {
 static int[] low={45,55,70,45}, high={65,80,90,60};
 static String decide(int m,int p,int t,boolean hot){
  if(t>=400 || (hot && (t>360 || t==-999)))return "hot";
  if(t==-999)return "unknown";
  if(p<0||p>100)return "unknown";
  return p>=high[m]?"off":p<=low[m]?"on":"hold";
 }
}
