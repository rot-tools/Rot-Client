package fi.rotclient.rebuild.illegal;
final class SlayerModuleSettings {
 boolean soulcry, hitbox=true, tickBased=true, attackBased, otherBosses;
 int minDelay=1,maxDelay=3;
 Esp boss=new Esp(),mini=new Esp();
 static final class Esp { boolean enabled,depth,tracer; int width=2,color=0xcdd6f4,specialColor=0xcdd6f4; }
 void normalize() {
 minDelay=Math.clamp(minDelay,0,5);maxDelay=Math.clamp(maxDelay,0,5);
 if(boss==null)boss=new Esp();if(mini==null)mini=new Esp();
 boss.width=Math.clamp(boss.width,1,10);mini.width=Math.clamp(mini.width,1,10);
 }
}
