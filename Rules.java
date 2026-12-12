package cz.baterie.straz;
class Rules {
 static int[] low={45,55,70,45}, high={65,80,90,60};
 static boolean valid(int lo,int hi){return lo>=1 && hi<=100 && hi-lo>=2;}
 static boolean pause(String a,boolean wasPaused){
  if(a.equals("hot")||a.equals("off"))return true;
  if(a.equals("on")||a.equals("unknown"))return false;
  return wasPaused;
 }
 static String decide(int m,int p,int t,boolean hot){
  return decide(low[m],high[m],p,t,hot);
 }
 static String decide(int lo,int hi,int p,int t,boolean hot){
  if(t>=400 || (hot && (t>360 || t==-999)))return "hot";
  if(!valid(lo,hi)||t==-999)return "unknown";
  if(p<0||p>100)return "unknown";
  return p>=hi?"off":p<=lo?"on":"hold";
 }
}
